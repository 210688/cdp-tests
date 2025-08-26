package utils.vault;

import com.bettercloud.vault.Vault;
import com.bettercloud.vault.VaultConfig;
import com.bettercloud.vault.VaultException;
import com.bettercloud.vault.response.AuthResponse;
import com.bettercloud.vault.response.LogicalResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;

public class VaultAppRoleClient {

    private static final Logger log = LoggerFactory.getLogger(VaultAppRoleClient.class);

    private final Vault vaultWithToken;
    private final String vaultSecretPath;


    public VaultAppRoleClient() throws VaultException {
        // Получаем окружение
        String env = System.getProperty("environment", "stage");

        // Базовый путь из конфигов
        String basePath = VaultConfigLoader.getSecretPath();

        this.vaultSecretPath = basePath + "-" + env;
        log.info("Используем путь к секрету: {}", vaultSecretPath);

        // Конфиг для Vault
        String vaultAddress = VaultConfigLoader.getAddress();
        String roleId = VaultConfigLoader.getRoleId();
        String secretId = VaultConfigLoader.getSecretId();
        log.info("Подключаемся к Vault по адресу {}", vaultAddress);

        Vault vault = new Vault(new VaultConfig()
                .address(vaultAddress)
                .build()
        );

        // Аутентификация через AppRole
        AuthResponse authResponse = vault.auth().loginByAppRole(roleId, secretId);
        String clientToken = authResponse.getAuthClientToken();
        log.info("Токен, полученный через AppRole: {}", clientToken);

        // Создание Vault с токеном
        this.vaultWithToken = new Vault(new VaultConfig()
                .address(vaultAddress)
                .token(clientToken)
                .build());
    }

    /**
     * Читаем секрет с Vault и возвращает Map<ключ, значение>
     */
    public Map<String, String> readSecretRaw() throws VaultException {
        log.info("Чтение секрета по пути '{}'", vaultSecretPath);

        LogicalResponse response = vaultWithToken.logical().read(vaultSecretPath);

        String rawJson = new String(response.getRestResponse().getBody());
        log.info("Сырой ответ от Vault:\n{}", rawJson);

        Map<String, String> data = response.getData();
        if (data == null || data.isEmpty()) {
            throw new IllegalStateException(
                    "Секрет пустой или путь неверный: " + vaultSecretPath +
                            "\nОтвет от Vault: " + rawJson
            );
        }

        log.info("Распарсенные данные: {}", data);
        return data;
    }
}

