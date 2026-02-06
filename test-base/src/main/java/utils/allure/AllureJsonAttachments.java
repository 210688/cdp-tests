package utils.allure;

import com.fasterxml.jackson.databind.JsonNode;
import io.qameta.allure.Allure;
import utils.JsonDiffUtil;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

public final class AllureJsonAttachments {

    private AllureJsonAttachments() {
    }

    /**
     * При несовпадении JSON прикладывает:
     * - context.txt (краткий контекст + причина)
     * - expected.json
     * - found.json (если он нашелся)
     * - diff.txt (smart diff, если found != null)
     * actual.json прикладываем только если объект НЕ нашли (found == null),
     * не засоряем отчёт большим payload.
     */
    public static void attachOnMismatch(
            String filterKey,
            String filterValue,
            JsonNode expected,
            JsonNode actual,
            JsonNode found
    ) {
        String catalogEntryId = expected != null && expected.hasNonNull("catalogEntryId")
                ? expected.path("catalogEntryId").asText()
                : null;

        String expectedId = expected != null && expected.hasNonNull("id")
                ? expected.path("id").asText()
                : null;

        String reason = buildReason(found);

        List<String> topLevelIds = collectFieldValues(actual, "id");
        List<String> allAttributeIds = collectAllAttributeFieldValues(actual, "id");

        boolean filterIsId = "id".equals(filterKey);
        List<String> topLevelFilterValues = filterIsId ? null : collectFieldValues(actual, filterKey);
        List<String> attributeFilterValues = filterIsId ? null : collectAllAttributeFieldValues(actual, filterKey);

        StringBuilder context = new StringBuilder();
        context.append("reason: ").append(reason).append('\n')
                .append("filterKey: ").append(filterKey).append('\n')
                .append("filterValue: ").append(filterValue).append('\n');

        if (catalogEntryId != null) {
            context.append("expected.catalogEntryId: ").append(catalogEntryId).append('\n');
        }
        if (expectedId != null) {
            context.append("expected.id: ").append(expectedId).append('\n');
        }

        context.append('\n')
                .append("topLevel.ids: ").append(topLevelIds).append('\n')
                .append("attributes.ids: ").append(allAttributeIds).append('\n');

        if (!filterIsId) {
            context.append('\n')
                    .append("topLevel.").append(filterKey).append(": ").append(topLevelFilterValues).append('\n')
                    .append("attributes.").append(filterKey).append(": ").append(attributeFilterValues).append('\n');
        }

        Allure.addAttachment("context.txt", "text/plain", context.toString());

        attachJson("expected.json", expected);

        if (found != null) {
            attachJson("found.json", found);

            String diff;
            if (expected != null) {
                diff = JsonDiffUtil.diffSmart(expected, found)
                        + "\n\nПодробности смотрим в expected.json / found.json";
            } else {
                diff = "Ожидаемый JSON отсутствует (expected == null).\n" +
                        "Подробности смотрим в found.json";
            }
                Allure.addAttachment("diff.txt", "text/plain", diff);

        } else {
            attachJson("actual.json", actual);

            String hint =
                    "Объект по фильтру не найден.\n" +
                    "Подробности смотрим в actual.json";

            Allure.addAttachment("diff.txt", "text/plain", hint);

        }
    }

    private static String buildReason(JsonNode found) {
        return found == null
                ? "Объект по фильтру не найден"
                : "Найденный объект не совпадает с ожидаемым";
    }

    public static void attachJson(String name, JsonNode node) {
        String body = node == null ? "null" : node.toPrettyString();
        Allure.addAttachment(name, "application/json", body);
    }

    private static List<String> collectFieldValues(JsonNode topArray, String field) {
        List<String> res = new ArrayList<>();
        if (topArray == null || !topArray.isArray()) return res;

        for (JsonNode obj : topArray) {
            if (obj == null || !obj.isObject()) continue;
            JsonNode v = obj.get(field);
            if (v != null && !v.isNull()) res.add(v.asText());
        }
        return res;
    }

    private static List<String> collectAllAttributeFieldValues(JsonNode topArray, String field) {
        List<String> res = new ArrayList<>();
        if (topArray == null || !topArray.isArray()) return res;

        for (JsonNode entry : topArray) {
            if (entry == null || !entry.isObject()) continue;

            JsonNode attrs = entry.get("attributes");
            if (attrs == null || !attrs.isArray()) continue;

            for (JsonNode attr : attrs) {
                if (attr == null || !attr.isObject()) continue;

                JsonNode v = attr.get(field);
                if (v != null && !v.isNull()) res.add(v.asText());
            }
        }
        return res;
    }
}
