/*
package utils.vault;

import com.bettercloud.vault.SslConfig;
import com.bettercloud.vault.Vault;
import com.bettercloud.vault.VaultConfig;
import com.bettercloud.vault.VaultException;
import com.bettercloud.vault.response.AuthResponse;
import com.bettercloud.vault.response.LogicalResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.util.Map;

public class VaultAppRoleClientImportCert {

    private static final Logger log = LoggerFactory.getLogger(VaultAppRoleClientImportCert.class);

    private final Vault vaultWithToken;
    private final String vaultSecretPath;

    public VaultAppRoleClientImportCert() throws VaultException {
        // Получаем окружение
        String env = System.getProperty("environment", "stage");

        // Базовый путь из конфигов
        String basePath = VaultConfigLoader.getSecretPath();
        //this.vaultSecretPath = basePath + "-" + env;
        this.vaultSecretPath = basePath;
        log.info("Используем путь к секрету: {}", vaultSecretPath);

        // Конфиг для Vault
        String vaultAddress = VaultConfigLoader.getAddress();
        String roleId = VaultConfigLoader.getRoleId();
        String secretId = VaultConfigLoader.getSecretId();
        String caCertPath = VaultConfigLoader.getCaCertPath();
        log.info("Подключаемся к Vault по адресу {}", vaultAddress);
        log.info("Используем сертификат: {}", caCertPath);

        try {
            VaultConfig vaultConfig = new VaultConfig()
                    .address(vaultAddress);

            //если указан путь к сертификату настраиваем SSL
            if (caCertPath != null && !caCertPath.isEmpty()) {
                vaultConfig = vaultConfig
                        .sslConfig(new SslConfig()
                                .pemFile(new File(caCertPath))
                                .verify(true) // Включение проверки с нашим сертификатом
                                .build());
                log.info("Используем кастомный CA-сертификат: {}", caCertPath);
            } else {
                log.warn("CA-сертификат не указан. Используется стандартный SSL контекст (JVM trust store)");
            }

            Vault vault = new Vault(vaultConfig.build());

            // Аутентификация через AppRole
            AuthResponse authResponse = vault.auth().loginByAppRole(roleId, secretId);
            String clientToken = authResponse.getAuthClientToken();
            log.info("Токен, полученный через AppRole: {}", clientToken);

            // Создание Vault с токеном и SSL настройками)
            VaultConfig tokenVaultConfig = new VaultConfig()
                    .address(vaultAddress)
                    .token(clientToken);

            // SSL настройка для клиента с токеном
            if (caCertPath != null && !caCertPath.isEmpty()) {
                tokenVaultConfig = tokenVaultConfig
                        .sslConfig(new SslConfig()
                                .pemFile(new File(caCertPath))
                                .verify(true)
                                .build());
            }
            this.vaultWithToken = new Vault(tokenVaultConfig.build());
        } catch (Exception e) {
            throw new VaultException("Ошибка при инициализации Vault клиента: " + e.getMessage());
        }
    }

    */
/**
     * Читаем секрет с Vault и возвращает Map<ключ, значение>
 *//*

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

*/
