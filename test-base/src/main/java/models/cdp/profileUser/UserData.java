package models.cdp.profileUser;

import lombok.Getter;

import static ru.mos.smart.utils.DataUtils.*;
import static ru.mos.smart.utils.RandomSnils.generateRandomSnils;
import static ru.mos.smart.utils.RandomUtils.getRandomStringText;
import static ru.mos.smart.utils.RandomUtils.getRandomStringTextUi;

@Getter
public class UserData {

    private final String login;
    private final String loginUi;
    private final String displayName;
    private final String job;
    private final String organization;
    private final String snils;
    private final String mail;
    private final String telephone;
    private final String dn;
    private final String mail$;


    public UserData() {
        this.login = getRandomStringText(5);
        this.loginUi = getRandomStringTextUi(5);
        this.displayName = generateRandomFullname();
        this.job = "Тестовый пользователь для проверки регистрации";
        this.organization = "ou=Кронверк Лаб,ou=Подрядные организации,ou=Пользователи";
        this.snils = generateRandomSnils();
        this.mail = generateRandomEmailAddress();
        this.mail$ = "#$$##";
        this.telephone = generateRandomPhoneNumber();
        this.dn = "uid=test_register_user,ou=Кронверк Лаб,ou=Подрядные организации,ou=Пользователи";
    }
}
