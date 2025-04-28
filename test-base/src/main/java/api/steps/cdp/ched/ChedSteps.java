package api.steps.cdp.ched;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.response.Response;
import org.apache.http.HttpStatus;
import ru.mos.smart.models.ched.ChedData;

import java.io.File;
import java.nio.file.Files;
import java.util.List;

import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static ru.mos.smart.api.AuthorizationRequestToken.getAuthorizationToken;
import static ru.mos.smart.api.steps.base.BaseApiSteps.checkStatusCode;
import static ru.mos.smart.data.endpoints.ChedEndpoint.*;
import static ru.mos.smart.data.enums.DocumentValueProvider.getDocumentValue;

public class ChedSteps {

    public static Response receivingADocument(String id, int httpStatusCode) {
        return step("Получить документ", () -> {
            Response response = getAuthorizationToken()
                    //.accept("text/html;charset=utf-8")
                    .get(CHED_ENDPOINT.getPath() + "/async/" + id + "/downloads/")
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static void checkUploadFileInChed(ChedData errorMessageChed, String expectedErrorMessageChed) {
        step("Проверить, что отображаемое сообщение об ошибке соответствует ожидаемому значению" + expectedErrorMessageChed, () -> {
            List<String> actualErrorMessageList = errorMessageChed.getUserMessages();
            String actualErrorMessage = String.join(", ", actualErrorMessageList).trim();
            String expectedErrorMessage = expectedErrorMessageChed.trim();
            assertThat(actualErrorMessage)
                    .as("Ожидаемое сообщение об ошибке - [%s], фактическое сообщение - [%s]", expectedErrorMessage, actualErrorMessage)
                    .isEqualTo(expectedErrorMessage);
        });
    }
    public static void checkingTheResponseFromTheServer(String expectedResponse, Response response) throws JsonProcessingException {
        step("Проверить, что приходит ответ от сервера json сообщение с ошибкой: 'Получение документа: ресурс не найден, \" +\n" +
                "            \"Ошибка получения документа Загрузка файлов в ЦХЭД., Документ не найден.'", () -> {
            if (response.statusCode() == HttpStatus.SC_NOT_FOUND) {
                System.out.println("Ресурс не найден: " + response.getBody().asString());
                return;
            }
            JsonNode expectedJson = new ObjectMapper().readTree(expectedResponse);
            JsonNode actualJson = new ObjectMapper().readTree(response.getBody().asString());
            assertEquals(expectedJson, actualJson);
        });
    }
    public static Response uploadDocument(String id, int httpStatusCode) {
        return step("Загрузить документ с типом \"UPLOAD\"", () -> {
            Response response = getAuthorizationToken()
                    .get(CHED_ASYNC_ID_UPLOAD.getPath() + id + "/upload")
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }
    public static void checkThatTheUploadedDocumentComesWithTheTypeUpload(String expectedResponse, Response response) {
        step("Проверить, что приходит загрузжаемый документ с типом \"UPLOAD\"", () -> {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode expectedJson = mapper.readTree(expectedResponse);
            JsonNode actualJson = mapper.readTree(response.asString());
            assertEquals(expectedJson, actualJson);
        });
    }
    public static Response getADocumentWithTheTypeDownload(String id, int httpStatusCode) {
        return step("Получить документ с типом \"DOWNLOAD", () -> {
            Response response = getAuthorizationToken()

                    .get(CHED_ASYNC_ID_DOWNLOAD.getPath() + id + "/download")
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }
    public static void checkThatWeReceiveADocumentWithTheTypeDownload(String expectedResponse, Response response) {
         step("Проверить, что получаем документ с типом \"DOWNLOAD\"", () -> {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode expectedJson = mapper.readTree(expectedResponse);
            JsonNode actualJson = mapper.readTree(response.asString());
            assertEquals(expectedJson, actualJson);
        });
    }
    public static Response requestForDownloadStatusesWithTypeDownload(String id, int httpStatusCode) {
        return step("Запрос статусов загрузки с типом \"DOWNLOAD\"", () -> {
            Response response = getAuthorizationToken()
                    .get(CHED_ASYNC_STATUS_ID_DOWNLOAD.getPath() + id + "/download")
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }
    public static void checkThatWeReceiveADocumentWithTheTypeRequestForDownloadStatusesWithTheTypeDownload(String expectedResponse, Response response) {
        step("Проверить, что получаем документ с типом запрос статусов загрузки с типом \"DOWNLOAD\"", () -> {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode expectedJson = mapper.readTree(expectedResponse);
            JsonNode actualJson = mapper.readTree(response.asString());
            assertEquals(expectedJson, actualJson);
        });
    }
    public static Response requestForDownloadStatusesWithTypeUpload(String id, int httpStatusCode) {
        return step("Запрос статусов загрузки с типом \"DOWNLOAD\"", () -> {
            Response response = getAuthorizationToken()
                    .get(CHED_ASYNC_STATUS_ID_UPLOAD.getPath() + id + "/upload")
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }
    public static void checkThatWeReceiveADocumentWithTheTypeRequestForDownloadStatusesWithTheTypeUpload(String expectedResponse, Response response) {
        step("Проверить, что получаем документ с типом запрос статусов загрузки с типом \"UPLOAD\"", () -> {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode expectedJson = mapper.readTree(expectedResponse);
            JsonNode actualJson = mapper.readTree(response.asString());
            assertEquals(expectedJson, actualJson);
        });
    }
    public static Response getFullInformationAboutTheLogEntryOfTheDowloadDocumentOfAVirtualEntity(String logId, int httpStatusCode) {
        return step("Получить полную информацию записи лога документа \"DOWNLOAD\" виртуальной сущности" +
                " (включая состояние документа до и после внесения изменений)", () -> {
            Response response = getAuthorizationToken()
                    .get(CHED_LOG_ROW_LOGID.getPath() + logId)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response updateDocumentDataOfTheSpecifiedTypeDownloadPartialPatch(String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Обновить данные документа заданного типа \"DOWNLOAD\" (частичное) PATCH", () -> {
            String filePath = getDocumentValue("CHED_CRUD_PATCH_REQUEST");
            File requestMessage = new File(filePath);
            String requestBody = Files.readString(requestMessage.toPath());
            String url = String.format("%s/%s/%s?flagReindex=true&skipUnchanged=false", CHED_CRUD_PATCH.getPath(), anyDocumentTypeCode, id);
            Response response = getAuthorizationToken()
                    .body(requestBody)
                    .patch(url)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response updateDocumentDataOfTheSpecifiedTypeDownloadPartialPatchRename(String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Обновить данные документа заданного типа \"DOWNLOAD\" (частичное) PATCH", () -> {
            String filePath = getDocumentValue("CHED_CRUD_PATCH_REQUEST_RENAME");
            File requestMessage = new File(filePath);
            String requestBody = Files.readString(requestMessage.toPath());
            String url = String.format("%s/%s/%s?flagReindex=true&skipUnchanged=false", CHED_CRUD_PATCH.getPath(), anyDocumentTypeCode, id);
            Response response = getAuthorizationToken()
                    .body(requestBody)
                    .patch(url)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response updateDocumentDataOfTheSpecifiedTypeDownloadPartialPut(String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Обновить данные документа заданного типа \"DOWNLOAD\" (частичное) PUT", () -> {
            String filePath = getDocumentValue("CHED_CRUD_PATCH_REQUEST");
            File requestMessage = new File(filePath);
            String requestBody = Files.readString(requestMessage.toPath());
            String url = String.format("%s/%s/%s?flagReindex=true&skipUnchanged=false", CHED_CRUD_PATCH.getPath(), anyDocumentTypeCode, id);
            Response response = getAuthorizationToken()
                    .body(requestBody)
                    .put(url)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response updateDocumentDataOfTheSpecifiedTypeDownloadPartialPutRename(String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Обновить данные документа заданного типа \"DOWNLOAD\" (частичное) PUT", () -> {
            String filePath = getDocumentValue("CHED_CRUD_PATCH_REQUEST_RENAME");
            File requestMessage = new File(filePath);
            String requestBody = Files.readString(requestMessage.toPath());
            String url = String.format("%s/%s/%s?flagReindex=true&skipUnchanged=false", CHED_CRUD_PATCH.getPath(), anyDocumentTypeCode, id);
            Response response = getAuthorizationToken()
                    .body(requestBody)
                    .put(url)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response updateDocumentDataOfTheSpecifiedTypeDownloadFull(String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Обновить данные документа заданного типа \"DOWNLOAD\" (полное)", () -> {
            String filePath = getDocumentValue("CHED_CRUD_UPDATE_REQUEST");
            File requestMessage = new File(filePath);
            String requestBody = Files.readString(requestMessage.toPath());
            String url = String.format("%s/%s/%s?flagReindex=true&skipUnchanged=false", CHED_CRUD_UPDATE.getPath(), anyDocumentTypeCode, id);
            Response response = getAuthorizationToken()
                    .body(requestBody)
                    .put(url)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response updateDocumentDataOfTheSpecifiedTypeDownloadFullRename(String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Обновить данные документа заданного типа \"DOWNLOAD\" (полное)", () -> {
            String filePath = getDocumentValue("CHED_CRUD_UPDATE_REQUEST_RENAME");
            File requestMessage = new File(filePath);
            String requestBody = Files.readString(requestMessage.toPath());
            String url = String.format("%s/%s/%s?flagReindex=true&skipUnchanged=false", CHED_CRUD_UPDATE.getPath(), anyDocumentTypeCode, id);
            Response response = getAuthorizationToken()
                    .body(requestBody)
                    .put(url)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }
}

