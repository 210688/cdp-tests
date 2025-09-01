package ru.mos.smart.cdp.api;

import com.bettercloud.vault.VaultException;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import utils.vault.VaultAppRoleClientImportCert;
import utils.vault.VaultConfigLoader;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class VaultSecretTest {

    private static VaultAppRoleClientImportCert vaultClient;
    private static final String VAULT_URL = "https://vault-oasi-tech.passport.local";
    private static final String USERNAME = "soldatovks";
    private static final String PASSWORD = "WBmOdHpM30Qd";

    private static final Logger logger = LoggerFactory.getLogger(VaultSecretTest.class);

    @BeforeAll
    static void setup() throws VaultException {
        // Инициализация клиента один раз перед тестами
        vaultClient = new VaultAppRoleClientImportCert();
    }


    @Test
    void testReadUserSecretss() throws Exception {
        Map<String, String> secret = vaultClient.readSecretRaw();

        assertNotNull(secret, "Секрет не должен быть null");
        assertFalse(secret.isEmpty(), "Секрет не должен быть пустым");

        assertTrue(secret.containsKey("user1.login"), "Секрет должен содержать ключ 'user1.login'");
        assertTrue(secret.containsKey("user1.password"), "Секрет должен содержать ключ 'user1.password'");

        assertNotNull(secret.get("user1.login"), "Логин не должен быть null");
        assertNotNull(secret.get("user1.password"), "Пароль не должен быть null");

        assertFalse(secret.get("user1.login").isBlank(), "Логин не должен быть пустым");
        assertFalse(secret.get("user1.password").isBlank(), "Пароль не должен быть пустым");
    }

    @Test
    void testGetToken() throws VaultException {
        System.out.println("=== Диагностика подключения к Vault ===");

        // Выводим конфигурационные параметры
        System.out.println("Vault Address: " + VaultConfigLoader.getAddress());
        System.out.println("Role ID: " + VaultConfigLoader.getRoleId());
        System.out.println("Secret ID: " + (VaultConfigLoader.getSecretId()));
        System.out.println("CA Cert Path: " + VaultConfigLoader.getCaCertPath());
        System.out.println("Secret Path: " + VaultConfigLoader.getSecretPath());

        try {
            System.out.println("\n🔄 Создаем Vault клиент...");
            VaultAppRoleClientImportCert client = new VaultAppRoleClientImportCert();
            System.out.println("✅ Клиент создан успешно!");

            System.out.println("\n📖 Пытаемся прочитать секрет...");
            var secrets = client.readSecretRaw();
            System.out.println("✅ Успешно прочитано секретов: " + secrets.size());

        } catch (VaultException e) {
            System.err.println("❌ VaultException: " + e.getMessage());
            if (e.getCause() != null) {
                System.err.println("Причина: " + e.getCause().getMessage());
            }
        } catch (Exception e) {
            System.err.println("❌ Общая ошибка: " + e.getMessage());
            e.printStackTrace();
        }
    }
}