package helpers.filter;

import io.qameta.allure.attachment.DefaultAttachmentProcessor;
import io.qameta.allure.attachment.FreemarkerAttachmentRenderer;
import io.qameta.allure.attachment.http.HttpRequestAttachment;
import io.qameta.allure.attachment.http.HttpResponseAttachment;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.filter.FilterContext;
import io.restassured.http.Header;
import io.restassured.http.Headers;
import io.restassured.internal.support.Prettifier;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static helpers.filter.AttachmentType.TEXT_JSON;
import static helpers.filter.AttachmentsHelper.attachByType;
import static java.lang.String.format;

public class AllureRequestResponseFilter extends AllureRestAssured {

    private static final Logger log = LoggerFactory.getLogger(AllureRequestResponseFilter.class);

    private static final String REQUEST_TEMPLATE_PATH = "request.ftl";
    private static final String RESPONSE_TEMPLATE_PATH = "response.ftl";
    private static final String REQUEST_ATTACHMENT_NAME = "Request data";
    private static final int MAX_BODY_SIZE = 100_000; // 100 KB — безопасный лимит

    private final boolean withoutResponse;

    public AllureRequestResponseFilter() {
        this(false);
    }

    public AllureRequestResponseFilter(boolean withoutResponse) {
        this.withoutResponse = withoutResponse;
    }

    @Override
    public Response filter(FilterableRequestSpecification requestSpec, FilterableResponseSpecification responseSpec, FilterContext filterContext) {
        Prettifier prettifier = new Prettifier();

        // --- ЛОГИРУЕМ ЗАПРОС ---
        Map<String, String> headers = headersToMap(requestSpec.getHeaders());
        String fullUrl = buildFullUrl(requestSpec.getURI(), requestSpec.getQueryParams());

        HttpRequestAttachment requestAttachment = HttpRequestAttachment.Builder
                .create(REQUEST_ATTACHMENT_NAME, fullUrl)
                .setMethod(requestSpec.getMethod())
                .setHeaders(headers)
                .build();
        new DefaultAttachmentProcessor().addAttachment(requestAttachment, new FreemarkerAttachmentRenderer(REQUEST_TEMPLATE_PATH));

        // Логируем тело запроса — с защитой
        String requestBody = prettifier.getPrettifiedBodyIfPossible(requestSpec);
        if (isNotBlank(requestBody)) {
            if (requestBody.length() > MAX_BODY_SIZE) {
                attachByType("Request body", TEXT_JSON, "[BODY TOO LARGE - " + requestBody.length() + " bytes]");
            } else {
                attachByType("Request body", TEXT_JSON, requestBody);
            }
        }

        // --- ВЫПОЛНЯЕМ ЗАПРОС ---
        Response response = filterContext.next(requestSpec, responseSpec);

        // --- ЛОГИРУЕМ ОТВЕТ (если не отключено) ---
        if (!withoutResponse) {
            String responseName = "Response data: " + response.getStatusLine();
            HttpResponseAttachment responseAttachment = HttpResponseAttachment.Builder
                    .create(responseName)
                    .setResponseCode(response.getStatusCode())
                    .setHeaders(headersToMap(response.getHeaders()))
                    .build();
            new DefaultAttachmentProcessor().addAttachment(responseAttachment, new FreemarkerAttachmentRenderer(RESPONSE_TEMPLATE_PATH));

            // ПОЛУЧАЕМ ТЕЛО ОТВЕТА — БЕЗ ПРЕТТИФИКАЦИИ ПО УМОЛЧАНИЮ
            String responseBody = response.getBody().asString();

            if (isNotBlank(responseBody)) {
                if (responseBody.length() > MAX_BODY_SIZE) {
                    // ⚠️ СЛИШКОМ БОЛЬШОЙ ОТВЕТ — НЕ ПРЕТТИФИЦИРУЕМ!
                    attachByType("Response body", TEXT_JSON,
                            "[RESPONSE BODY TOO LARGE - " + responseBody.length() + " bytes - TOO BIG TO PRETTIFY]");
                } else {
                    try {
                        // Только если маленький — пытаемся преттифицировать
                        String prettified = prettifier.getPrettifiedBodyIfPossible(response, response.getBody());
                        attachByType("Response body", TEXT_JSON, prettified);
                    } catch (Exception e) {
                        // Если не получилось — логируем обрезанное тело
                        String truncated = responseBody.length() > 500 ?
                                responseBody.substring(0, 500) + "..." :
                                responseBody;
                        attachByType("Response body", TEXT_JSON,
                                "Failed to prettify: " + e.getMessage() + "\nRaw (truncated): " + truncated);
                    }
                }
            }
        }

        return response;
    }

    private static boolean isNotBlank(String text) {
        return text != null && !text.trim().isEmpty();
    }

    private static Map<String, String> headersToMap(Headers headers) {
        Map<String, String> map = new HashMap<>();
        for (Header header : headers) {
            map.put(header.getName(), header.getValue());
        }
        return map;
    }

    private static String buildFullUrl(String baseUrl, Map<String, ?> queryParams) {
        if (queryParams == null || queryParams.isEmpty()) {
            return baseUrl;
        }
        String endpoint = baseUrl.contains("?") ? baseUrl.substring(0, baseUrl.indexOf('?')) : baseUrl;
        List<String> queryPairs = new ArrayList<>();
        queryParams.forEach((key, value) -> {
            if (value instanceof List<?>) {
                for (Object item : (List<?>) value) {
                    queryPairs.add(format("%s=%s", key, String.valueOf(item)));
                }
            } else {
                queryPairs.add(format("%s=%s", key, String.valueOf(value)));
            }
        });
        return endpoint + "?" + String.join("&", queryPairs);
    }
}
