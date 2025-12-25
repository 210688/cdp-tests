package api.steps.constructor_form;

import io.restassured.response.Response;

import static authorization.spec.AuthSpec.givenServiceUserCdpV2;
import static data.endpoints.ConstructorFormEndpoint.DELETE_ROWS_IN_DICTIONARY;
import static helpers.BaseApiSteps.checkStatusCode;
import static io.qameta.allure.Allure.step;

public class DictionaryRowsSteps {

    private static final int HTTP_OK = 200;
/*
    private DictionaryRowsSteps() {}

    public static void deleteRow(int dictionaryId, int row) {
        deleteRows(dictionaryId, row);
    }


    public static void deleteRows(int dictionaryId, int... rows) {
        String pivotInstanceGuid =
                PivotInstanceSteps.getPivotInstanceId(String.valueOf(dictionaryId));

        deleteRowsByPivot(pivotInstanceGuid, rows);
    }*/

    public static Response deleteRowsByPivot(String pivotInstanceGuid, int[] rows) {
        return step("Удалить строки из справочника (pivot=" + pivotInstanceGuid + ")", () -> {
            String url = DELETE_ROWS_IN_DICTIONARY.getUrlWithParams(pivotInstanceGuid);
            Response response = givenServiceUserCdpV2()
                    .body(rows)
                    .post(url)
                    .then()
                    .extract().response();
            checkStatusCode(response.statusCode(), HTTP_OK);
            return response;
        });
    }
}

