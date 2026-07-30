package utils;

import org.assertj.core.api.SoftAssertions;

public class SoftAssertUtils {
    private static final ThreadLocal<SoftAssertions> softAssertions = ThreadLocal.withInitial(SoftAssertions::new);

    /**
     * Возвращает экземпляр SoftAssertions, привязанный к текущему потоку.
     *
     * <p>Все проверки, выполняемые через этот метод, необходимо завершать
     * вызовом assertAll(), который проверяет накопленные ошибки
     * и очищает ThreadLocal.</p>
     */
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