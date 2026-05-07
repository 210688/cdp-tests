"""
Генерация PNG-картинки со статистикой Allure.
Модуль рисует простую карточку с chart, легендой и процентом успешности.
Используется PIL/Pillow из папки vendor или из системных зависимостей.
"""
import os

from PIL import Image, ImageDraw, ImageFont, ImageFilter

# Цвета статусов соответствуют привычной цветовой схеме Allure:
# passed — зелёный, failed — красный, broken — жёлтый и т.д.
PASSED_COLOR = (151, 203, 105)
FAILED_COLOR = (255, 90, 82)
BROKEN_COLOR = (255, 193, 82)
SKIPPED_COLOR = (178, 178, 178)
UNKNOWN_COLOR = (197, 102, 214)

# Базовая палитра карточки.
BG = (248, 249, 251)
CARD = (255, 255, 255)
TEXT = (45, 45, 45)
MUTED = (120, 126, 135)


def _safe_int(value):
    """Преобразуем значение в int; при ошибке возвращает 0."""
    try:
        return int(value)
    except Exception:
        return 0


def _get_font(size, bold=False):
    """Ищем DejaVu-шрифт в проекте или системе и возвращает fallback при неудаче."""
    base_dir = os.path.dirname(os.path.dirname(__file__))
    fonts_dir = os.path.join(base_dir, "fonts")

    font_name = "DejaVuSans-Bold.ttf" if bold else "DejaVuSans.ttf"

    # Сначала используем шрифты из проекта, затем пробуем стандартные системные пути.
    candidates = [
        os.path.join(fonts_dir, font_name),
        "/usr/share/fonts/truetype/dejavu/" + font_name,
        "/usr/share/fonts/dejavu/" + font_name,
        font_name,
    ]

    for path in candidates:
        try:
            return ImageFont.truetype(path, size)
        except Exception:
            pass

    return ImageFont.load_default()


def _text_size(draw, text, font):
    """Возвращаем ширину и высоту текста с учётом разных версий Pillow."""
    try:
        box = draw.textbbox((0, 0), text, font=font)
        return box[2] - box[0], box[3] - box[1]
    except Exception:
        return draw.textsize(text, font=font)


def _rounded_rectangle(draw, box, radius, fill):
    """Рисуем скруглённый прямоугольник, а на старом Pillow — обычный."""
    try:
        draw.rounded_rectangle(box, radius=radius, fill=fill)
    except Exception:
        draw.rectangle(box, fill=fill)


def _draw_shadow_card(base_img, box, radius=28):
    """Рисуем белую карточку с тенью поверх фонового изображения."""
    shadow_layer = Image.new("RGBA", base_img.size, (0, 0, 0, 0))
    shadow_draw = ImageDraw.Draw(shadow_layer)

    # Тень смещаем вниз и вправо, чтобы карточка визуально отделялась от фона.
    shadow_box = [box[0] + 4, box[1] + 8, box[2] + 4, box[3] + 8]

    try:
        shadow_draw.rounded_rectangle(shadow_box, radius=radius, fill=(0, 0, 0, 34))
    except Exception:
        shadow_draw.rectangle(shadow_box, fill=(0, 0, 0, 34))

    shadow_layer = shadow_layer.filter(ImageFilter.GaussianBlur(12))
    base_img.alpha_composite(shadow_layer)

    draw = ImageDraw.Draw(base_img)
    _rounded_rectangle(draw, box, radius, CARD + (255,))


