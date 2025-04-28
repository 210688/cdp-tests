package utils;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import models.account_verification.MobileVerifyData;
import org.awaitility.Awaitility;
import ru.mos.smart.models.account_verification.MobileVerifyData;

import java.util.List;
import java.util.Objects;

import static java.util.Arrays.asList;
import static java.util.concurrent.TimeUnit.SECONDS;
import static pages.SmsVerificationPage.getPhoneVerificationResponse;
import static ru.mos.smart.pages.SmsVerificationPage.getPhoneVerificationResponse;

public class AccountVerification {

    @Step("Получить код подтверждения по номеру телефона")
    public String getPhoneCode(String phoneNumber) {
        Response response = Awaitility
                .with()
                .pollDelay(1, SECONDS)
                .pollInterval(2, SECONDS)
                .atMost(15, SECONDS)
                .await()
                .until(() -> getPhoneVerificationResponse(phoneNumber),
                        r -> r.statusCode() == 200 && Objects.nonNull(r.body()));
        List<MobileVerifyData> mobileVerifyData = asList(response.as(MobileVerifyData[].class));
        return mobileVerifyData.stream()
                .filter(p -> Objects.nonNull(p.code()) && p.code().matches("^[0-9]{1,6}$"))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Код подтверждения по sms не найден"))
                .code();
    }
}
