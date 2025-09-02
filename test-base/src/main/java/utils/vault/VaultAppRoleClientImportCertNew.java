package utils.vault;

import com.bettercloud.vault.SslConfig;
import com.bettercloud.vault.Vault;
import com.bettercloud.vault.VaultConfig;
import com.bettercloud.vault.VaultException;
import com.bettercloud.vault.response.AuthResponse;
import com.bettercloud.vault.response.LogicalResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.util.Map;

/**
 * Клиент для подключения к HashiCorp Vault с аутентификацией через AppRole
 * с поддержкой кастомного CA-сертификата.
 */
public class VaultAppRoleClientImportCertNew {

    private static final Logger log = LoggerFactory.getLogger(VaultAppRoleClientImportCertNew.class);

    private final Vault vaultWithToken;
    private final String vaultSecretPath;

    /**
     * Конструктор:
     * 1. Формируем путь к секрету
     * 2. Инициализируем клиент Vault
     */
    public VaultAppRoleClientImportCertNew() throws VaultException {
        try {
            this.vaultSecretPath = initSecretPath();
            this.vaultWithToken = initVaultClient();
        } catch (Exception e) {
            log.error("Ошибка инициализации Vault клиента", e);
            throw new VaultException("Ошибка инициализации Vault клиента: " + e.getMessage());
        }
    }

    /**
     * Формируем пути к секрету на основе окружения и настроек.
     */
    private String initSecretPath() {
        String env = System.getProperty("environment", "stage"); //TODO надо понять куда складывать логины и пароли в какие папки
        String basePath = VaultConfigLoader.getSecretPath();
        String secretPath = basePath; // тут можно менять пусть если нужно различать конфиги по окружениям → basePath + "-" + env

        log.info("Путь до секрета: {}", secretPath);
        return secretPath;
    }

    /**
     * Создаем клиента Vault:
     * 1) Подключаемся к Vault
     * 2) Аутентифицируемся через AppRole
     * 3) Возвращаем Vault-клиент с токеном
     */
    private Vault initVaultClient() throws VaultException {
        try {
            String vaultAddress = VaultConfigLoader.getAddress();
            String roleId = VaultConfigLoader.getRoleId();
            String secretId = VaultConfigLoader.getSecretId();

            log.info("Подключение к Vault: {}", vaultAddress);

            // Клиент для аутентификации (без токена)
            Vault authVault = new Vault(buildVaultConfig(vaultAddress, null));

            // Авторизация по AppRole
            AuthResponse authResponse = authVault.auth().loginByAppRole(roleId, secretId);
            String clientToken = authResponse.getAuthClientToken();
            log.debug("Аутентификация через AppRole успешна, токен получен");

            // Клиент для работы с секретами с токеном
            return new Vault(buildVaultConfig(vaultAddress, clientToken));
        } catch (Exception e) {
            log.error("Ошибка подключения или аутентификации Vault", e);
            throw new VaultException("Ошибка подключения или аутентификации Vault: " + e.getMessage());
        }
    }

    /**
     * Собираем конфигурацию Vault:
     * - адрес
     * - опционально токен
     * - опционально SSL с кастомным CA
     */
    private VaultConfig buildVaultConfig(String address, String token) throws VaultException {
        try {
            VaultConfig config = new VaultConfig().address(address);

            if (token != null) {
                config.token(token);
            }

            // Загружаем сертификат из ресурсов и создаём временный файл
            InputStream caCertStream = VaultConfigLoader.getCaCertStream();
            if (caCertStream != null) {
                File tempFile;
                try {
                    tempFile = File.createTempFile("vault-oasi-tech", ".crt");
                    tempFile.deleteOnExit();

                    try (OutputStream out = new FileOutputStream(tempFile)) {
                        caCertStream.transferTo(out);
                    }
                } catch (IOException e) {
                    log.error("Ошибка при создании временного файла для CA-сертификата", e);
                    throw new VaultException("Ошибка при работе с CA-сертификатом: " + e.getMessage());
                }

                config.sslConfig(new SslConfig()
                        .pemFile(tempFile)
                        .verify(true)
                        .build());

                log.info("Используем кастомный CA-сертификат из ресурсов (временный файл: {})", tempFile.getAbsolutePath());
            } else {
                log.warn("CA-сертификат не найден, используется JVM trust store");
            }

            return config.build();
        } catch (VaultException e) {
            // Далее пробрасывае VaultException, дальше
            throw e;
        } catch (Exception e) {
            log.error("Ошибка формирования конфигурации Vault", e);
            throw new VaultException("Ошибка формирования конфигурации Vault: " + e.getMessage());
        }
    }

    /**
     * Читаем секрет из Vault и возвращает его содержимое в виде Map.
     */
    public Map<String, String> readSecretRaw() throws VaultException {
        try {
            log.info("Чтение секрета: {}", vaultSecretPath);

            LogicalResponse response = vaultWithToken.logical().read(vaultSecretPath);
            Map<String, String> data = response.getData();

            if (data == null || data.isEmpty()) {
                throw new VaultException("Секрет пустой или путь неверный: " + vaultSecretPath);
            }

            log.info("Секрет успешно получен ({} ключей)", data.size());
            log.debug("Содержимое секрета: {}", data);

            return data;
        } catch (Exception e) {
            log.error("Ошибка при чтении секрета из Vault", e);
            throw new VaultException("Ошибка при чтении секрета из Vault: " + e.getMessage());
        }
    }
}



        /*// Базовый путь из конфигов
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

    *//**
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
}*/

