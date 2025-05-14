package helpers.filter;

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
import io.qameta.allure.attachment.DefaultAttachmentProcessor;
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

    private final boolean withoutResponse;

    public AllureRequestResponseFilter() {
        this(false);
    }

    public AllureRequestResponseFilter(boolean withoutResponse) {
        this.withoutResponse = withoutResponse;
    }

    @Override
    public Response filter(FilterableRequestSpecification requestSpec,
                           FilterableResponseSpecification responseSpec,
                           FilterContext filterContext) {

        Prettifier prettifier = new Prettifier();
        Map<String, String> headers = headersToMap(requestSpec.getHeaders());

        String fullUrl = buildFullUrl(requestSpec.getURI(), requestSpec.getQueryParams());

        HttpRequestAttachment requestAttachment = HttpRequestAttachment.Builder
                .create(REQUEST_ATTACHMENT_NAME, fullUrl)
                .setMethod(requestSpec.getMethod())
                .setHeaders(headers)
                .build();

        new DefaultAttachmentProcessor().addAttachment(requestAttachment, new FreemarkerAttachmentRenderer(REQUEST_TEMPLATE_PATH));

        String requestBody = prettifier.getPrettifiedBodyIfPossible(requestSpec);
        if (isNotBlank(requestBody)) {
            attachByType("Request body", TEXT_JSON, requestBody);
        }

        Response response = filterContext.next(requestSpec, responseSpec);

        if (!withoutResponse) {
            String responseName = "Response data: " + response.getStatusLine();

            HttpResponseAttachment responseAttachment = HttpResponseAttachment.Builder
                    .create(responseName)
                    .setResponseCode(response.getStatusCode())
                    .setHeaders(headersToMap(response.getHeaders()))
                    .build();

            new DefaultAttachmentProcessor().addAttachment(responseAttachment, new FreemarkerAttachmentRenderer(RESPONSE_TEMPLATE_PATH));

            String responseBody = prettifier.getPrettifiedBodyIfPossible(response, response.getBody());
            if (isNotBlank(responseBody)) {
                attachByType("Response body", TEXT_JSON, responseBody);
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

    private static Map<String, String> copyMap(Map<String, String> original) {
        return new HashMap<>(original);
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
