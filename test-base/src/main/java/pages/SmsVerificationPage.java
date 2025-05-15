package pages;

import io.qameta.allure.Step;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;
import static utils.filter.LogFilter.filters;

public class SmsVerificationPage {
/*    @Step("Верификация по смс (если этот шаг появился)")
    public static void verifyBySms(String phoneNumber) {
        sleep(1000);
        System.out.println(phoneNumber + "Second");
        if ($("#otp").exists()) {
            String verificationCode = getPhoneVerificationResponse(phoneNumber);
            $("#otp").val(verificationCode).pressEnter();
        }
        if ($("#sms-code").exists()) {
            String verificationCode = getPhoneVerificationResponse(phoneNumber);
            $("#sms-code").val(verificationCode).pressEnter();
        }
        if ($("#cfmCode").exists()) {
            String recCode = getPhoneVerificationResponse(phoneNumber);
            $("#cfmCode").val(recCode).pressEnter();
        }
        if ($("#sms_code").exists()) {
            String recCode = getPhoneVerificationResponse(phoneNumber);
            $("#sms_code").val(recCode).pressEnter();
        }
    }*/

//path("[0].сode

    @Step("Получение кода подтверждения по номеру телефона")
    public static Response getPhoneVerificationResponse(String phoneNumber) {
        return given()
                .filter(filters().withCustomTemplates())
                .header("Authorization", "Basic c3VkaXItcWE6cVFCVjcwZkk0Yk13")
                .when()
                .get("https://test.krlb.ru/sudir/sms/?mobile={phoneNumber}&latest", phoneNumber)
                .then()
                .extract().response();
    }
}