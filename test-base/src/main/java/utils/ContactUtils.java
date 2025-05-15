package utils;

public class ContactUtils {

    public static String getMaskedPhoneNumber(String phoneNumber) {
        String replacementPart = phoneNumber.substring(4, 9);
        return phoneNumber.replace(replacementPart, "*****");
    }
}
