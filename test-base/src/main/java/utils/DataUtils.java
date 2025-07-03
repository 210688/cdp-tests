package utils;

import com.github.javafaker.Faker;
import lombok.NonNull;

import javax.annotation.Nonnull;
import java.util.Locale;

public class DataUtils {

    private static final Faker faker = new Faker(new Locale("ru"));

    @NonNull
    public static String generateRandomUsername() {
        return faker.name().username();
    }

    @Nonnull
    public static String generateRandomNegativePassword() {
        return faker.bothify("???###");
    }

    @Nonnull
    public static String generateRandomPositivePassword() {
        return faker.bothify("???AAA###");
    }

    @Nonnull
    public static String generateRandomEmailAddress() {
        Faker faker = new Faker(new Locale("en-US"));
        String userName = faker.name().username();
        return userName + "@" + "krlb.ru";
    }

    @Nonnull
    public static String generateRandomPhoneNumber() {
        return faker.phoneNumber().phoneNumber();
    }

    @Nonnull
    public static String generateRandomFullname() {
        return faker.name().fullName();
    }

    public static long generateRandomNumber() {
        return faker.number().randomNumber(10, false);
    }


    public static String generateRandomDictionary() {
        Faker name = new Faker(new Locale("en-US"));
        return name.name().username();
    }

    @Nonnull
    public static String generateRandomProcessCodes() {
        long randomNumber = faker.number().randomNumber(1, false);
        return "!autotest_" + randomNumber;
    }
    @Nonnull
    public static String generateRandomProcessCode() {
        long randomNumber = faker.number().randomNumber(2, false);
        return "autotest_" + randomNumber + "_test_system!";
    }

}





