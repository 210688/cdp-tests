package utils;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

public final class JsonDiffUtil {

    private JsonDiffUtil() {}

    /** Полный diff */
    public static String diffAsText(JsonNode expected, JsonNode actual) {
        List<String> lines = new ArrayList<>();
        diff("", expected, actual, lines);

        if (lines.isEmpty()) {
            return "Различий нет (ожидания полностью совпадают с ответом)";
        }

        return "Режим diff: Полный\n" +
                "Найдено различий: " + lines.size() + "\n\n" +
                String.join("\n", lines);
    }

    /**
     * Умный diff:
     * - если JSON большой, то выводит отличия только по полям верхнего уровня
     * - иначе делает полный diff
     */
    public static String diffSmart(JsonNode expected, JsonNode actual) {
        return diffSmart(expected, actual, 20_000);
    }

    /**
     * diff с настраиваемым порогом "большого" JSON.
     *
     * @param sizeThreshold порог (в символах), после которого используется diffTopLevelOnly
     */
    public static String diffSmart(JsonNode expected, JsonNode actual, int sizeThreshold) {
        int expectedSize = approxSize(expected);
        int actualSize = approxSize(actual);

        boolean big = expectedSize > sizeThreshold || actualSize > sizeThreshold;

        String body = big
                ? diffTopLevelOnly(expected, actual)
                : diffAsText(expected, actual);

        return body + "\n\n" +
                "Размеры: ожидания=" + expectedSize +
                ", ответ=" + actualSize +
                ", порог=" + sizeThreshold;
    }

    /** Diff только по полям верхнего уровня внутрь вложенных объектов/массивов не ходит */
    public static String diffTopLevelOnly(JsonNode expected, JsonNode actual) {
        if (expected == null && actual == null) {
            return "Различий нет (оба значения отсутствуют)";
        }
        if (expected == null) {
            return "/ — отсутствует в ожиданиях: ожидали=null, пришло=" + shortValue(actual);
        }
        if (actual == null) {
            return "/ — отсутствует в ответе: ожидали=" + shortValue(expected) + ", пришло=null";
        }

        if (!expected.isObject() || !actual.isObject()) {
            return expected.equals(actual)
                    ? "Различий нет (ожидания полностью совпадают с ответом)"
                    : "/ — значение отличается: ожидали=" + shortValue(expected) + ", пришло=" + shortValue(actual);
        }

        ObjectNode expectedObject = (ObjectNode) expected;
        ObjectNode actualObject = (ObjectNode) actual;

        List<String> lines = new ArrayList<>();

        Iterator<Map.Entry<String, JsonNode>> it = expectedObject.fields();
        while (it.hasNext()) {
            Map.Entry<String, JsonNode> e = it.next();
            String key = e.getKey();
            JsonNode expectedValue = e.getValue();
            JsonNode actualValue = actualObject.get(key);

            String p = "/" + key;

            if (actualValue == null) {
                lines.add(p + " — отсутствует в ответе: ожидали=" + shortValue(expectedValue) + ", пришло=null");
            } else if (!expectedValue.equals(actualValue)) {
                if (!expectedValue.getNodeType().equals(actualValue.getNodeType())) {
                    lines.add(p + " — тип отличается: ожидали=" + shortValue(expectedValue) + ", пришло=" + shortValue(actualValue));
                } else {
                    lines.add(p + " — значение отличается: ожидали=" + shortValue(expectedValue) + ", пришло=" + shortValue(actualValue));
                }
            }
        }

        Iterator<String> aFields = actualObject.fieldNames();
        while (aFields.hasNext()) {
            String key = aFields.next();
            if (!expectedObject.has(key)) {
                String p = "/" + key;
                lines.add(p + " — лишнее поле в ответе: ожидали=null, пришло=" + shortValue(actualObject.get(key)));
            }
        }

        if (lines.isEmpty()) {
            return "Различий нет (поля верхнего уровня совпадают)";
        }

        return "Режим diff: Верхний уровень\n" +
                "Найдено различий: " + lines.size() + "\n\n" +
                String.join("\n", lines);
    }

    private static int approxSize(JsonNode node) {
        return node == null ? 0 : node.toString().length();
    }

    private static void diff(String path, JsonNode expected, JsonNode actual, List<String> out) {
        if (expected == null && actual == null) return;

        if (expected == null) {
            out.add(fmt(path, "отсутствует в ожиданиях", null, actual));
            return;
        }
        if (actual == null) {
            out.add(fmt(path, "отсутствует в ответе", expected, null));
            return;
        }

        if (expected.equals(actual)) return;

        if (!expected.getNodeType().equals(actual.getNodeType())) {
            out.add(fmt(path, "тип отличается", expected, actual));
            return;
        }

        if (expected.isObject()) {
            ObjectNode expectedObject = (ObjectNode) expected;
            ObjectNode actualObject = (ObjectNode) actual;

            expectedObject.fields().forEachRemaining(e -> {
                String key = e.getKey();
                String p = path + "/" + key;
                JsonNode actualValue = actualObject.get(key);

                if (actualValue == null) {
                    out.add(fmt(p, "отсутствует в ответе", e.getValue(), null));
                } else {
                    diff(p, e.getValue(), actualValue, out);
                }
            });

            actualObject.fieldNames().forEachRemaining(key -> {
                if (!expectedObject.has(key)) {
                    String p = path + "/" + key;
                    out.add(fmt(p, "лишнее поле в ответе", null, actualObject.get(key)));
                }
            });
            return;
        }

        if (expected.isArray()) {
            int max = Math.max(expected.size(), actual.size());
            for (int i = 0; i < max; i++) {
                String p = path + "/" + i;
                JsonNode expectedObject = i < expected.size() ? expected.get(i) : null;
                JsonNode actualObject = i < actual.size() ? actual.get(i) : null;

                if (expectedObject == null) out.add(fmt(p, "лишний элемент в ответе", null, actualObject));
                else if (actualObject == null) out.add(fmt(p, "отсутствует в ответе", expectedObject, null));
                else diff(p, expectedObject, actualObject, out);
            }
            return;
        }

        out.add(fmt(path, "значение отличается", expected, actual));
    }

    private static String fmt(String path, String kind, JsonNode expected, JsonNode actual) {
        String p = (path == null || path.isEmpty()) ? "/" : path;
        return p + " — " + kind
                + ": ожидали=" + shortValue(expected)
                + ", пришло=" + shortValue(actual);
    }

    private static String shortValue(JsonNode n) {
        if (n == null) return "null";
        String s = n.isTextual() ? "\"" + n.asText() + "\"" : n.toString();
        return s.length() > 300 ? s.substring(0, 300) + "...(обрезано)" : s;
    }
}
