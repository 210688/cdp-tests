package api.steps.catalog;

import io.restassured.response.Response;
import ru.mos.smart.api.CheckStatus;
import ru.mos.smart.models.catalog.CatalogDoc;

import static io.qameta.allure.Allure.step;
import static ru.mos.smart.api.AuthorizationRequestToken.getTokenBearer;
import static ru.mos.smart.data.endpoints.CatalogsEndpoint.CATALOG_ENDPOINT;


public class CatalogRestApi {
    public static CheckStatus checkStatus = new CheckStatus();


    /**
     * Запрос на получение информации обо всех каталогах
     *
     * @return информация обо всех каталогах
     */
    public static CatalogDoc getAllCatalogDocument() {
        return step("Получить информацию обо всех каталогах'", () -> {
            Response response = getTokenBearer()
                    .get(CATALOG_ENDPOINT.getUrl() + "/all")
                    .then()
                    .extract().response();
            checkStatus.checkResponseCode(response.statusCode(), 200);
            return null;
        });
    }
}