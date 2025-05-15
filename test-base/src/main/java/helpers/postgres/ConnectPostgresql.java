package helpers.postgres;
import models.user.LoadTestUser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import static config.ConfigHelper.getDbUrl;


public class ConnectPostgresql {

    static String dbUrl = getDbUrl();
    private static final Logger logger = LoggerFactory.getLogger(ConnectPostgresql.class);

    public static Connection getConnection() throws SQLException {
        LoadTestUser userr = new LoadTestUser(30);

        logger.info("Подключение к БД URL: " + dbUrl);
        logger.info(userr.getLogin(), userr.getPassword());
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            logger.error("PostgresSQL JDBC Driver не найден", e);
            throw new SQLException("JDBC Driver не найден", e);

        }
        return DriverManager.getConnection(dbUrl, userr.getLogin(), userr.getPassword());
    }
}
