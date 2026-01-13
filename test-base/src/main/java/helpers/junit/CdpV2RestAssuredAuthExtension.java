package helpers.junit;

import helpers.filter.CdpV2AuthFilter;
import io.restassured.RestAssured;
import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

import static config.ConfigHelper.getWebUrlCdpV2;

public class CdpV2RestAssuredAuthExtension implements BeforeAllCallback {

    private static final Object INIT_LOCK = new Object();
    private static volatile boolean initialized = false;

    private final int userId;

    public CdpV2RestAssuredAuthExtension(int userId) {
        this.userId = userId;
    }

    @Override
    public void beforeAll(ExtensionContext context) {
        if (initialized) return;

        synchronized (INIT_LOCK) {
            if (initialized) return;

            String baseUrl = getWebUrlCdpV2();
            if (baseUrl == null || baseUrl.isBlank()) {
                throw new IllegalStateException("Base URL for CdpV2 is empty");
            }

            RestAssured.baseURI = baseUrl;

            // Ставим один фильтр глобально (без списков/массивов)
            RestAssured.filters(new CdpV2AuthFilter(userId));

            RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();

            initialized = true;
        }
    }
}
