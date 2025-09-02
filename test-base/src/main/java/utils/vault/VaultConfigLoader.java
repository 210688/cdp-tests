package utils.vault;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class VaultConfigLoader {

    private static final Properties PROPS = new Properties();
    private static final Logger log = LoggerFactory.getLogger(VaultConfigLoader.class);

    static {
        loadProperties();
    }

    private static void loadProperties() {
        String[] possiblePaths = {
                "config/vault.properties",
        };

        for (String path : possiblePaths) {
            try (InputStream is = VaultConfigLoader.class.getClassLoader()
                    .getResourceAsStream(path)) {

                if (is != null) {
                    PROPS.load(is);
                    log.info("Успешно загружен конфиг из: " + path);
                    break;
                }
            } catch (IOException e) {
                log.error("Ошибка при чтении " + path + ": " + e.getMessage());
            }
        }

        if (PROPS.isEmpty()) {
            throw new RuntimeException("Файл vault.properties не найден в ресурсах!");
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

    public static InputStream getCaCertStream() {
        InputStream is = VaultConfigLoader.class
                .getClassLoader()
                .getResourceAsStream("config/vault-oasi-tech.crt");

        if (is == null) {
            throw new IllegalStateException("CA сертификат не найден в ресурсах!");
        }

        return is;
    }
}


/*        // Возвращаем путь если был уже создан
        if (tempCertPath != null) {
            return tempCertPath;
        }

        // Загружаем сертификат из ресурсов и создаем временный файл
        try (InputStream certStream = VaultConfigLoader.class.getClassLoader()
                .getResourceAsStream("config/vault-oasi-tech.passport.download.crt")) {

            if (certStream == null) {
                throw new RuntimeException("Сертификат vault-oasi-tech.passport.download.crt не найден в ресурсах!");
            }

            // Создаем временный файл для сертификата
            Path tempFile = Files.createTempFile("vault-cert-", ".crt");
            Files.copy(certStream, tempFile, StandardCopyOption.REPLACE_EXISTING);
            tempCertPath = tempFile.toAbsolutePath().toString();

            // Удаляем временный файл
            tempFile.toFile().deleteOnExit();

            return tempCertPath;

        } catch (IOException e) {
            throw new RuntimeException("Ошибка при загрузке сертификата", e);
        }
    }*/

