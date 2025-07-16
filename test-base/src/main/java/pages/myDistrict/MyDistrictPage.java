package pages.myDistrict;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;

import java.util.ArrayList;
import java.util.List;

import static com.codeborne.selenide.CollectionCondition.sizeGreaterThan;
import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selectors.byText;
import static com.codeborne.selenide.Selenide.*;
import static utils.TimeoutProviderForDifferentEnvironments.defaultTimeout;

public class MyDistrictPage {
    private final ElementsCollection
            cardsInTheRegistry = $$("div.ag-center-cols-container"),
            displayingItemsInTheColumnVisibilityWindow =
                    $$(".cdk-virtual-scroll-content-wrapper > div");
    private final SelenideElement
            myDistrictProgram = $(".justify-content-between"),
            excelButton = $(".d-flex.flex-row.justify-content-end"),
            placeholderTextFromAttributes = $(".formly-input-text__control.default"),
            buttonIsActive = $(".default.ng-untouched.ng-pristine.ng-valid"),
            resetButtonIsActive = $(byText("Сбросить")),
            advancedSearchButtonIsActive = $x("//span[contains(text(),'filter_alt')]"),
            visibilityButton = $x("//span[contains(text(),'filter_list')]"),
            paginationFieldIsVisible = $(".bottom-toolbar.ng-star-inserted"),
            numberOfRecords = $(".rows-count.ng-star-inserted"),
            verticalScrolling = $(".support span"),
            advancedSearchWindow = $(byText("filter_alt")),
            nameObjectType = $(byText("Тип объекта")),
            fieldSelectValue = $(".selector-parameters-item.selector-parameters-combo"),
            nameProblemObject = $(byText("Проблемный объект")),
            nameOfThePlaceOfAttraction = $(byText("Место притяжения")),
            publicationOnOpenInformationResources =
                    $(byText("К публикации на открытых информационных ресурсах")),
            forPublicationOnMosRu = $(byText("К публикации на mos.ru")),
            nameCulturalHeritageSite = $(byText("Объект культурного наследия")),
            infectiousDiseasesHospitalCovid19 =
                    $(byText("Инфекционная больница covid-19")),
            nameCatalogNumberEHD = $(byText("Номер каталога ЕХД")),
            ecdCatalogNumberField = $("input[placeholder='Введите значение']"),
            clearFiltersButton = $(byText("Очистить фильтры")),
            advancedSearchBarButton = $(byText("Скрыть панель расширенного поиска")),
            pressTheColumnVisibilityButton = $x("//span[contains(text(),'filter_list')]");

    @Step("Проверить, что таблица, содержащая информацию об объектах (витрина объектов)," +
            " состоящая из следующих столбцов: №, Ссылка, Округ, Район, Отрасль, Вид объекта, Наименование объекта," +
            " Адресный ориентир, Ответсвенный орган исполнительной власти, Особый объект, Объект мастера плана," +
            " Дата создания объекта, Адресс ссылки")
    public void tableContainingColumnNames() {
        ElementsCollection refs = $$(".ag-root.ag-unselectable.ag-layout-normal > div");
        List<String> columnNames = new ArrayList<>();
        for (int i = 13; i < refs.size(); i++)
            columnNames.add(refs.get(i).getAttribute("ref"));
    }

    @Step("Проверить наименования:Объекты по программе Мой район")
    public void nameObjectsUnderMyDistrictProgram() {
        myDistrictProgram.shouldBe(visible, defaultTimeout());
    }

    @Step("Проверить, что активная кнопка Экспорт в Excel")
    public void exportToExcelButton() {
        excelButton.shouldBe(visible);
    }

    @Step("Проверить, что мультипоиск с текстом-заполнителем из атибутов," +
            " по которым возможен поиск Адрес или наименование объекта")
    public void multipleSearchWithPlaceholderTextFromAttributes() {
        placeholderTextFromAttributes.shouldBe(visible);
    }

    @Step("Проверить, что активная кнопка Найти")
    public void checkThatTheFindButtonIsActive() {
        buttonIsActive.shouldBe(visible);
    }

    @Step("Проверить, что активная кнопка сбросить")
    public void checkThatTheResetButtonIsActive() {
        resetButtonIsActive.shouldBe(visible);
    }

