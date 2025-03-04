package authorization;

import io.restassured.response.Response;

import java.util.HashMap;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static io.restassured.http.ContentType.URLENC;

public class BearAuthorization {
    public static String accessToken;

    //Авторизация api
    public static String getAccessToken() {

        if (accessToken == null) accessToken = authorization();
        return accessToken;
    }

    public static String authorization() {
        String data = "grant_type=password" +
                "&username=" + "serviceuser_autotest" +
                "&password=" + "DZiqehUq" +
                "&client_id=app-lcs" +
                "&client_secret=" + "68d2ea1e-0f14-4cb7-9cfc-11d7907b8767";
        Response response = given()
                .header("Accept", "application/json")
                .header("X-Requested-With", "XMLHttpRequest")
                .contentType(URLENC)
                .body(data)
                .when()
                .post("https://smart-id-test.mos.ru/iam/auth/realms/smart/protocol/openid-connect/token")
                .then()
                .statusCode(200)
                .extract().response();
        //.extract().path("access_token");
        System.out.println("Response Body: " + response.getBody().asString());

        return accessToken;
    }

    public static String getToken() {
        String baseUrl = "https://smart-id-test.mos.ru/iam/auth/realms/smart/protocol/openid-connect/token";

        Map<String, String> params = new HashMap<>();
        params.put("grant_type", "password");
        params.put("username", "serviceuser_autotest");
        params.put("password", "DZiqehUq");
        params.put("client_id", "app-lcs");
        params.put("client_secret", "68d2ea1e-0f14-4cb7-9cfc-11d7907b8767");

        Response response = given()
                .contentType("application/x-www-form-urlencoded")
                .formParams(params)
                .post(baseUrl);

        if (response.getStatusCode() == 200) {
            return response.jsonPath().getString("access_token");
        } else {
            throw new RuntimeException("Ошибка при получении токена: " + response.getStatusCode() + " - " + response.getBody().asString());
        }
    }

    public static void main(String[] args) {
        String token = getToken();
        System.out.println("Полученный токен: " + token);
    }
}
