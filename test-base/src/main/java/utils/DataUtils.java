package utils;

import com.github.javafaker.Faker;

import javax.annotation.Nonnull;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Random;

public class DataUtils {

    private DataUtils() {}

    public static final Locale LOCALE_EN = Locale.forLanguageTag("en-US");
    public static final Locale LOCALE_RU = Locale.forLanguageTag("ru-RU");

    private static final Map<Locale, Faker> FAKER_CACHE = new HashMap<>();

    private static Faker faker(Locale locale) {
        Locale safeLocale = (locale == null) ? LOCALE_EN : locale;
        return FAKER_CACHE.computeIfAbsent(safeLocale, Faker::new);
    }

    // ---------- Username ----------
    @Nonnull
    public static String generateRandomUsername(Locale locale) {
        return faker(locale).name().username();
    }

    @Nonnull
    public static String generateRandomUsernameEn() {
        String randomWord = faker(LOCALE_EN)
                .lorem()
                .word()
                .toLowerCase()
                .replaceAll("[^a-z]", "");

        int suffix = new Random().nextInt(9000) + 1000;

        return randomWord + "_autotestuser_" + suffix;
    }

    @Nonnull
    public static String generateRandomUsernameRu() {
        return generateRandomUsername(LOCALE_RU);
    }

    // ---------- Password ----------
    public static String generateRandomNegativePassword(Locale locale) {
        // пример: abc123
        return faker(locale).bothify("???###");
    }

    @Nonnull
    public static String generateRandomPositivePassword(Locale locale) {
        // пример: AbcAAA123
        return faker(locale).bothify("???AAA###");
    }

    // ---------- Email ----------
    @Nonnull
    public static String generateRandomEmailAddress(Locale locale, String domain) {
        String safeDomain = (domain == null || domain.isBlank()) ? "krlb.ru" : domain.trim();
        String userName = faker(locale).name().username().replaceAll("\\W+", "");
        return userName + "@" + safeDomain;
    }

    @Nonnull
    public static String generateRandomEmailAddressEn() {
        return generateRandomEmailAddress(LOCALE_EN, "krlb.ru");
    }

    // ---------- Phone / Name ----------
    @Nonnull
    public static String generateRuPhoneNumber() {
        return "+7" + faker(LOCALE_RU).number().digits(10);
    }

    @Nonnull
    public static String generateRandomFullName(Locale locale) {
        return faker(locale).name().fullName();
    }

    @Nonnull
    public static String generateRandomFirstName(Locale locale) {
        return faker(locale).name().firstName();
    }

    @Nonnull
    public static String generateRandomLastName(Locale locale) {
        return faker(locale).name().lastName();
    }

    // ---------- Numbers / Codes ----------
    public static long generateRandomNumber(Locale locale, int digits) {
        int safeDigits = Math.max(1, digits);
        return faker(locale).number().randomNumber(safeDigits, false);
    }

    @Nonnull
    public static String generateRandomProcessCodes(Locale locale) {
        long n = faker(locale).number().randomNumber(1, false);
        return "!autotest_" + n;
    }

    @Nonnull
    public static String generateRandomProcessCode(Locale locale) {
        long n = faker(locale).number().randomNumber(3, false);
        return "autotest_" + n + "_test_system!";
    }

    @Nonnull
    public static String generateRandomDictionaryWord(Locale locale) {
        return faker(locale).lorem().word();
    }
}