    @Step("Проверить, что активна кнопка Расширенный поиск")
    public void makeSureTheAdvancedSearchButtonIsActive() {
        advancedSearchButtonIsActive.shouldBe(visible);
    }

    @Step("Проверить, что активна кнопка Видимость столбцов")
    public void columnVisibilityButton() {
        visibilityButton.shouldBe(visible);
    }

    @Step("Проверить наличие карточек в реестре")
    public void checkTheAvailabilityOfCardsInTheRegistry() {
        cardsInTheRegistry.shouldHave(sizeGreaterThan(0));
    }

    @Step("Проверить, что поле пагинация отображается")
    public void checkThatThePaginationFieldIsVisible() {
        paginationFieldIsVisible.shouldBe(visible);
    }

    @Step("Проверить, что счетчик общего количества имеет запись Всего записей")
    public void theRecordCountIsEqualToTheTotalNumberOfRecords() {
        numberOfRecords.shouldHave(text("Всего записей"));
    }

    @Step("Проверить, что работает вертикальный скролл")
    public void checkingVerticalScrolling() {
        verticalScrolling.scrollTo();
    }

    @Step("Проверить, что работает горизонтальный скролл")
    public void checkingHorizontalScrolling() {
        Selenide.executeJavaScript("window.scrollBy(5000, 500)");
    }

    @Step("Проверить, что открывается окно Расширенный поиск")
    public void openingTheAdvancedSearchWindow() {
        advancedSearchWindow.shouldBe(visible).click();
    }

    @Step("Проверить, что отображается название Тип объекта")
    public void displayNameObjectType() {
        nameObjectType.shouldBe(visible);
    }

    @Step("Проверить, что отображается поле выбирете значение")
    public void displayFieldSelectValue() {
        fieldSelectValue.shouldBe(visible);
    }

    @Step("Проверить, что отображается название Проблемный объект")
    public void displayNameProblemObject() {
        nameProblemObject.shouldBe(visible);
    }

    @Step("Проверить, что отображается название Место притяжения")
    public void displayingTheNameOfThePlaceOfAttraction() {
        nameOfThePlaceOfAttraction.shouldBe(visible);
    }

    @Step("Проверить, что отображается название К публикации на открытых информационных ресурсах")
    public void titleDisplayForPublicationOnOpenInformationResources() {
        publicationOnOpenInformationResources.shouldBe(visible);
    }

    @Step("Проверить, что отображается название К публикации на mos.ru")
    public void titleDisplayForPublicationOnMosRu() {
        forPublicationOnMosRu.shouldBe(visible);
    }

    @Step("Проверить, что отображается название Объект культурного наследия")
    public void displayNameCulturalHeritageSite() {
        nameCulturalHeritageSite.shouldBe(visible);
    }

    @Step("Проверить, что отображается название Инфекционная больница covid-19")
    public void titleDisplayInfectiousDiseasesHospitalCovid19() {
        infectiousDiseasesHospitalCovid19.shouldBe(visible);
    }

    @Step("Проверить, что отображается название Номер каталога ЕХД")
    public void displayNameCatalogNumberEHD() {
        nameCatalogNumberEHD.shouldBe(visible);
    }

    @Step("Проверить, что отображается поле Номер каталога ЕХД")
    public void displayingTheECDCatalogNumberField() {
        ecdCatalogNumberField.shouldBe(visible);
    }

    @Step("Проверить, что отображается кнопка очистить фильтры")
    public void displayingTheClearFiltersButton() {
        clearFiltersButton.shouldBe(visible);
    }

    @Step("Проверить, что отображается кнопка Скрыть панель расширенного поиска")
    public void displayingTheHideAdvancedSearchBarButton() {
        advancedSearchBarButton.shouldBe(visible);
    }

    @Step("Проверить видимость элементов в кнопке видимость столбцов")
    public void displayingItemsInTheColumnVisibilityWindow(String[] expectedTexts) {
        pressTheColumnVisibilityButton.shouldBe(visible).click();
        for (int i = 13; i < expectedTexts.length; i++) {
            displayingItemsInTheColumnVisibilityWindow.get(i)
                    .shouldHave(text(expectedTexts[i]));
        }
    }
}




