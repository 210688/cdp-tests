"""
Скрипт читает конфигурацию, забирает статистику из Allure-отчёта,
формирует текстовое сообщение и отправляет его в бот. Если в конфиге
включён график, дополнительно генерируется PNG-картинка со статистикой.
"""
import os
import sys

# Корневая директория проекта нужна для поиска локальных файлов:
# vendor-зависимостей, шрифтов и временно создаваемого chart.png.
BASE_DIR = os.path.dirname(os.path.abspath(__file__))
VENDOR_DIR = os.path.join(BASE_DIR, "vendor")

# В проекте лежит vendored-версия PIL/Pillow. Добавляем её в sys.path
# до обычных site-packages, чтобы скрипт мог запускаться без установки Pillow.
if VENDOR_DIR not in sys.path:
    sys.path.insert(0, VENDOR_DIR)

from allure_bot.config import load_config
from allure_bot.allure_reader import read_summary, read_executor
from allure_bot.message_builder import build_report_text
from allure_bot.client import send_text_report, send_image_report
from allure_bot.chart import generate_chart


def main():
    """Запускаем полный сценарий: конфиг -> Allure -> сообщение -> отправка."""
    if len(sys.argv) < 2:
        raise SystemExit("Usage: python3 main.py config.json")

    # Путь к конфигу передаётся первым аргументом командной строки.
    config_path = sys.argv[1]
    config = load_config(config_path)

    # Allure хранит готовые данные в папке widgets.
    # summary.json содержит статистику тестов, executors.json — ссылки на сборку/отчёт.
    summary = read_summary(config.base.allure_folder)
    executor = read_executor(config.base.allure_folder)

    # Текст сообщения строится отдельно, чтобы форматирование не смешивалось с логикой чтения отчёта и отправки в API.
    message = build_report_text(config.base, summary, executor)

    if config.base.enable_chart:
        chart_path = os.path.join(BASE_DIR, "chart.png")

        try:
             # Генерируем изображение с круговой диаграммой и теми же цифрами, которые попадут в текстовую часть сообщения.
            generate_chart(
                summary=summary,
                output_path=chart_path,
                title=config.base.project
            )

            # При успешной генерации и загрузке картинки отправляем image-сообщение.
            # Текст передаётся вместе с картинкой как подпись.
            send_image_report(
                api_base_url=config.bot_api.api_base_url,
                file_upload_base_url=config.bot_api.file_upload_base_url,
                token=config.bot_api.token,
                workspace_id=config.bot_api.workspace_id,
                group_id=config.bot_api.group_id,
                file_path=chart_path,
                message=message,
                reply_to=config.bot_api.reply_to,
            )

            return

        except Exception as e:
            # Если картинка не сформировалась или не загрузилась, не падаем целиком:
            # важно доставить хотя бы текстовый отчёт.
            print("ПРЕДУПРЕЖДЕНИЕ: ошибка отправки картинки, отправляю только текст: {}".format(e))

    # Базовый сценарий отправки: только текстовый отчёт.
    send_text_report(
        api_base_url=config.bot_api.api_base_url,
        token=config.bot_api.token,
        workspace_id=config.bot_api.workspace_id,
        group_id=config.bot_api.group_id,
        message=message,
        reply_to=config.bot_api.reply_to,
    )


if __name__ == "__main__":
    main()