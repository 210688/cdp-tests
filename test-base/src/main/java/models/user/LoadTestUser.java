package models.user;

import config.UserConfig;
import config.UserConfigCdpV2;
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

    @Getter
    @Setter
    public static class LoadTestUserCdpV2 {
        private String login;
        private String password;

        public LoadTestUserCdpV2(int userNumber) {
            generateDataCdpV2(userNumber);
        }

        public void generateDataCdpV2(int userNumber) {
            Properties props = new Properties();
            props.setProperty("user.number", String.valueOf(userNumber));
            UserConfigCdpV2 userConfigCdpV2 = newInstance().create(UserConfigCdpV2.class, props);

            this.login = Objects.nonNull(userConfigCdpV2.login()) ? userConfigCdpV2.login() : "";
            this.password = Objects.nonNull(userConfigCdpV2.password()) ? userConfigCdpV2.password() : "";
        }
    }
}

