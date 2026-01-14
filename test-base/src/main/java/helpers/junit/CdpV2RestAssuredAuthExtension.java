package helpers.junit;

import helpers.filter.CdpV2AuthFilter;
import io.restassured.RestAssured;
import io.restassured.spi.AuthFilter;
import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

import static config.ConfigHelper.getWebUrlCdpV2;

public class CdpV2RestAssuredAuthExtension implements BeforeAllCallback {

    private final int userId;

    public CdpV2RestAssuredAuthExtension(int userId) {
        this.userId = userId;
    }

    @Override
    public void beforeAll(ExtensionContext context) {
        String baseUrl = getWebUrlCdpV2();
        if (baseUrl == null || baseUrl.isBlank()) {
            throw new IllegalStateException("Base URL is empty");
        }

        RestAssured.baseURI = baseUrl;
        RestAssured.filters(new CdpV2AuthFilter(userId));
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
    }
}
