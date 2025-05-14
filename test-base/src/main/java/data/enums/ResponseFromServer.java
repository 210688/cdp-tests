package data.enums;

public enum ResponseFromServer {

    CDP_BUS_REST_MODEL_NOTIFICATION("src/test/resources/files_for_tests/bus"),

    DOCUMENT_INFO("\"id\": 1,\n" +
            "    \"status\": \"CONFIRMED\",\n" +
            "    \"username\": \"gryzunov_vb\",\n" +
            "    \"requestType\": \"DOCUMENT\",\n" +
            "    \"signType\": \"CMS\",\n" +
            "    \"contentType\": \"DOCUMENT\",\n" +
            "    \"attachmentType\": \"DETACHED\",\n" +
            "    \"documentInfo\": \"Имя файла: sign-it.txt\",\n" +
            "    \"documentContentBase64\": \"data:text/plain;base64,Y29udGVudHMgdG8gc2lnbg0K\",\n" +
            "    \"signatureBase64\": \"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\",\n" +
            "    \"transactionTokenId\": \"9b81ca23-ddc6-4d23-ab24-36f73661a27f\",\n" +
            "    \"refId\": \"9b81ca23-ddc6-4d23-ab24-36f73661a27f\",\n" +
            "    \"error\": {},\n" +
            "    \"createdAt\": \"2020-10-08T12:09:35.047+00:00\",\n" +
            "    \"updatedAt\": \"2020-10-08T12:09:50.832+00:00\""),

    OPERATION_NOT_FOUND("{\n" +
            "    \"exception\": \"ru.reinform.cdp.exception.RINotFoundException\",\n" +
            "    \"message\": \"operation not found: id=0\",\n" +
            "    \"stackTrace\": [\n" +
            "        \"Exception ru.reinform.cdp.exception.RINotFoundException: operation not found: id=0\",\n" +
            "        \"++  at ru.reinform.dss.modules.admin.operation.OperationService.lambda$findById$1(OperationService.java:46)\",\n" +
            "        \"--  at java.util.Optional.orElseThrow(Optional.java:290)\",\n" +
            "        \"++  at ru.reinform.dss.modules.admin.operation.OperationService.findById(OperationService.java:46)\",\n" +
            "        \"++  at ru.reinform.dss.modules.admin.operation.OperationController.findById(OperationController.java:49)\",\n" +
            "        \"...\",\n" +
            "        \"--  at org.apache.catalina.core.ApplicationFilterChain.doFilter(ApplicationFilterChain.java:162)\",\n" +
            "        \"++  at ru.reinform.cdp.utils.rest.filter.ThreadLocalContextFilter.doFilterInternal(ThreadLocalContextFilter.java:70)\",\n" +
            "        \"...\",\n" +
            "        \"--  at org.springframework.security.web.FilterChainProxy$VirtualFilterChain.doFilter(FilterChainProxy.java:334)\",\n" +
            "        \"++  at ru.reinform.cdp.security.security.JwtAuthenticationFilter.successfulAuthentication(JwtAuthenticationFilter.java:75)\",\n" +
            "        \"...\",\n" +
            "        \"--  at java.lang.Thread.run(Thread.java:748)\"\n" +
            "    ],\n" +
            "    \"userMessages\": [\n" +
            "        \"Получить операцию подписания: ресурс не найден\",\n" +
            "        \"Операция не найдена.\"\n" +
            "    ]\n" +
            "}"),

    UNRECOGNIZED_TOKEN("org.springframework.http.converter.HttpMessageNotReadableException: JSON parse error:" +
            " Unrecognized token 'src': was expecting (JSON String, Number, Array, Object or token 'null'," +
            " 'true' or 'false'); nested exception is com.fasterxml.jackson.core.JsonParseException: Unrecognized token" +
            " 'src': was expecting (JSON String, Number, Array, Object or token 'null', 'true' or 'false')\n at " +
            "[Source: (PushbackInputStream); line: 1, column: "),
    JSON_PARSE_ERROR("JSON parse error: Unrecognized token 'src': was expecting (JSON String, Number, Array," +
            " Object or token 'null', 'true' or 'false'); nested exception is com.fasterxml.jackson.core" +
            ".JsonParseException: Unrecognized token 'src': was expecting (JSON String, Number, Array, Object or token" +
            " 'null', 'true' or 'false')\n at [Source: (PushbackInputStream); line: 1, column: 5]"),
    ADDRESSES_RESPONSE_BODY("src/test/resources/files_for_tests/addresses");


    private final String value;

    ResponseFromServer(String value) {
        this.value = value;
    }

    public String value() {
        return value;
    }

    @Override
    public String toString() {
        return value;
    }
}


