package pages.cdp2;

import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;

import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.open;
import static config.ConfigHelper.getModellerUrlCdpV2;

public class ModellerPage {
    private static final SelenideElement
    uploadFileToModeller = $("input[type='file']");

    @Step("Открыть страницу BS-modeller")
    public ModellerPage openModellerPage() {
        open(getModellerUrlCdpV2());
        return this;
    }
    @Step("Загрузка диаграммы в моделлер ")
    public ModellerPage uploadDiagrammInModeller() {
        uploadFileToModeller.uploadFromClasspath("filesForTests/cdp2/bsModeller/preprodCdpV2/diagramm.bpmn");
        return this;
    }

}
