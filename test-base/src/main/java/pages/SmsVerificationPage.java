package pages;

import io.qameta.allure.Step;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;
import static utils.filter.LogFilter.filters;


public class SmsVerificationPage {

    @Step("Получение кода подтверждения по номеру телефона")
    public static Response getPhoneVerificationResponse(String phoneNumber) {
        return given()
                .filter(filters().withCustomTemplates())
                .log().uri()
                .header("Authorization", "Basic c3VkaXItcWE6cVFCVjcwZkk0Yk13")
                .when()
                .get("https://test.krlb.ru/sudir/sms/?mobile={phoneNumber}&latest", phoneNumber)
                .then()
                .extract().response();
    }
}