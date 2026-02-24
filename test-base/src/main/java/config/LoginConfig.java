package config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class LoginConfig {

    private static final Logger LOG = LoggerFactory.getLogger(LoginConfig.class);
    private static final String PROPERTIES_FILE = "config/login.properties";
    private static final Properties PROPERTIES;

    static {
        try {
            PROPERTIES = loadProperties();
        } catch (IOException e) {
            LOG.error("Ошибка при загрузке файла настроек", e);
            throw new RuntimeException("Ошибка при загрузке файла настроек", e);
        }
    }

    private LoginConfig() {
    }

    private static Properties loadProperties() throws IOException {
        Properties props = new Properties();

        try (InputStream inputStream = LoginConfig.class
                .getClassLoader()
                .getResourceAsStream(PROPERTIES_FILE)) {

            if (inputStream == null) {
                throw new IOException("Файл не найден: " + PROPERTIES_FILE);
            }

            props.load(inputStream);
        }

        return props;
    }

    public static String getLoginEdit() {
        return PROPERTIES.getProperty("loginEdit");
    }

    public static String getLoginDn() {
        return PROPERTIES.getProperty("loginDn");
    }
}