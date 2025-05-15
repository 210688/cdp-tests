package utils;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public class RandomUtils {

    public static final Logger logger = LoggerFactory.getLogger(RandomUtils.class);

    public static String getRandomString(int length) {
        String SALTCHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ1234567890";
        StringBuilder result = new StringBuilder();
        Random rnd = new Random();
        while (result.length() < length) {
            int index = (int) (rnd.nextFloat() * SALTCHARS.length());
            result.append(SALTCHARS.charAt(index));
        }

        return result.toString();
    }

    public static String getRandomInt(int length) {
        String numbers = "0123456789";
        StringBuilder result = new StringBuilder();
        Random rnd = new Random();

        while (result.length() < length) {
            int index = rnd.nextInt(numbers.length());
            result.append(numbers.charAt(index));
        }
        return result.toString();
    }


    public static String getRandomMessage(int min, int max) {
        String[] words = {"and", "or", "but", "because",
                "red", "white", "Jane", "John", "Bobby",
                "man", "woman", "fish", "elephant", "unicorn",
                "a", "the", "every", "some", "any", "all",
                "big", "tiny", "pretty", "bald", "small",
                "runs", "jumps", "talks", "sleeps", "walks",
                "loves", "hates", "sees", "knows", "looks for", "finds",
                ", ", ", ", ", ", ". ", ". "};

        StringBuilder message = new StringBuilder();
        int messageLength = getRandomInt(min, max);
        while (message.length() < messageLength) {
            int wordIndex = getRandomInt(0, words.length - 1);
            message.append(words[wordIndex]).append(" ");
        }

        String readyMessage = StringUtils.capitalize(message.toString())
                .replace("  ", " ")
                .replace(" ,", ",")
                .replace(" .", ".").trim();

        logger.info("Generated message: " + readyMessage);

        return readyMessage;
    }

    public static int getRandomInt(int min, int max) {
        Random r = new Random();

        return r.nextInt((max - min) + 1) + min;
    }


    public static String randomUUIDGenerator() {
        UUID randomUUID = UUID.randomUUID();
        return randomUUID.toString();
    }

    public static String getRandomStringText(int length) {
        String DEFAULT_CHARSET = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";
        StringBuilder result = new StringBuilder(length);
        int saltCharsLength = DEFAULT_CHARSET.length();

        for (int i = 0; i < length; i++) {
            int index = ThreadLocalRandom.current().nextInt(saltCharsLength);
            result.append(DEFAULT_CHARSET.charAt(index));
        }
        return result.append("_FromAutotest").toString();
    }

    public static String getRandomStringTextUi(int length) {
        String DEFAULT_CHARSET = "abcdefghijklmnopqrstuvwxyz";
        StringBuilder result = new StringBuilder(length);
        int saltCharsLength = DEFAULT_CHARSET.length();

        for (int i = 0; i < length; i++) {
            int index = ThreadLocalRandom.current().nextInt(saltCharsLength);
            result.append(DEFAULT_CHARSET.charAt(index));
        }
        return result.append("_autotest").toString();
    }
}
