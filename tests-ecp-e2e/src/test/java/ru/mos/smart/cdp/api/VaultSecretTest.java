package ru.mos.smart.cdp.api;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import utils.vault.VaultAppRoleClient;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class VaultSecretTest {

    private static VaultAppRoleClient client;

    @BeforeAll
    static void setup() throws Exception {
        // Инициализация клиента один раз перед тестами
        client = new VaultAppRoleClient();
    }


    @Test
    void testReadUserSecretss() throws Exception {
        Map<String, String> secret = client.readSecretRaw();

        assertNotNull(secret, "Секрет не должен быть null");
        assertFalse(secret.isEmpty(), "Секрет не должен быть пустым");

        assertTrue(secret.containsKey("user1.login"), "Секрет должен содержать ключ 'user1.login'");
        assertTrue(secret.containsKey("user1.password"), "Секрет должен содержать ключ 'user1.password'");

        assertNotNull(secret.get("user1.login"), "Логин не должен быть null");
        assertNotNull(secret.get("user1.password"), "Пароль не должен быть null");

        assertFalse(secret.get("user1.login").toString().isBlank(), "Логин не должен быть пустым");
        assertFalse(secret.get("user1.password").toString().isBlank(), "Пароль не должен быть пустым");
    }
}