# Allure Notifications Bot from tdm

Python-утилита для отправки результатов Allure-отчёта в мессенджер tdm через Bot API.

Скрипт читает сгенерированный `allure-report`, берёт из него статистику тестов, формирует сообщение и отправляет его в указанный workspace/group. 
При включённой опции `enableChart` дополнительно создаётся PNG-картинка с диаграммой результатов.

## Что делает проект

1. Загружает настройки из `config.json`.
2. Читает файлы Allure:
   - `widgets/summary.json` — количество passed/failed/broken/skipped/unknown и длительность;
   - `widgets/executors.json` — ссылки на Jenkins-сборку и Allure-отчёт.
3. Собирает текст уведомления.
4. Если включён график, генерирует `chart.png`.
5. Отправляет текст или картинку с подписью в Bot API.

## Структура

```text
main.py                         # Точка входа
allure_bot/config.py            # Загрузка и хранение настроек
allure_bot/allure_reader.py     # Чтение данных из Allure report
allure_bot/message_builder.py   # Формирование текста уведомления
allure_bot/client.py            # HTTP-клиент для Bot API и загрузки картинок
allure_bot/chart.py             # Генерация PNG-диаграммы
fonts/                          # Шрифты для корректного отображения кириллицы
vendor/                         # Локальная копия PIL/Pillow
```

## Требования

- Python 3.6
- Сгенерированный Allure report.
- Доступ к Bot API и file upload API.
- Установка внешних зависимостей не нужна, потому что PIL/Pillow уже лежит в `vendor`.

## Пример `config.json`

```json
{
  "base": {
    "project": "Project",
    "runName": "Regression",
    "runSource": "Jenkins",
    "environment": "stage",
    "task": "QA-123",
    "browserName": "Chrome",
    "browserVersion": "124",
    "language": "ru",
    "allureFolder": "allure-report",
    "enableChart": true
  },
  "botApi": {
    "token": "Bearer <token>",
    "apiBaseUrl": "https://example.com",
    "fileUploadBaseUrl": "https://example.com",
    "workspaceId": 123,
    "groupId": 456,
    "replyTo": null
  }
}
```

## Как запустить

1. Сгенерируйте Allure-отчёт, чтобы появилась папка `allure-report`:

```bash
allure generate allure-results -o allure-report --clean
```

2. Заполните `config.json`.

3. Запустите отправку уведомления:

```bash
python3 main.py config.json
```

Если `allureFolder` в конфиге указывает на другую папку, убедитесь, что внутри неё есть `widgets/summary.json` и `widgets/executors.json`.

## Настройки

### `base`

- `project` — название проекта в сообщении и заголовке графика.
- `runName` — название запуска.
- `runSource` — источник запуска, например Jenkins.
- `environment` — окружение.
- `task` — связанная задача.
- `browserName`, `browserVersion` — браузер запуска.
- `language` — язык, сейчас используется как информационное поле.
- `allureFolder` — путь к сгенерированному Allure report.
- `enableChart` — `true`, чтобы отправлять картинку со статистикой; `false`, чтобы отправлять только текст.

### `botApi`

- `token` — токен авторизации. Обычно передаётся в формате `Bearer ...`.
- `apiBaseUrl` — базовый URL Bot API.
- `fileUploadBaseUrl` — базовый URL API загрузки файлов.
- `workspaceId` — ID workspace.
- `groupId` — ID группы/чата.
- `replyTo` — необязательный ID сообщения, на которое нужно ответить.

## Поведение при ошибках

Если включена отправка картинки, но график не удалось создать или загрузить, скрипт не завершает работу с ошибкой. Он выводит предупреждение и отправляет обычное текстовое сообщение.

Если отсутствует `summary.json`, статистика будет заполнена нулями. При ошибках конфигурации Bot API скрипт завершится исключением, чтобы проблему было легче заметить в CI.

## Примечания для разработки

- Сторонний код в `vendor/` лучше не менять вручную.
- Комментарии добавлены в основные файлы проекта, чтобы было проще понять ответственность каждого модуля и функции.
- Формат ссылок в сообщении: `[url=https://example.com]текст[/url]`. Перед отправкой он преобразуется в entities для Bot API.
