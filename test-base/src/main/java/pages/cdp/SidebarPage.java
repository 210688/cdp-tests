package pages.cdp;

import com.codeborne.selenide.CollectionCondition;
import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import data.enums.Sidebar;
import io.qameta.allure.Step;
import pages.PageChecker;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selectors.byText;
import static com.codeborne.selenide.Selenide.*;
import static io.qameta.allure.Allure.step;
import static utils.TimeoutProviderForDifferentEnvironments.defaultTimeout;
import static utils.TimeoutProviderForDifferentEnvironments.uiTimeout;

/**
 * Описание навигатора.
 */

public class SidebarPage {

    @Step("Выбрать из раскрывающегося меню элемент списка {expectedTexts}")
    public void checkSubMenuList(Sidebar menuName, String[] expectedTexts) {
        ElementsCollection subMenuItems = $(byText(menuName.value()))
                .parent().parent()
                .sibling(0)
                .$$("div.name");
        subMenuItems.shouldHave(CollectionCondition.texts(expectedTexts));
    }

    @Step("Раскрыть список \"{sidebarMenu}\"")
    public SidebarPage clickSidebarMenu(Sidebar sidebarMenu) {
        $$("#sidebar_menu>div").find(text(sidebarMenu.value()))
                .should(visible, uiTimeout()).click();
        return this;
    }

    // Метод для перехода из меню в подменю
    @Step("Открыть раздел \"{menuName}\" в подраздел \"{subMenuName}\"")
    public SidebarPage goToSubMenu(Sidebar menuName, Sidebar subMenuName) {
        SelenideElement parentMenu = $(byText(menuName.value())).parent().parent();
        parentMenu
                .sibling(0).$$("div.name")
                .find(text(subMenuName.value()))
                .shouldBe(visible, defaultTimeout())
                .click();
        return this;
    }


    @Step("Проверить загрузку страницы пользователи")
    public void checkUserPageLoad(Sidebar user) {
        $(".pull-left").shouldHave(text(user.value()), defaultTimeout());
    }

    @Step("Проверить наличие списка в меню 'Информация'")
    public void checkInformationMenuContainsRegistries() {
        $(byText("Реестры")).should(visible);
    }

    @Step("Открыть раздел {sectionName} в навигаторе")
    public void goToSection(String sectionName) {
        $$("cdp-sidebar div").get(8).click();
        $(byText(sectionName)).click();
    }

    @Step("Открыть раздел задач пользователя")
    public void goToTasks() {
        $$("cdp-sidebar div").get(4).click();
        $(byText("Задачи")).click();
    }

    public SidebarPage goToSprit() {
        step("В навигаторе открыть раздел Выдача СПРИТ", () ->
                $(("a[href='/oasirx/sprit/#/app/sprit/list']")).click());

        return this;
    }

    public SidebarPage goToItmka() {
        step("Из боковой панели перейти в раздел Управление ИТ МКА", () ->
                $x("//span[text()='Управление ИТ МКА']").click());
        return this;
    }

    public SidebarPage goToViolations() {
        step("Из боковой панели перейти в раздел Нарушения ОГД", () ->
                $x("//span[text()='Нарушения ОГД']").click());

        return this;
    }

    public SidebarPage goToPkl() {
        step("Из боковой панели перейти в раздел ПКЛ", () ->
                $x("//span[text()='ПКЛ']").click());

        return this;
    }

    public SidebarPage goToPmt() {
        step("Из боковой панели перейти в раздел ПМТ", () ->
                $x("//span[text()='ПМТ']").click());

        return this;
    }

    public SidebarPage goToSzz() {
        step("Из боковой панели перейти в раздел СЗЗ", () ->
                $x("//span[text()='СЗЗ']").click());

        return this;
    }

    public void goToVri() {
        step("Из боковой панели перейти в раздел ВРИ", () ->
                $x("//span[text()='ВРИ']").click());

    }

    public SidebarPage goToApgr() {
        step("Из боковой панели перейти в раздел AПГР", () ->
                $x("//span[text()='АПГР']").click());
        return this;
    }

    @Step("Перейти из меню {menuName} в подменю {subMenuName}")
    public void clickSubMenuLis(Sidebar menuName, Sidebar subMenuName, int pageIndex) {
        $(byText(menuName.value()))
                .parent().parent()
                .sibling(0)
                .$$("div.name")
                .find(text(subMenuName.value()))
                .shouldBe(visible, defaultTimeout())
                .click();

        PageChecker pageChecker = new PageChecker();
        pageChecker.checkPageLoaded(pageIndex);

    }
}
