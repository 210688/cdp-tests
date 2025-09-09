package models.user;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import utils.vault.VaultAppRoleClient;

import java.util.Map;
import java.util.Optional;

public record LoadUserFromVault(String login, String password) {

    private static final Logger logger = LoggerFactory.getLogger(LoadUserFromVault.class);

    /**
     * Загружаем пользователя по номеру из Vault
     */
    public static Optional<LoadUserFromVault> loadUser(int userNumber) {
        try {
            VaultAppRoleClient vaultClient = new VaultAppRoleClient();

            Map<String, String> secret = vaultClient.readSecretRaw();

            String loginKey = "user" + userNumber + ".login";
            String passwordKey = "user" + userNumber + ".password";

            if (!secret.containsKey(loginKey) || !secret.containsKey(passwordKey)) {
                logger.error("В секрете нет данных для пользователя №{}", userNumber);
                return Optional.empty();
            }

            String login = String.valueOf(secret.get(loginKey));
            String password = String.valueOf(secret.get(passwordKey));

            return Optional.of(new LoadUserFromVault(login, password));
        } catch (Exception e) {
            logger.error("Ошибка загрузки профиля пользователя №{}", userNumber, e);
            return Optional.empty();
        }
    }

    public static User of(String login, String password) {
        return new User(login, password);
    }
}



