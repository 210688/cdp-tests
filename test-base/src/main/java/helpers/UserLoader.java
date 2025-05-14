package helpers;

import models.user.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;


public class UserLoader {

    private static final Logger logger = LoggerFactory.getLogger(UserLoader.class);

    public static String getUserLogin(int userNumber) {
        logger.debug("Загрузка логина пользователя с номером {}", userNumber);
        Optional<User> userOptional = User.loadUser(userNumber);
        return userOptional.map(User::login)
                .orElseThrow(() -> {
                    logger.error("Пользователь с номером {} не был найден", userNumber);
                    return new IllegalStateException("Пользователь с номером " + userNumber + " не был найден");
                });
    }
}