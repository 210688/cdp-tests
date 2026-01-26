package authorization.spec.cdp_2;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.specification.RequestSpecification;
import io.restassured.filter.log.LogDetail;

import static authorization.spec.AuthSpec.WEB_URL_CDP_V2;
import static authorization.spec.RestAssuredBaseSpec.baseSpec;
import static io.restassured.RestAssured.given;
import static io.restassured.filter.log.LogDetail.URI;
import static io.restassured.http.ContentType.JSON;

public class AuthorizationSpec {

    private static RequestSpecification serviceUserSpec;

    public static RequestSpecification givenServiceUser() {
        if (serviceUserSpec == null) {
            serviceUserSpec = buildServiceUserSpec();
        }
        return given(serviceUserSpec);
    }

    private static RequestSpecification buildServiceUserSpec() {
        return baseSpec(
                new RequestSpecBuilder()
                        .setBaseUri(WEB_URL_CDP_V2)
                        .setContentType(JSON)
                        .log(URI)
                        .build()
        );
    }
}