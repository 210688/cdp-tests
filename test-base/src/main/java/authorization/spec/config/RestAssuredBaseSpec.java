package authorization.spec.config;

import helpers.filter.AllureRequestResponseFilter;
import io.restassured.config.LogConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.specification.RequestSpecification;

import static io.restassured.RestAssured.config;
import static io.restassured.config.LogConfig.logConfig;

public class RestAssuredBaseSpec {

    public static RequestSpecification baseSpec(RequestSpecification spec) {
        return spec.filter(new AllureRequestResponseFilter());
    }

    public static RestAssuredConfig getDefaultConfig() {
        return config().logConfig(logConfig().enableLoggingOfRequestAndResponseIfValidationFails());
    }
}
