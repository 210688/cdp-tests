package steps;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import io.restassured.response.Response;

import java.io.IOException;

import static authorization.spec.AuthSpec.givenServiceUserCdpV2;
import static data.endpoints.ConstructorFormEndpoint.SAVE_OBJECT_PIVOT_ENDPOINT;
import static data.enums.loadTestFiles.DocumentValueProviderCF.getDocumentValueCF;
import static helpers.BaseApiSteps.checkStatusCode;
import static io.qameta.allure.Allure.step;
import static java.lang.String.format;
import static steps.ShablonObjectSteps.createModelReportFromFilter;
import static utils.FileUtils.readStringFromFile;

public class FilterService {

    /**
     * Существующий метод без дополнительных параметров (для обратной совместимости)
     */
    public static void createModelReportFromFilter(String reportId, String code, int dictionaryId,
                                                   int httpStatusCode) {
        createModelReportFromFilter(reportId, code, dictionaryId, httpStatusCode, (String[]) null);
    }

    /**
     * Расширенный метод с одним дополнительным параметром
     */
    public static void createModelReportFromFilter(String reportId, String code, int dictionaryId,
                                                   int httpStatusCode, String additionalParamJson) {
        createModelReportFromFilter(reportId, code, dictionaryId, httpStatusCode,
                additionalParamJson != null ? new String[]{additionalParamJson} : null);
    }

    /**
     * Основной метод с массивом дополнительных параметров (varargs)
     */
    public static void createModelReportFromFilter(String reportId, String code, int dictionaryId,
                                                   int httpStatusCode, String... additionalParamsJson) {
        step(format("Создание фильтра. ReportId=%s", reportId), () -> {
            try {
                String url = SAVE_OBJECT_PIVOT_ENDPOINT.getUrlWithParams(reportId);
                String template = readStringFromFile(getDocumentValueCF("MODEL_REPORT_SHABLON_FROM_FILTER"));

                String filledJson = template
                        .replace("{{code}}", code)
                        .replace("{{reportId}}", reportId)
                        .replace("{{dictionaryId}}", String.valueOf(dictionaryId));

                // Если есть дополнительные параметры - добавим их
                if (additionalParamsJson != null && additionalParamsJson.length > 0) {
                    ObjectMapper mapper = new ObjectMapper();
                    JsonNode rootNode = mapper.readTree(filledJson);

                    if (rootNode.has("parameters") && rootNode.get("parameters").isArray()) {
                        ArrayNode parameters = (ArrayNode) rootNode.get("parameters");

                        for (String paramJson : additionalParamsJson) {
                            if (paramJson != null && !paramJson.trim().isEmpty()) {
                                JsonNode paramNode = mapper.readTree(paramJson);

                                // Если передаем массив параметров - добавляем все элементы
                                if (paramNode.isArray()) {
                                    for (JsonNode node : paramNode) {
                                        parameters.add(node);
                                    }
                                } else {
                                    // Иначе добавим одиночный параметр
                                    parameters.add(paramNode);
                                }
                            }
                        }

                        filledJson = mapper.writeValueAsString(rootNode);
                    }
                }

                new ObjectMapper().readTree(filledJson);

                // Отправляем запрос
                Response response = givenServiceUserCdpV2()
                        .body(filledJson)
                        .post(url)
                        .then()
                        .extract()
                        .response();

                // Проверяем статус код
                checkStatusCode(response.statusCode(), httpStatusCode);

            } catch (IOException e) {
                throw new RuntimeException("Ошибка при чтении или парсинге JSON шаблона", e);
            }
        });
    }
}