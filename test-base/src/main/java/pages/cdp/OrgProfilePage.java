package pages.cdp;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Selectors.byText;
import static com.codeborne.selenide.Selenide.*;
import static io.qameta.allure.Allure.step;

public class OrgProfilePage {
    private final SelenideElement
            nameFieldSpecialSymbols = $(".formly-input-text__control.medium"),
            applyButton = $(".btn-type-main"),
            noEntriesInTheCapabilities = $(".bs-text-ex__h4"),
            entriesInTheRegistries = $(".bs-text-ex__h4"),
            organizationProfilesRegistryOpens = $(byText("Профили организаций")),
            findButton = $(".btn-search"),
            nameInTheTable = $(byText("DEPARTAMENT_STROITELSTVA_GORODA_MOSKVI")),
            cardOpens = $(byText("Карточка")),
    //filterButton = $(".fa.fa-filter"),
            filterButton = $(".btn.btn-type-basic.default"),
            searchField = $(".form-control.input-lg");
    private final ElementsCollection
            registryNameField = $$("trv-input");


    @Step("Нажать на кнопку \"Фильтр\"")
    public OrgProfilePage clickOnTheFilterButton() {
        filterButton.shouldHave(text("Фильтр")).click();
        return this;
    }


    public OrgProfilePage enterInTheNameFieldSpecialSymbols(String specSymbols) {
        step("Ввести в поле \"Название\" спец. символы", () -> {
            nameFieldSpecialSymbols.setValue(specSymbols);
        });
        return this;
    }

    @Step("Ввести в поле \"Название\" ")
    public OrgProfilePage enterTheLatinAlphabetInTheNameField(String latinLetters) {
        step("Ввести в поле \"Название\" латинские буквы", () -> {
            nameFieldSpecialSymbols.setValue(latinLetters);
        });
        return this;
    }

    public OrgProfilePage enterLatinLettersInTheRegistryNameField(String latinLetters) {
        step("Ввести в поле \"Название реестра\" латинские буквы", () -> {
            registryNameField.get(0).$("input").setValue(latinLetters);
        });
        return this;
    }

    public OrgProfilePage enterSpecialInTheRegisterNameFieldSymbols(String specSymbols) {
        step("Ввести в поле \"Название реестра\" спец. символы", () -> {
            registryNameField.get(0).$("input").setValue(specSymbols);
        });
        return this;
    }

    public OrgProfilePage enterTheLatinAlphabetInTheInformationHolderField(String latinLetters) {
        step("Ввести в поле \"Обладатель информации\" латинские буквы", () -> {
            registryNameField.get(1)
                    .$("input").setValue(latinLetters).pressEnter();
        });
        return this;
    }

    public OrgProfilePage enterSpecialInformationInTheInformationHolderFieldSymbols(String specSymbols) {
        step("Ввести в поле \"Обладатель информации\" спец. символы", () -> {
            registryNameField.get(1).$("input").setValue(specSymbols);
        });
        return this;
    }

    @Step("Нажать кнопку \"Применить\"")
    public OrgProfilePage clickTheApplyButton() {
        applyButton.click();
        return this;
    }

    @Step("Проверить, что нет ни одной записи в возможностях")
    public void checkThatThereAreNoEntriesInTheCapabilities() {
        noEntriesInTheCapabilities.shouldHave(text("Всего возможностей — 0"));
    }


    @Step("Проверить, что нет ни одной записи в реестрах")
    public OrgProfilePage checkThatThereAreNoEntriesInTheRegistries() {
        entriesInTheRegistries.shouldHave(text("Всего реестров — 0"));
        return this;
    }

    @Step("Проверить, что реестр \"Профили организаций\" открывается")
    public OrgProfilePage checkThatTheOrganizationProfilesRegistryOpens() {
        switchTo().window(1);
        organizationProfilesRegistryOpens.shouldHave(text("Профили организаций"));
        return this;
    }

    @Step("Ввести в поле \"Поиск\" название")
    public OrgProfilePage enterTheNameInTheSearchField() {
        searchField.setValue("DEPARTAMENT_STROITELSTVA_GORODA_MOSKVI");
        return this;
    }

    @Step("Нажать кнопку \"Найти\"")
    public OrgProfilePage clickTheFindButton() {
        findButton.click();
        return this;
    }

    @Step("Нажать на наименование в таблице")
    public OrgProfilePage clickOnTheNameInTheTable() {
        nameInTheTable.click();
        return this;
    }

    @Step("Проверить, что открывается карточка")
    public OrgProfilePage checkThatTheCardOpens() {
        cardOpens.shouldHave(text("Карточка"));
        return this;
    }
}
