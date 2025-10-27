package utils.constructorFormUtils;

import java.util.Map;

public class TemplateUtils {

    public static String fillTemplate(String template, Map<String, String> replacements) {
        String result = template;
        for (Map.Entry<String, String> entry : replacements.entrySet()) {
            result = result.replace("{{" + entry.getKey() + "}}", entry.getValue());
        }
        return result;
    }
}