def generate_chart(summary, output_path="chart.png", title=None):
    """Создаём PNG-диаграмму по summary из Allure и возвращает путь к файлу."""
    passed = _safe_int(summary.get("passed", 0))
    failed = _safe_int(summary.get("failed", 0))
    broken = _safe_int(summary.get("broken", 0))
    skipped = _safe_int(summary.get("skipped", 0))
    unknown = _safe_int(summary.get("unknown", 0))
    total = _safe_int(summary.get("total", 0))

    data = [
        ("Успешных", passed, PASSED_COLOR),
        ("Упавших", failed, FAILED_COLOR),
        ("Сломанных", broken, BROKEN_COLOR),
        ("Пропущенных", skipped, SKIPPED_COLOR),
        ("Неизвестных", unknown, UNKNOWN_COLOR),
    ]

    # Для самой диаграммы нужны только ненулевые сегменты в легенде ниже всё равно показываются все статусы.
    active_data = [(label, value, color) for label, value, color in data if value > 0]

    # Если Allure не прислал total, восстанавливаем его из сумм статусов.
    # Минимум нужен 1, чтобы не делить на ноль при расчёте процентов.
    if total <= 0:
        total = sum(item[1] for item in active_data)
    if total <= 0:
        total = 1

    width = 980
    height = 500

    img = Image.new("RGBA", (width, height), BG + (255,))
    _draw_shadow_card(img, [28, 28, width - 28, height - 28])

    draw = ImageDraw.Draw(img)

    title_font = _get_font(26, bold=True)
    legend_font = _get_font(22, bold=True)
    percent_font = _get_font(20, bold=True)
    footer_font = _get_font(16, bold=False)

    if title:
        title_w, _ = _text_size(draw, title, title_font)
        draw.text(((width - title_w) / 2, 54), title, fill=TEXT, font=title_font)

    chart_left = 72
    chart_top = 118
    chart_size = 300
    chart_box = [chart_left, chart_top, chart_left + chart_size, chart_top + chart_size]

    # Начинаем сверху, чтобы первый сектор был в привычной позиции "12 часов".
    start_angle = -90.0

    if active_data:
        for _, value, color in active_data:
            sweep = 360.0 * float(value) / float(total)
            end_angle = start_angle + sweep

            draw.pieslice(
                chart_box,
                start=start_angle,
                end=end_angle,
                fill=color + (255,),
                outline=CARD + (255,)
            )

            start_angle = end_angle
    else:
        # На случай полностью пустой статистики рисуем нейтральный круг.
        draw.ellipse(chart_box, fill=SKIPPED_COLOR + (255,), outline=CARD + (255,))

    inner_padding = 90
    inner_box = [
        chart_box[0] + inner_padding,
        chart_box[1] + inner_padding,
        chart_box[2] - inner_padding,
        chart_box[3] - inner_padding,
    ]
    draw.ellipse(inner_box, fill=CARD + (255,), outline=CARD + (255,))

    legend_x = 430
    legend_y = 128
    line_height = 50
    marker_size = 18

    # Легенда справа показывает абсолютные значения и проценты от total.
    for index, (label, value, color) in enumerate(data):
        y = legend_y + index * line_height

        marker_box = [legend_x, y + 5, legend_x + marker_size, y + 5 + marker_size]
        _rounded_rectangle(draw, marker_box, 5, color + (255,))

        value_text = "{}: {}".format(label, value)
        draw.text((legend_x + marker_size + 16, y), value_text, fill=TEXT, font=legend_font)

        percent = int(round((float(value) / float(total)) * 100)) if total > 0 else 0
        percent_text = "{}%".format(percent)
        percent_w, _ = _text_size(draw, percent_text, percent_font)

        draw.text(
            (width - 92 - percent_w, y + 2),
            percent_text,
            fill=color,
            font=percent_font
        )

    # Нижняя строка даёт быстрый общий KPI по запуску.
    passed_percent = int(round((float(passed) / float(total)) * 100)) if total > 0 else 0
    footer = "Успешность: {}%".format(passed_percent)
    footer_w, _ = _text_size(draw, footer, footer_font)
    draw.text(((width - footer_w) / 2, height - 62), footer, fill=MUTED, font=footer_font)

    output_dir = os.path.dirname(output_path)
    if output_dir and not os.path.exists(output_dir):
        os.makedirs(output_dir)

    img.convert("RGB").save(output_path, format="PNG")
    return output_path