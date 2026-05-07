"""
Сборка текста уведомления по данным конфигурации и Allure.

Здесь нет отправки в API и чтения файлов: модуль отвечает только за то,
как итоговое сообщение будет выглядеть для пользователя.
"""


def _safe(value, default=""):
    if value is None:
        return default
    return value


def _format_duration(duration_ms):
    """Преобразуем длительность из миллисекунд в короткую строку."""
    try:
        total_seconds = int(duration_ms) // 1000
    except Exception:
        total_seconds = 0

    minutes = total_seconds // 60
    seconds = total_seconds % 60

    if minutes > 0:
        return "{} мин {} сек".format(minutes, seconds)

    return "{} сек".format(seconds)


def _extract_build_number(build_name):
    """Достаём номер Jenkins-сборки из строки вида 'job-name #123'."""
    if not build_name:
        return ""
    if "#" in build_name:
        return build_name.split("#")[-1].strip()
    return ""


def _pass_rate(summary):
    """Считаем процент успешных тестов от общего числа."""
    total = int(summary.get("total", 0) or 0)
    passed = int(summary.get("passed", 0) or 0)

    if total <= 0:
        return 0

    return int(round((float(passed) / float(total)) * 100))


def build_report_text(base, summary, executor):
    """Формируем итоговый текст отчёта для отправки в бот."""
    failed = int(summary.get("failed", 0) or 0)
    broken = int(summary.get("broken", 0) or 0)

    # failed и broken считаем ошибочными статусами, требующими внимания.
    has_errors = failed > 0 or broken > 0

    status_icon = "❌" if has_errors else "✅"
    status_text = "есть падения" if has_errors else "успешно"

    lines = []

    # Заголовок
    lines.append("{} Результаты: {}".format(status_icon, status_text))
    lines.append("")

    # Основная информация из config.json добавляется только если поле заполнено.
    if _safe(base.project):
        lines.append("Проект: {}".format(base.project))
    if _safe(base.run_name):
        lines.append("Запуск: {}".format(base.run_name))
    if _safe(base.run_source):
        lines.append("Источник: {}".format(base.run_source))
    if _safe(base.environment):
        lines.append("Окружение: {}".format(base.environment))
    if _safe(base.task):
        lines.append("Таск: {}".format(base.task))

    browser_name = _safe(base.browser_name)
    browser_version = _safe(base.browser_version)
    if browser_name or browser_version:
        lines.append("Браузер: {} {}".format(browser_name, browser_version).strip())

    lines.append("")

    # Статистика берётся из Allure summary.json.
    lines.append("Всего: {}".format(summary.get("total", 0)))
    lines.append("✅ Успешных: {}".format(summary.get("passed", 0)))
    lines.append("❌ Упавших: {}".format(summary.get("failed", 0)))
    lines.append("⚠️ Сломанных: {}".format(summary.get("broken", 0)))
    lines.append("⏭ Пропущенных: {}".format(summary.get("skipped", 0)))
    lines.append("❔ Неизвестных: {}".format(summary.get("unknown", 0)))
    lines.append("Успешность: {}%".format(_pass_rate(summary)))
    lines.append("Время: {}".format(_format_duration(summary.get("duration", 0))))

      # Ссылки на Jenkins и Allure добавляются через BBCode, потом client.py преобразует их в понятные Bot API.
    report_url = _safe(executor.get("reportUrl"))
    build_url = _safe(executor.get("buildUrl"))
    build_name = _safe(executor.get("buildName"))
    build_number = _extract_build_number(build_name)

    if build_url or report_url:
        lines.append("")

    if build_number:
        jenkins_label = "Открыть сборку #{}".format(build_number)
        allure_label = "Открыть отчёт #{}".format(build_number)
    else:
        jenkins_label = "Открыть сборку"
        allure_label = "Открыть отчёт"

    if build_url:
        lines.append("Jenkins: [url={}]{}[/url]".format(build_url, jenkins_label))

    if report_url:
        lines.append("Allure: [url={}]{}[/url]".format(report_url, allure_label))

    # В конце отдельно подсвечиваем, что запуск требует проверки.
    if has_errors:
        lines.append("")
        lines.append("Нужна проверка: упавших={}, сломанных={}".format(failed, broken))

    return "\n".join(lines).strip()