package api.steps.cdp.exelImport;

import io.restassured.response.Response;
import utils.FileUtils;


import static authorization.spec.AuthSpec.givenServiceUser;
import static data.endpoints.ExelEndpoint.*;
import static data.enums.loadTestFiles.DocumentValueProvider.getDocumentValue;
import static helpers.BaseApiSteps.checkStatusCode;
import static io.qameta.allure.Allure.step;;


public class ExelImportApiSteps {
    public static Response getDocumentTypes(String anyDocumentTypeCode, int httpStatusCode) {
        return step("Получить описание типа документа", () -> {
            Response response = givenServiceUser()
                    .get(EXEL_IMPORT_DOCUMENT_TYPES.getPath() + anyDocumentTypeCode)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getTheConfigurationForTheSpecifiedDocumentType(int httpStatusCode) {
        return step("Получить конфигурацию для указанного типа документа", () -> {
            Response response = givenServiceUser()
                    .get(EXEL_CONFIG_CONTROLLER.getPath() + "?docType=" + "WORK&subsystem=" + "MR_PROGRAM&system=MR")
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response updateConfigurationForTheSpecifiedDocumentType
            (String docType, String subsystem, String system, int httpStatusCode) {
        return step("Обновить конфигурацию для указанного типа документа", () -> {
            String requestBody = FileUtils.readStringFromFile(getDocumentValue("EXEL_RULES"));
            Response response = givenServiceUser()
                    .body(requestBody)
                    .put(EXEL_CONFIG_UPDATE.getPath() + "?docType=" + docType + "&subsystem=" + subsystem + "&system=" + system)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getTheNumberOfDocumentsWithTheGivenTypeReport(String anyDocumentTypeCode, int httpStatusCode) {
        return step("Получить количество документов с заданным типом \"REPORT\"", () -> {
            Response response = givenServiceUser()
                    .get(EXEL_IMPORT_CRUD_COUNT.getPath() + anyDocumentTypeCode)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }

    public static Response getDocumentOfTheSpecifiedTypeReportByIdentifier(String anyDocumentTypeCode, String id, int httpStatusCode) {
        return step("Получить документ заданного типа \"REPORT\" по идентификатору", () -> {
            String url = String.format("%s/%s/%s", EXEL_IMPORT_CRUD_FETCH.getPath(), anyDocumentTypeCode, id);
            Response response = givenServiceUser()
                    .get(url)
                    .then()
                    .extract()
                    .response();
            checkStatusCode(response.statusCode(), httpStatusCode);
            return response;
        });
    }
}
