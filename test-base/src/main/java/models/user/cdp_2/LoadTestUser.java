package models.user.cdp_2;

import config.UserConfigCdpV2;
import org.aeonbits.owner.ConfigFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;
import java.util.Properties;

import static java.util.Optional.empty;

public record LoadTestUser(String login, String password) {

    private static final Logger logger = LoggerFactory.getLogger(LoadTestUser.class);

    public static Optional<LoadTestUser> loadTestUser(int userNumber) {
        try {
            String userNumberString = Integer.toString(userNumber);
            Properties properties = new Properties();
            properties.setProperty("user.number", userNumberString);
            UserConfigCdpV2 userConfigCdpV2 = ConfigFactory.newInstance().create(UserConfigCdpV2.class, properties);
            return Optional.of(LoadTestUser.of(userConfigCdpV2.login(), userConfigCdpV2.password()));
        } catch (Exception e) {
            logger.error("Ошибка загрузки профиля пользователя", e);
            return empty();
        }
    }

    public static LoadTestUser of(String login, String password) {
        return new LoadTestUser(login, password);
    }
}

//TODO переименовать конфиг папку на сервере
