package utils.vault;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class VaultConfigLoader {

    private static final Properties PROPS = new Properties();

    static {
        try (InputStream is = Thread.currentThread()
                .getContextClassLoader()
                .getResourceAsStream("config/vault.properties")) {

            if (is == null) {
                throw new RuntimeException("Файл vault.properties не найден в ресурсах!");
            }

            PROPS.load(is);
        } catch (IOException e) {
            throw new RuntimeException("Ошибка при чтении vault.properties", e);
        }
    }

    public static String getAddress() {
        return PROPS.getProperty("vault.address");
    }

    public static String getRoleId() {
        return PROPS.getProperty("vault.role.id");
    }

    public static String getSecretPath() {
        return PROPS.getProperty("vault.secret.path");
    }

    public static String getSecretId() {
        return PROPS.getProperty("vault.secret.id");
    }
}

