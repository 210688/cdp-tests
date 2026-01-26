package helpers.junit.extension.cdp_2;

import data.enums.cdp_2.TestUser;
import helpers.filter.cdp_2.AuthFilter;
import helpers.junit.annotations.cdp_2.AuthorizedAs;
import helpers.junit.annotations.cdp_2.ServiceUser;
import io.restassured.RestAssured;
import org.junit.jupiter.api.extension.AfterAllCallback;
import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

import static config.ConfigHelper.getWebUrlCdpV2;

public class AuthExtension implements BeforeAllCallback {

    @Override
    public void beforeAll(ExtensionContext context) {
        ServiceUser serviceUser = context.getTestClass()
                .map(c -> c.getAnnotation(ServiceUser.class))
                .orElseThrow(() ->
                        new RuntimeException(
                                "ОШИБКА 401: На тестовом классе нет @ServiceUser\n" +
                                        "Добавь аннотацию: @ServiceUser над классом"));

        AuthorizedAs auth = serviceUser.annotationType()
                .getAnnotation(AuthorizedAs.class);

        if (auth == null) {
            throw new RuntimeException(
                    "ОШИБКА: У @ServiceUser нет @AuthorizedAs внутри"
            );
        }

        TestUser user = auth.user();

        String baseUrl = getWebUrlCdpV2();
        if (baseUrl == null || baseUrl.isBlank()) {
            throw new IllegalStateException("URL is empty");
        }

        RestAssured.baseURI = baseUrl;
        RestAssured.filters(new AuthFilter(user.getUserId()));
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
    }
}