package utils;

import java.util.Random;

public class RandomSnils {

    private static final Random RANDOM = new Random();
    private static final int SNILS_LENGTH = 9;

    public static String generateRandomSnils() {
        String baseString = getRandomNumber();
        return generateSnils(baseString);
    }

    private static String getRandomNumber() {
        StringBuilder sb = new StringBuilder(SNILS_LENGTH);
        for (int i = 0; i < SNILS_LENGTH; i++) {
            sb.append(RANDOM.nextInt(10)); // Генерация случайной цифры от 0 до 9
        }
        return sb.toString();
    }

    private static String generateSnils(String baseString) {
        int sum = 0;
        for (int i = 0; i < baseString.length(); i++) {
            sum += Character.getNumericValue(baseString.charAt(i)) * (9 - i);
        }

        int check = sum % 101;
        String checkDigit;
        if (check == 100) {
            checkDigit = "00";
        } else {
            checkDigit = String.format("%02d", check);
        }

        return baseString + checkDigit;
    }
}

