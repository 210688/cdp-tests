package utils;

public class TextUtils {


    public static String normalize(String text) {
        return text
                .replace("\u00A0", " ")
                .replace("\n", " ")
                .replace("\t", " ")
                .replaceAll("\\s+", " ")
                .trim();
    }
}
