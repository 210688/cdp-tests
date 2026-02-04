package utils;

import java.security.SecureRandom;

public final class PasswordUtils {
    private PasswordUtils() {}

    private static final SecureRandom RND = new SecureRandom();

    private static final int MIN_LEN = 9;
    private static final int MAX_LEN = 12;
    private static final String LOWER = "abcdefghijklmnopqrstuvwxyz";
    private static final String UPPER = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String DIGIT = "0123456789";
    private static final String SPECIAL = "!@#$%^&*()_+-=[]{},.?:";

    // Для негативных паролей (укороченные наборы)
    private static final String SIMPLE_LETTERS = "abcdefghijklmnopqrstuvwxyz";
    private static final String SIMPLE_DIGITS = "0123456789";

    public static String generateValidPassword() {
        int length = randomBetween();

        StringBuilder sb = new StringBuilder(length);
        sb.append(pick(LOWER));
        sb.append(pick(UPPER));
        sb.append(pick(DIGIT));
        sb.append(pick(SPECIAL));

        String all = LOWER + UPPER + DIGIT + SPECIAL;
        while (sb.length() < length) {
            sb.append(pick(all));
        }

        return shuffle(sb.toString());
    }

    private static int randomBetween() {
        return PasswordUtils.MIN_LEN + RND.nextInt(PasswordUtils.MAX_LEN - PasswordUtils.MIN_LEN + 1);
    }

    private static char pick(String chars) {
        return chars.charAt(RND.nextInt(chars.length()));
    }

    private static String shuffle(String s) {
        char[] a = s.toCharArray();
        for (int i = a.length - 1; i > 0; i--) {
            int j = RND.nextInt(i + 1);
            char tmp = a[i];
            a[i] = a[j];
            a[j] = tmp;
        }
        return new String(a);
    }
}
