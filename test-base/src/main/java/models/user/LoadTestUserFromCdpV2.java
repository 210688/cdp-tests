package models.user;

import config.UserConfigCdpV2;
import org.aeonbits.owner.ConfigFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;
import java.util.Properties;

public record LoadTestUserFromCdpV2(String login, String password) {

    private static final Logger logger = LoggerFactory.getLogger(LoadTestUserFromCdpV2.class);

    public static Optional<LoadUserFromCdpV2> loadUserCdpV2(int userNumber) {
        try {
            String userNumberString = Integer.toString(userNumber);
            Properties properties = new Properties();
            properties.setProperty("user.number", userNumberString);

            UserConfigCdpV2 userConfigCdpV2 = ConfigFactory.newInstance().create(UserConfigCdpV2.class, properties);
            return Optional.of(new LoadUserFromCdpV2(userConfigCdpV2.login(), userConfigCdpV2.password()));
        } catch (Exception e) {
            logger.error("Ошибка загрузки профиля пользователя №{}", userNumber, e);
            return Optional.empty();
        }
    }
}

