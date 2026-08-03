package pages.cdp;

import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.Selectors;
import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Param;
import io.qameta.allure.Step;
import lombok.NonNull;
import models.cdp.lcs.ObjectCreator;
import utils.TimeoutProviderForDifferentEnvironments;

import java.util.Map;

import static com.codeborne.selenide.CollectionCondition.sizeGreaterThan;
import static com.codeborne.selenide.Condition.interactable;
import static com.codeborne.selenide.Condition.visible;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$$;
import static config.ConfigHelper.getEnvironment;
import static io.qameta.allure.Allure.step;
import static io.qameta.allure.model.Parameter.Mode.HIDDEN;
import static org.assertj.core.api.Assertions.assertThat;
import static utils.TimeoutProviderForDifferentEnvironments.longestTimeout;

public class CdpMainPage {
    private final SelenideElement
            specialInTheFieldSymbols = $(Selectors.byName("search"));
    private final ElementsCollection tableIsEmpty = $$(".table-responsive");
    private final Map<String, Map<String, Integer>> formEndpoints = Map.of(
            "mainPage", Map.of(
                    "stage", 456,
                    "preprod", 201,
                    "prod", 185
            ),
            "opportunities", Map.of(
                    "stage", 507,
                    "preprod", 183,
                    "prod", 167
            ),
            "register", Map.of(
                    "stage", 1624,
                    "preprod", 559,
                    "prod", 230
            ),
            "news", Map.of(
                    "stage", 1623,
                    "preprod", 536,
                    "prod", 207
            )
    );

    public CdpMainPage checkIdFormMainPage(@Param(mode = HIDDEN) @NonNull ObjectCreator actualIdForm) {
        checkIdForm("mainPage", actualIdForm);
        return this;
    }

    public CdpMainPage checkIdFormOpportunities(@Param(mode = HIDDEN) @NonNull ObjectCreator actualIdOpportunities) {
        checkIdForm("opportunities", actualIdOpportunities);
        return this;
    }

    public CdpMainPage checkIdFormRegister(@Param(mode = HIDDEN) @NonNull ObjectCreator actualIdRegister) {
        checkIdForm("register", actualIdRegister);
        return this;
    }

    public CdpMainPage checkIdFormNews(@Param(mode = HIDDEN) @NonNull ObjectCreator actualIdNews) {
        checkIdForm("news", actualIdNews);
        return this;
    }

    private void checkIdForm(String formName, ObjectCreator actualId) {
        String environment = getEnvironment();
        Map<String, Integer> endpoints = formEndpoints.get(formName);
        if (endpoints == null) {
            throw new IllegalArgumentException("Не найдены данные для формы: " + formName);
        }
        Integer endpoint = endpoints.getOrDefault(environment, null);
        if (endpoint == null) {
            throw new IllegalArgumentException("Не передан environment: " + environment);
        }
        step("Проверить, что тело ответа содержит ожидаемый id формы " + actualId.getId(), () -> {
            Integer actualIdValue = actualId.getId();
            assertThat(actualIdValue)
                    .overridingErrorMessage("Тело ответа должно содержать id формы " + actualId.getId())
                    .isEqualTo(endpoint);
        });
    }

    public void checkCodeForm(ObjectCreator actualRegisterCode, String expectedRegisterCode) {
        step("Проверить, что тело ответа содержит ожидаемый code " + expectedRegisterCode, () -> {
            String actualSourceValue = actualRegisterCode.getCode();
            assertThat(actualSourceValue)
                    .overridingErrorMessage("Ожидаемый code формы - %s, фактический code формы - %s",
                            expectedRegisterCode, actualSourceValue)
                    .isEqualTo(expectedRegisterCode);
        });
    }

    @Step("Ввести в поле \"Найти задачу\" спец. символы")
    public CdpMainPage enterSpecialInTheFieldSymbols(String value) {
        specialInTheFieldSymbols
                .shouldBe(visible, TimeoutProviderForDifferentEnvironments.longTimeout())
                .shouldBe(interactable, TimeoutProviderForDifferentEnvironments.defaultTimeout())
                .setValue(value).pressEnter();
        return this;
    }

    @Step("Ввести в поле \"Найти задачу\" латинские буквы")
    public CdpMainPage enterLatinLettersInTheFindTaskField(String value) {
        specialInTheFieldSymbols.shouldBe(visible, longestTimeout())
                .setValue(value)
                .pressEnter();
        return this;
    }

    @Step("Проверить, что таблица пустая")
    public void checkThatTheTableIsEmpty() {
        tableIsEmpty.shouldHave(sizeGreaterThan(0));
    }
}


