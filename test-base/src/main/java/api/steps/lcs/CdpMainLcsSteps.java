package api.steps.lcs;

import io.restassured.response.Response;
import ru.mos.smart.api.CheckStatus;
import ru.mos.smart.models.lcs.ObjectCreator;
import ru.mos.smart.models.lcs.UserInfo;

import java.util.List;

import static io.qameta.allure.Allure.step;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static ru.mos.smart.api.AuthorizationRequestToken.getRequestTokenLcs;
import static ru.mos.smart.api.steps.lcs.Endpoints.OBJECT_CREATOR_ENDPOINT;

//@ExtendWith(TokenExtension.class)
public class CdpMainLcsSteps {

    private final CheckStatus checkStatus = new CheckStatus();

    public ObjectCreator postCreateFolderResponse(ObjectCreator expectedData) {
        return step("Создать папку", () -> {
            Response response = getRequestTokenLcs()
                    .body(expectedData)
                    .post(OBJECT_CREATOR_ENDPOINT)
                    .then()
                    .extract().response();
            checkStatus.checkResponseCode(response.statusCode(), 200);
            return response.as(ObjectCreator.class);
        });
    }

    public ObjectCreator createDictionaryResponse(ObjectCreator expectedData) {
        return step("Создать справочник c идентификатором " + expectedData.getId(), () -> {
            Response response = getRequestTokenLcs()
                    .body(expectedData)
                    .post(OBJECT_CREATOR_ENDPOINT)
                    .then()
                    .body(matchesJsonSchemaInClasspath("schemas/lcs/lcs.json"))
                    .extract().response();
            checkStatus.checkResponseCode(response.statusCode(), 200);
            return response.as(ObjectCreator.class);
        });
    }

    public ObjectCreator createReportResponse(ObjectCreator expectedData) {
        return step("Создать отчет", () -> { //c именем" + expectedData.getName()
            Response response = getRequestTokenLcs()
                    .body(expectedData)
                    .post(OBJECT_CREATOR_ENDPOINT)
                    .then()
                    .extract().response();
            checkStatus.checkResponseCode(response.statusCode(), 200);
            return response.as(ObjectCreator.class);
        });
    }

    public ObjectCreator createIndicatorResponse(ObjectCreator expectedData) {
        return step("Создать показатель", () -> {
            Response response = getRequestTokenLcs()
                    .body(expectedData)
                    .post(OBJECT_CREATOR_ENDPOINT)
                    .then()
                    .extract().response();
            checkStatus.checkResponseCode(response.statusCode(), 200);
            return response.as(ObjectCreator.class);
        });
    }

    public ObjectCreator createForm(ObjectCreator formData) {
        return step("Создать форму в конструкторе форм", () -> {
            Response response = getRequestTokenLcs()
                    .body(formData)
                    .post(OBJECT_CREATOR_ENDPOINT)
                    .then()
                    .extract().response();
            checkStatus.checkResponseCode(response.statusCode(), 200);
            return response.as(ObjectCreator.class);
        });
    }

    public ObjectCreator createCalendarDictionary(ObjectCreator calendarDictionaryData) {
        return step("Создать форму календарного справочника в конструкторе форм", () -> {
            Response response = getRequestTokenLcs()
                    .body(calendarDictionaryData)
                    .post(OBJECT_CREATOR_ENDPOINT)
                    .then()
                    .extract().response();
            checkStatus.checkResponseCode(response.statusCode(), 200);
            return response.as(ObjectCreator.class);
        });
    }

    public ObjectCreator createCalculationMethod(ObjectCreator calculationMethodData) {
        return step("Создать форму методика расчета в конструкторе форм", () -> {
            Response response = getRequestTokenLcs()
                    .body(calculationMethodData)
                    .post(OBJECT_CREATOR_ENDPOINT)
                    .then()
                    .extract().response();
            checkStatus.checkResponseCode(response.statusCode(), 200);
            return response.as(ObjectCreator.class);
        });
    }

    public UserInfo userInfo() {
        return step("Получить имя пользователя", () -> {
            Response response = getRequestTokenLcs()
                    .get("app/cdpmain/ecp-subjects/api/Authorization/UserInfo")
                    .then()
                    .extract().response();
            checkStatus.checkResponseCode(response.statusCode(), 200);
            return response.as(UserInfo.class);
        });
    }

    public void deleteFolderResponse(int folderId) {
        step("Удаление папки папки", () -> {
            Response response = getRequestTokenLcs()
                    .delete("app/cdpmain/repository/api/MetaObjects/" + folderId)
                    .then()
                    .extract().response();
            checkStatus.checkResponseCode(response.statusCode(), 200);
            return response;
        });
    }

    public Response getAllObjects() {
        return step("Получение всех объектов", () -> {
            Response response = getRequestTokenLcs()
                    .get("app/cdpmain/repository/api/MetaObjects/GetAll")
                    .then()
                    .extract().response();
            checkStatus.checkResponseCode(response.statusCode(), 200);
            return response;
        });
    }

    public void deleteFoldersWithName(String folderName) {
        Response allObjectsResponse = getAllObjects();
        List<ObjectCreator> allObject = allObjectsResponse
                .jsonPath()
                .getList("", ObjectCreator.class);
        for (ObjectCreator object : allObject) {
            if (folderName.equals(object.getName())) {
                int folderId = object.getId();
                deleteFolderResponse(folderId);
            }
        }
    }
}


