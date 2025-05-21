package config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class LoginConfig {
    private static final String PROPERTIES_FILE = "config/login.properties";
    private static final Properties properties;
    private static final Logger logger = LoggerFactory.getLogger(LoginConfig.class);

    static {
        try {
            properties = loadProperties();
        } catch (IOException e) {
            logger.error("Ошибка при загрузке файла настроек", e);
            throw new RuntimeException("Ошибка при загрузке файла настроек", e);
        }
    }

    private static Properties loadProperties() throws IOException {
        Properties props = new Properties();
        InputStream inputStream = LoginConfig.class.getClassLoader().getResourceAsStream(PROPERTIES_FILE);
        if (inputStream == null) {
            throw new IOException("Файл не найден: " + PROPERTIES_FILE);
        }
        props.load(inputStream);
        return props;
    }

    public static String getLoginEdit() {
        return properties.getProperty("loginEdit");
    }

    public static String getLoginDn() {
        return properties.getProperty("loginDn");
    }
}