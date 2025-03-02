package models;

import lombok.Getter;
import lombok.Setter;
import ru.mos.smart.lcs.config.UserConfig;

import java.util.Objects;
import java.util.Properties;

import static org.aeonbits.owner.ConfigFactory.newInstance;

@Getter
@Setter
public class User {
    private static final int PHONE_LENGTH = 11;

    private String login;
    private String password;
    private String phone;

    public User(int userNumber) {
        generateData(userNumber);
    }

    public void generateData(int userNumber) {
        Properties props = new Properties();
        props.setProperty("user.number", String.valueOf(userNumber));
        UserConfig usersConfig = newInstance().create(UserConfig.class, props);

        this.login = Objects.nonNull(usersConfig.login()) ? usersConfig.login() : "login";
        this.password = Objects.nonNull(usersConfig.password()) ? usersConfig.password() : "password";
    }
}

