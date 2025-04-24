package utils;

import org.assertj.core.api.SoftAssertions;

public class SoftAssertUtils {
    private static final ThreadLocal<SoftAssertions> softAssertions = ThreadLocal.withInitial(SoftAssertions::new);

    public static SoftAssertions softAssertions() {
        return softAssertions.get();
    }

    public static void assertAll() {
        try {
            softAssertions.get().assertAll();
        } finally {
            softAssertions.remove();
        }
    }
}