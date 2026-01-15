package models.user;

import config.UserConfigCdpV2;
import models.user.cdp_2.LoadTestUser;
import org.aeonbits.owner.ConfigFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;
import java.util.Properties;

public record LoadTestUserFromCdpV2(String login, String password) {

    private static final Logger logger = LoggerFactory.getLogger(LoadTestUserFromCdpV2.class);

    public static Optional<LoadTestUser> loadUserCdpV2(int userNumber) {
        try {
            String userNumberString = Integer.toString(userNumber);
            Properties properties = new Properties();
            properties.setProperty("user.number", userNumberString);

            UserConfigCdpV2 userConfigCdpV2 = ConfigFactory.newInstance().create(UserConfigCdpV2.class, properties);
            return Optional.of(new LoadTestUser(userConfigCdpV2.login(), userConfigCdpV2.password()));
        } catch (Exception e) {
            logger.error("Ошибка загрузки профиля пользователя №{}", userNumber, e);
            return Optional.empty();
        }
    }
}

