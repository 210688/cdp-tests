"""
Чтение готовой статистики из Allure report.
Модуль не парсит отдельные test-result файлы. Он использует JSON-файлы,
которые Allure сам собирает в директории widgets после генерации отчёта.
"""
import json
import os


def _read_json(path):
    """Безопасно читает JSON-файл и возвращает пустой словарь, если файла нет."""
    if not os.path.exists(path):
        return {}
    with open(path, 'r', encoding='utf-8') as f:
        return json.load(f)


def read_summary(allure_folder):
    """Возвращает основные счётчики тестов и длительность запуска из summary.json."""
    path = os.path.join(allure_folder, 'widgets', 'summary.json')
    data = _read_json(path)

    # В Allure статистика тестов и время выполнения лежат в разных блоках.
    statistic = data.get('statistic', {})
    time = data.get('time', {})

    # Значения по умолчанию защищают отправку отчёта от падения, если Allure-файл неполный или ещё не был создан.
    return {
        "total": statistic.get("total", 0),
        "passed": statistic.get("passed", 0),
        "failed": statistic.get("failed", 0),
        "broken": statistic.get("broken", 0),
        "skipped": statistic.get("skipped", 0),
        "unknown": statistic.get("unknown", 0),
        "duration": time.get("duration", 0)
    }


def read_executor(allure_folder):
    """Читает данные о CI/executor: Jenkins-сборку, ссылку на отчёт и источник запуска."""
    path = os.path.join(allure_folder, 'widgets', 'executors.json')
    data = _read_json(path)

    # executors.json обычно является списком. Берём первый элемент потому что для уведомления достаточно основного executor-а.
    if isinstance(data, list) and data:
        data = data[0]

    # Возвращаем единый словарь с ожидаемыми ключами, чтобы message_builder не зависел от конкретной формы исходного JSON.
    return {
        "name": data.get("name", ""),
        "type": data.get("type", ""),
        "url": data.get("url", ""),
        "buildName": data.get("buildName", ""),
        "buildUrl": data.get("buildUrl", ""),
        "reportUrl": data.get("reportUrl", "")
    }