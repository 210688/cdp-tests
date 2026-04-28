"""
Клиент для отправки сообщений и изображений в Bot API.
Модуль содержит низкоуровневые HTTP-функции, загрузку изображения и подготовку
payload для текстовых и image-сообщений. Внешних HTTP-библиотек нет:
используется стандартный urllib.
"""
import json
import re
import time
import uuid
import mimetypes
import urllib.request
import urllib.error

# BBCode-формат ссылок в тексте сообщения:
# [url=https://ex.com]текст ссылки[/url].
URL_BBCODE_PATTERN = re.compile(r"\[url=(.*?)\](.*?)\[/url\]", re.IGNORECASE | re.DOTALL)


def _json_response_or_raw(body):
    """Пытаемся распарсить ответ как JSON, иначе возвращаем сырой текст."""
    if not body:
        return {}
    try:
        return json.loads(body)
    except Exception:
        return {"raw": body}


def _http_post_json(url, token, payload):
    """Отправляем POST-запрос с JSON-телом и авторизационным токеном."""
    data = json.dumps(payload).encode("utf-8")

    request = urllib.request.Request(
        url=url,
        data=data,
        headers={
            "Authorization": token,
            "Content-Type": "application/json"
        },
        method="POST"
    )

    try:
        with urllib.request.urlopen(request) as response:
            body = response.read().decode("utf-8")
            return _json_response_or_raw(body)
    except urllib.error.HTTPError as e:
        error_body = e.read().decode("utf-8", errors="replace")
        raise RuntimeError(
            "Bot API HTTPError: status={}, body={}".format(e.code, error_body)
        )
    except urllib.error.URLError as e:
        raise RuntimeError("Bot API URLError: {}".format(e))


def _http_post_multipart(url, token, file_path):
    """Загружаем файл multipart/form-data без requests, только средствами urllib."""
    boundary = "----Boundary{}".format(uuid.uuid4().hex)
    file_name = file_path.split("/")[-1]
    mime_type = mimetypes.guess_type(file_name)[0] or "application/octet-stream"

    with open(file_path, "rb") as f:
        file_content = f.read()

    # Формируем multipart-тело вручную: заголовки части, содержимое файла.
    parts = []
    parts.append("--{}".format(boundary).encode("utf-8"))
    parts.append(
        'Content-Disposition: form-data; name="file"; filename="{}"'.format(file_name).encode("utf-8")
    )
    parts.append("Content-Type: {}".format(mime_type).encode("utf-8"))
    parts.append(b"")
    parts.append(file_content)
    parts.append("--{}--".format(boundary).encode("utf-8"))
    parts.append(b"")

    body = b"\r\n".join(parts)

    request = urllib.request.Request(
        url=url,
        data=body,
        headers={
            "Authorization": token,
            "Content-Type": "multipart/form-data; boundary={}".format(boundary)
        },
        method="POST"
    )

    try:
        with urllib.request.urlopen(request) as response:
            body = response.read().decode("utf-8")
            return _json_response_or_raw(body)
    except urllib.error.HTTPError as e:
        error_body = e.read().decode("utf-8", errors="replace")
        raise RuntimeError(
            "Upload HTTPError: status={}, body={}".format(e.code, error_body)
        )
    except urllib.error.URLError as e:
        raise RuntimeError("Upload URLError: {}".format(e))


def _parse_bbcode_links(text):
    """Преобразуем BBCode-ссылки в plain text и entities для Bot API."""
    entities = []
    plain_parts = []
    pos = 0
    plain_len = 0

    for match in URL_BBCODE_PATTERN.finditer(text):
        start, end = match.span()
        url = match.group(1)
        label = match.group(2)

        before = text[pos:start]
        plain_parts.append(before)
        plain_len += len(before)

        plain_parts.append(label)
        entities.append({
            "textFormattedUrl": {
                "offset": plain_len,
                "length": len(label),
                "url": url
            }
        })
        plain_len += len(label)
        pos = end

    plain_parts.append(text[pos:])
    plain_text = "".join(plain_parts)
    return plain_text, entities


def send_text_report(api_base_url, token, workspace_id, group_id, message, reply_to=None):
    """Отправляем текстовое сообщение в указанный workspace/group."""
    url = "{}/botapi/v1/messages/sendTextMessage/{}/{}".format(
        api_base_url.rstrip("/"),
        int(workspace_id),
        int(group_id)
    )

    plain_message, entities = _parse_bbcode_links(message)

    payload = {
        # clientRandomId нужен API для уникальности клиентского сообщения.
        "clientRandomId": int(time.time()),
        "message": plain_message
    }

    if entities:
        payload["entities"] = entities

    if reply_to not in (None, "", "null"):
        try:
            payload["replyMsgId"] = int(reply_to)
        except Exception:
            # Если reply_to некорректный, просто отправляем обычное сообщение.
            pass

    return _http_post_json(url, token, payload)


def _get_image_size(file_path):
    """Определяем ширину и высоту изображения через PIL."""
    from PIL import Image

    with Image.open(file_path) as img:
        return img.size


def _upload_image(file_upload_base_url, token, file_path):
    """Загружаем изображение и возвращаем ответ file upload API."""
    upload_url = "{}/api/v1/upload/image/encryptable".format(file_upload_base_url.rstrip("/"))
    return _http_post_multipart(upload_url, token, file_path)


def send_image_report(api_base_url, file_upload_base_url, token, workspace_id, group_id, file_path, message="", reply_to=None):
    """Загружаем изображение и отправляем его в чат вместе с текстовой подписью."""
    plain_message, entities = _parse_bbcode_links(message)
    width, height = _get_image_size(file_path)

    upload_result = _upload_image(file_upload_base_url, token, file_path)

    original = upload_result.get("original") or {}
    resource_ref = original.get("resource")

    if not resource_ref:
        raise RuntimeError(
            "Upload image failed: no resourceRef in upload response: {}".format(upload_result)
        )

    file_name = file_path.split("/")[-1]
    with open(file_path, "rb") as f:
        file_length = len(f.read())

    # Ожидаем метаданные изображения, полученные на этапе upload.
    payload = {
        "clientRandomId": int(time.time()),
        "message": plain_message,
        "image": {
            "fileName": file_name,
            "width": int(original.get("width", width)),
            "height": int(original.get("height", height)),
            "length": int(file_length),
            "mimeType": mimetypes.guess_type(file_name)[0] or "image/png",
            "resourceRef": resource_ref
        }
    }

    if entities:
        payload["entities"] = entities

    if reply_to not in (None, "", "null"):
        try:
            payload["replyMsgId"] = int(reply_to)
        except Exception:
            pass

    send_url = "{}/botapi/v1/messages/sendImage/{}/{}".format(
        api_base_url.rstrip("/"),
        int(workspace_id),
        int(group_id)
    )

    return _http_post_json(send_url, token, payload)