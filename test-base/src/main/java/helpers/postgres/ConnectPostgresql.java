package helpers.postgres;

import models.user.LoadTestUser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import static config.ConfigHelper.getDbUrl;
import static config.ConfigHelper.getDbUrl1; // Предполагаем, что вы добавили новый метод для получения второго URL

public class ConnectPostgresql {

    private static final Logger logger = LoggerFactory.getLogger(ConnectPostgresql.class);

    // Метод для получения соединения к первой базе данных
    public static Connection getConnectionFirstDb() throws SQLException {
        LoadTestUser userr = new LoadTestUser(77); // Здесь вы можете изменить логику для выбора пользователя

        String dbUrl = getDbUrl(); // Получаем URL первой базы
        logger.info("Подключение к первой БД URL: " + dbUrl);
        logger.info("Пользователь: " + userr.getLogin());

        return getConnection(dbUrl, userr);
    }

    // Метод для получения соединения ко второй базе данных
    public static Connection getConnectionSecondDb() throws SQLException {
        LoadTestUser userr = new LoadTestUser(77); // Здесь вы можете изменить логику для выбора пользователя второго

        String dbUrl = getDbUrl1(); // Получаем URL второй базы
        logger.info("Подключение ко второй БД URL: " + dbUrl);
        logger.info("Пользователь: " + userr.getLogin());

        return getConnection(dbUrl, userr);
    }

    // Обобщенный метод для получения соединения с базой данных
    private static Connection getConnection(String dbUrl, LoadTestUser userr) throws SQLException {
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            logger.error("PostgresSQL JDBC Driver не найден", e);
            throw new SQLException("JDBC Driver не найден", e);
        }
        return DriverManager.getConnection(dbUrl, userr.getLogin(), userr.getPassword());
    }
}