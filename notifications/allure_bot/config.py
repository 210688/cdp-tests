"""
Модели конфигурации приложения и загрузка config.json.
Конфиг разделён на две части:
- base: параметры отчёта и окружения;
- botApi: параметры подключения к API бота.
"""
import json


class BaseConfig(object):
    """Параметры, описывающие тестовый запуск и отображение отчёта."""

    def __init__(self,
                 logo="",
                 project="",
                 run_name="",
                 run_source="",
                 environment="",
                 task="",
                 browser_name="",
                 browser_version="",
                 language="ru",
                 allure_folder="allure-report",
                 enable_chart=False):
        # Эти поля используются при сборке человек читаемого сообщения.
        self.logo = logo
        self.project = project
        self.run_name = run_name
        self.run_source = run_source
        self.environment = environment
        self.task = task
        self.browser_name = browser_name
        self.browser_version = browser_version
        self.language = language

        # Папка, где лежит уже сгенерированный Allure report.
        self.allure_folder = allure_folder

        # Если True, бот отправит картинку со статистикой; иначе только текст.
        self.enable_chart = enable_chart


class BotApiConfig(object):
    """Параметры доступа к Bot API и чату."""

    def __init__(self,
                 token,
                 api_base_url,
                 file_upload_base_url,
                 workspace_id,
                 group_id,
                 reply_to=None):
        self.token = token
        self.api_base_url = api_base_url
        self.file_upload_base_url = file_upload_base_url
        self.workspace_id = workspace_id
        self.group_id = group_id

        # reply_to опционален: если задан, сообщение будет ответом на конкретное сообщение.
        self.reply_to = reply_to


class AppConfig(object):
    """Общий объект конфигурации, объединяющий base и bot_api."""

    def __init__(self, base, bot_api):
        self.base = base
        self.bot_api = bot_api


def load_config(path):
    """Загружаем JSON-конфиг с диска и преобразуем его в AppConfig."""
    with open(path, "r", encoding="utf-8") as f:
        data = json.load(f)

    base = data["base"]
    bot = data["botApi"]

    # get() используем для необязательных полей, а обязательные параметры Bot API читаются через [] — ошибка конфигурации будет заметна сразу при запуске.
    return AppConfig(
        base=BaseConfig(
            logo=base.get("logo", ""),
            project=base.get("project", ""),
            run_name=base.get("runName", ""),
            run_source=base.get("runSource", ""),
            environment=base.get("environment", ""),
            task=base.get("task", ""),
            browser_name=base.get("browserName", ""),
            browser_version=base.get("browserVersion", ""),
            language=base.get("language", "ru"),
            allure_folder=base.get("allureFolder", "allure-report"),
            enable_chart=base.get("enableChart", False),
        ),
        bot_api=BotApiConfig(
            token=bot["token"],
            api_base_url=bot["apiBaseUrl"].rstrip("/"),
            file_upload_base_url=bot["fileUploadBaseUrl"].rstrip("/"),
            workspace_id=int(bot["workspaceId"]),
            group_id=int(bot["groupId"]),
            reply_to=bot.get("replyTo"),
        ),
    )