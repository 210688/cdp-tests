package utils.constructorFormUtils;

public class UrlUtils {

    private UrlUtils() {}

    public static String joinUrl(String base, String segment) {
        if (base == null) base = "";
        if (segment == null) segment = "";

        boolean baseEnds = base.endsWith("/");
        boolean segStarts = segment.startsWith("/");

        if (baseEnds && segStarts) return base + segment.substring(1);
        if (!baseEnds && !segStarts) return base + "/" + segment;
        return base + segment;
    }
}