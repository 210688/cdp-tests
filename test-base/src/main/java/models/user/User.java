package models.user;

import config.UserConfig;
import org.aeonbits.owner.ConfigFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;
import java.util.Properties;

import static java.util.Optional.empty;

public record User(String login, String password) {

    private static final Logger logger = LoggerFactory.getLogger(User.class);

    public static Optional<User> loadUser(int userNumber) {
        try {
            String userNumberString = Integer.toString(userNumber);
            Properties properties = new Properties();
            properties.setProperty("user.number", userNumberString);
            UserConfig userConfig = ConfigFactory.newInstance().create(UserConfig.class, properties);
            System.out.println("*******************");
            System.out.println(userConfig.login());
            System.out.println(userConfig.password());
            return Optional.of(User.of(userConfig.login(), userConfig.password()));
        } catch (Exception e) {
            logger.error("Ошибка загрузки профиля пользователя", e);
            return empty();
        }
    }
    public static User of(String login, String password) {
        return new User(login, password);
    }
}


