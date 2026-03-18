package authorization.constructorForm2.spec;

import data.enums.cdp_2.TestUser;
import helpers.constructorForm.TestUserContext;
import helpers.filter.cdp_2.AuthFilter;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.specification.RequestSpecification;

import static authorization.spec.AuthSpec.WEB_URL_CDP_V2;
import static authorization.spec.RestAssuredBaseSpec.baseSpec;
import static data.enums.cdp_2.TestUser.SERVICE_USER_CDP_V2;
import static io.restassured.RestAssured.given;
import static io.restassured.filter.log.LogDetail.URI;
import static io.restassured.http.ContentType.JSON;

public class AuthorizationSpec {

    private static final RequestSpecification BASE_SPEC = baseSpec(
            new RequestSpecBuilder()
                    .setBaseUri(WEB_URL_CDP_V2)
                    .setContentType(JSON)
                    .log(URI)
                    .build()
    );

    public static RequestSpecification givenAs() {
        TestUser user = TestUserContext.get();
        return givenAs(user);
    }

    public static RequestSpecification givenAs(TestUser user) {
        return given()
                .spec(BASE_SPEC)
                .filter(new AuthFilter(user.getUserId()));
    }

    // Для удаления объектов
    public static RequestSpecification givenAsServiceUser() {
        return givenAs(SERVICE_USER_CDP_V2);
    }
}
