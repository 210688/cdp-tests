package models.user;

import config.UserConfig;
import lombok.Getter;
import lombok.Setter;
import org.apache.commons.lang3.StringUtils;

import java.util.Objects;
import java.util.Properties;

import static org.aeonbits.owner.ConfigFactory.newInstance;

@Getter
@Setter
public class LoadTestUser {
    private static final int PHONE_LENGTH = 11;

    private String login;
    private String password;
    private String phone;

    public LoadTestUser(int userNumber) {
        generateData(userNumber);
    }

    public void generateData(int userNumber) {
        Properties props = new Properties();
        props.setProperty("user.number", String.valueOf(userNumber));
        UserConfig usersConfig = newInstance().create(UserConfig.class, props);

        this.login = Objects.nonNull(usersConfig.login()) ? usersConfig.login() : "";
        this.password = Objects.nonNull(usersConfig.password()) ? usersConfig.password() : "";
        this.phone = String.valueOf(usersConfig.phone() != null ? usersConfig.phone() : generatePhoneNumber(userNumber));
    }

    private String generatePhoneNumber(int userNumber) {
        String phonePrefixWithZeros = StringUtils.rightPad("7944944", PHONE_LENGTH - String.valueOf(userNumber).length(), "0");
        return phonePrefixWithZeros + userNumber;
    }
}

