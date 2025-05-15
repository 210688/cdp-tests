package utils;

import java.util.HashMap;
import java.util.Map;

public class MorpherDataUtils {

    public static Map<String, Object> createSpellNumberData(int number, String toCase) {
        Map<String, Object> data = new HashMap<>();
        data.put("number", number);
        data.put("toCase", toCase);
        return data;
    }

    public static Map<String, Object> createFioFromIofData(String phrase) {
        Map<String, Object> data = new HashMap<>();
        data.put("phrase", phrase);
        return data;
    }
}
