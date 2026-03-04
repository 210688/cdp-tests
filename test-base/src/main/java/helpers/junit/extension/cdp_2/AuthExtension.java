package helpers.junit.extension.cdp_2;

import data.enums.cdp_2.TestUser;
import helpers.filter.cdp_2.AuthFilter;
import helpers.junit.annotations.cdp_2.AuthorizedAs;
import io.restassured.RestAssured;
import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

import java.lang.annotation.Annotation;

import static config.ConfigHelper.getWebUrlCdpV2;

public class AuthExtension implements BeforeAllCallback {

    @Override
    public void beforeAll(ExtensionContext context) {
        Class<?> testClass = context.getTestClass()
                .orElseThrow(() -> new RuntimeException("Не найден testClass"));

        AuthorizedAs auth = findAuthorizedAs(testClass);

        TestUser user = auth.value();

        String baseUrl = getWebUrlCdpV2();
        if (baseUrl == null || baseUrl.isBlank()) {
            throw new IllegalStateException("URL is empty");
        }

        RestAssured.baseURI = baseUrl;
        RestAssured.filters(new AuthFilter(user.getUserId()));
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
    }

    private AuthorizedAs findAuthorizedAs(Class<?> testClass) {
        // 1) Прямая аннотация
        AuthorizedAs direct = testClass.getAnnotation(AuthorizedAs.class);
        if (direct != null) return direct;

        // 2) Meta-annotation: @AsServiceUser -> @AuthorizedAs(...)
        for (Annotation a : testClass.getAnnotations()) {
            AuthorizedAs meta = a.annotationType().getAnnotation(AuthorizedAs.class);
            if (meta != null) return meta;
        }

        throw new RuntimeException(
                """
                        ОШИБКА 401: На тестовом классе нет @AuthorizedAs
                        Добавь: @AuthorizedAs(SERVICE_USER_)
                        или используй аннотацию из готовых типа @AsServiceUser"""
        );
    }
}