package pages.cdp;

import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Step;
import utils.phoneVerification.AccountVerification;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Selenide.$;
import static java.lang.String.format;
import static utils.ContactUtils.getMaskedPhoneNumber;
import static utils.TimeoutProviderForDifferentEnvironments.defaultTimeout;


public class LoginSmsVerificationPage {

    private static final SelenideElement smsVerifyMessage = $(".timeLeft-inject");
    private final SelenideElement smsInput = $("#sms-code");
    private final SelenideElement confirmButton = $("#verifyBtn");

    private String getSmsVerifyMessage(String phoneNumber) {
        return format("Введите код подтверждения из SMS-сообщения, отправленного на номер %s", getMaskedPhoneNumber(phoneNumber));
    }

    @Step("Пройти верификацию по смс")
    public void verifyBySms(String phoneNumber) {
        checkSmsVerificationPage(phoneNumber);
        String smsVerificationCode = new AccountVerification().getPhoneCode(phoneNumber);
        fillCodeInputField(smsVerificationCode);
        clickConfirmButton();
    }

    @Step("Проверить открытие страницы верификации по СМС")
    public void checkSmsVerificationPage(String phoneNumber) {
        smsVerifyMessage.shouldHave(text(getSmsVerifyMessage(phoneNumber)), defaultTimeout());
    }

    @Step("Ввести значение в поле 'Код подтверждения'")
    public void fillCodeInputField(String verificationCode) {
        smsInput.val(verificationCode);
    }

    @Step("Нажать кнопку 'Подтвердить'")
    public void clickConfirmButton() {
        confirmButton.click();
    }
}
