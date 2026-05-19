package models.cdp.profileUser;

import lombok.Getter;

import static utils.DataUtils.*;
import static utils.RandomSnils.generateRandomSnils;
import static utils.RandomUtils.generateRandomLogin;

@Getter
public class UserData {

    private final String login;
    private final String displayName;
    private final String job;
    private final String organization;
    private final String snils;
    private final String email;
    private final String telephone;
    //private final String dn;
    private final String mailMask;


    public UserData() {
        this.login = generateRandomLogin(5);

        this.displayName = generateRandomFullName(LOCALE_RU);

        this.job = "Тестовый пользователь, созданный в рамках автотестов для проверки регистрации";

        this.organization = "ou=Автотесты (AUTOTEST_REG),ou=Подрядные организации,ou=Пользователи";

        this.snils = generateRandomSnils();

        this.email = generateRandomEmailAddressEn();

        this.mailMask = "#$$##";

        this.telephone = generateRuPhoneNumber();

        //this.dn = "uid=test_register_user,ou=Кронверк Лаб,ou=Подрядные организации,ou=Пользователи";
    }
}
