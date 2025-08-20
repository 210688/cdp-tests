package pages.cdp2;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.open;
import static config.ConfigHelper.getModellerUrlCdpV2;
import static data.enums.ModellerPageCdp2.*;
import static java.time.Duration.ofSeconds;

public class ModellerPage {
    private static final SelenideElement
    uploadFileToModeller = $("input[type='file']"),
    descriptionDropDownButton = $("div[title = 'Описание']"),
    basicSettingsDropDownButton = $("div[title = 'Основные настройки']"),
    descriptionElementField = $("textarea#bio-properties-panel-documentation"),
    nameOfProcessField = $("textarea#bio-properties-panel-name"),
    deployDiagramButton = $("button[title = 'Деплой диаграммы']"),
    modalWindowForEnteringDeployName = $("label[for='deploymentName']"),
    fieldForEnteringDeployName = $("input#deploymentName"),
    deployButton = $("button.btn-primary"),
    notificationWindowOfSuccessfulDeploy = $("h3.modal-title"),
    processVersionID = $("div.modal-body p"),
    nameOfUploadFileToModeller = $("span.name");

    static String deployId;

    @Step("Открыть страницу BS-modeller")
    public ModellerPage openModellerPage() {
        open(getModellerUrlCdpV2());
        return this;
    }
    @Step("Загрузка диаграммы в моделлер ")
    public ModellerPage uploadDiagramInModeller() {
        uploadFileToModeller.uploadFromClasspath("filesForTests/cdp2/bsModeller/preprodCdpV2/diagramm.bpmn");
        return this;
    }
    @Step("Проверка загрузки диаграммы в моделлер")
    public ModellerPage checkUploadingDiagrammInModeller() {
        nameOfUploadFileToModeller.shouldHave(text(String.valueOf(DEFAULT_NAME_OF_DIAGRAM)));
        return this;
    }
    @Step("Заполнение обязательного поля 'Описание элемента' для процесса")
    public ModellerPage fillingRequiredFieldElementDescriptionForProcess() {
        descriptionDropDownButton.click();
        descriptionElementField.clear();
        descriptionElementField.setValue(String.valueOf(DESCRIPTION_OF_ELEMENT));
        return this;
    }
    @Step("Изменение обязательного поля 'Имя' для процесса")
    public ModellerPage changeRequiredFieldNameForProcess() {
        basicSettingsDropDownButton.click();
        nameOfProcessField.clear();
        nameOfProcessField.setValue(String.valueOf(NAME_OF_DIAGRAM));
        nameOfUploadFileToModeller.shouldHave(text(String.valueOf(NAME_OF_DIAGRAM)));
        return this;
    }
    @Step("Нажать на кнопку 'Деплой диаграммы'")
    public ModellerPage clickDeployDiagramButton() {
        deployDiagramButton.click();
        checkOpenModalWindow();
        return this;
    }
    @Step("Проверка открытия модального окна для ввода имени деплоя")
    public ModellerPage checkOpenModalWindow() {
        modalWindowForEnteringDeployName.shouldHave(text(String.valueOf(MODAL_WINDOW_FOR_ENTERING_NAME_OF_DEPLOY)));
        return this;
    }
    @Step("Ввести имя деплоя")
    public ModellerPage enterDeployName() {
        fieldForEnteringDeployName.setValue(String.valueOf(NAME_OF_DEPLOY));
        return this;
    }
    @Step("Нажать кнопку 'Деплой'")
    public ModellerPage clickDeployButton() {
        deployButton.click();
        checkAppearingNotificationWindowWithDeployId();
        return this;
    }
    @Step("Проверка появления уведомления с идентификатором версии деплоя")
    public ModellerPage checkAppearingNotificationWindowWithDeployId() {
        notificationWindowOfSuccessfulDeploy.shouldHave(text(String.valueOf(DEPLOYMENT_COMPLETED_SUCCESSFULLY)),ofSeconds(5));
        return this;
    }
    @Step("Получение идентификатора версии деплоя")
    public ModellerPage getDeployId() {
        deployId = extractProcessPartFromFullMessage(processVersionID.getText());
        return this;
    }
    public String extractProcessPartFromFullMessage(String message) {
        int index = message.indexOf("process");
        if (index == -1) {
            return "";
        }
        return message.substring(index);
    }



}
