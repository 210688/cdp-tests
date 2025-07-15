package pages.maps3d;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;

import static com.codeborne.selenide.CollectionCondition.sizeGreaterThan;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.*;
import static utils.TimeoutProviderForDifferentEnvironments.defaultTimeout;

/**
 * Описание Maps.
 */

public class Maps3DPage {

    private final SelenideElement addressSearch = $("input[placeholder='Найти адрес...']");
    private final SelenideElement address = $(".resultspanel");
    private final SelenideElement layerTree = $(".fas.fa-layer-group");
    private final SelenideElement canvas = $(".cesium-viewer");
    private final ElementsCollection layerList = $$(".layerspanel.scroller");
    private final SelenideElement plus = $((".far.fa-plus"));
    private final SelenideElement minus = $((".far.fa-minus"));
    private final SelenideElement location = $("span[title='Первоначальная позиция']");


    private void switchToWindow() {
        switchTo().window(1);
    }

    @Step("Наличие подложки")
    public void checkForMapsBox() {
        switchToWindow();
        canvas.shouldBe(visible, defaultTimeout());
    }

    @Step("На карте присутствует список слоев")
    public void checkLayerSearch() {
        switchToWindow();
        layerTree.click();
        layerList.shouldHave(sizeGreaterThan(0));
    }

    @Step("Проверить поиск адреса")
    public void checkSearchAddresses() {
        switchToWindow();
        addressSearch.setValue("Есенинский бульвар");
        address.shouldBe(visible, defaultTimeout());
    }

    @Step("Наличие инструментов масштабирования: кнопок + и -")
    public void checkScalingTools() {
        switchToWindow();
        plus.should(visible, defaultTimeout());
        minus.should(visible, defaultTimeout());
    }

    @Step("Проверить наличие инструмента Первоначальная позиция")
    public void checkInitialPositionTool() {
        switchToWindow();
        location.shouldBe(visible).should(visible, defaultTimeout());
    }
}
