package ru.mos.smart.cdp.filestore;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.response.Response;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import static authorization.spec.AuthSpec.givenServiceUser;
import static config.ConfigHelper.getApplicationUrl;
import static helpers.BaseApiSteps.checkStatusCode;
import static io.qameta.allure.Allure.step;
import static org.junit.jupiter.api.Assertions.assertFalse;

public class FilestoreUtils {

    @Test
    void getFolderIdInFolder() throws IOException {
        Response response = getAllFolderId(200);
        List<String> testingFolderIds = getFolderIdsForTesting(response);
        assertFalse(testingFolderIds.isEmpty(), "Список ID папок для тестирования не должен быть пустым");
        System.out.println("Найдены ID папок для тестирования: " + testingFolderIds);
    }

    public static Response getAllFolderId(int httpStatusCode) {
        return  step("Получить все папки", () -> {
            Response response = givenServiceUser()
                    .get("filestore/v2/folder/folderContent/cad7cb65-162b-43c5-9cf2-4924a7fdd625/1level?systemCode=AUTOTEST")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }




    public static List<String> getFolderIdsForTesting(Response response) throws IOException {
        List<String> testingFolderIds = new ArrayList<>();
        String jsonResponse = response.getBody().asString();

        ObjectMapper mapper = new ObjectMapper();
        JsonNode rootNode = mapper.readTree(jsonResponse);

        JsonNode foldersNode = rootNode.path("folders");
        if (foldersNode.isArray()) {
            for (JsonNode folderNode : foldersNode) {
                JsonNode attrsNode = folderNode.path("attrs");
                if (attrsNode.has("folderTypeID")) {
                    String folderTypeId = attrsNode.path("folderTypeID").asText();
                    if ("Для тестирования".equals(folderTypeId)) {
                        String folderId = folderNode.path("id").asText();
                        testingFolderIds.add(folderId);
                    }
                }
            }
        }

        return testingFolderIds;
    }
}
