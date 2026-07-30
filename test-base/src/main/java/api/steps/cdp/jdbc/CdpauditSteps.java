package api.steps.cdp.jdbc;

import helpers.postgres.ConnectPostgresql;
import org.junit.jupiter.api.Assertions;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import static io.qameta.allure.Allure.step;



public class CdpauditSteps {
    public static void testAuditTrail() {
        step("Проверить, что запрос отправляет SELECT * FROM cdpaudit.audit_trail LIMIT 10", () -> {
            executeQuery("select * from cdpaudit.audit_trail LIMIT 10", "id");
        });
    }
    public static void testAuditTrailCdpMain() {
        step("Проверить, что запрос отправляет SELECT * FROM cdpaudit.audit_trail_cdpmain_main LIMIT 10", () -> {
            executeQuery("select * from cdpaudit.audit_trail LIMIT 10", "action");
        });
    }
    private static void executeQuery(String sqlExecute, String checkField) {
        step("Запустить скрипт: " + sqlExecute, () -> {
            Connection connection = null;
            try {
                connection = ConnectPostgresql.getConnectionSecondDb();
                try (Statement statement = connection.createStatement();
                     ResultSet resultSet = statement.executeQuery(sqlExecute)) {
                    Assertions.assertTrue(resultSet.isBeforeFirst(), "Нет данных, удовлетворяющих запросу: " + sqlExecute);
                    while (resultSet.next()) {
                        switch (checkField) {
                            case "id":
                                String id = resultSet.getString("id");
                                Assertions.assertNotNull(id, "Id не должно быть NULL");
                                Assertions.assertFalse(id.trim().isEmpty(), "Id не должно быть пустым");
                                break;
                            case "action":
                                String action = resultSet.getString("action");
                                Assertions.assertNotNull(action, "Действие не должно быть NULL");
                                Assertions.assertFalse(action.trim().isEmpty(), "Действие не должно быть пустым");
                                break;
                            default:
                                throw new IllegalArgumentException("Неизвестное поле для проверки: " + checkField);
                        }
                    }
                }
            } catch (SQLException e) {
                Assertions.fail("Ошибка при выполнении SQL: " + e.getMessage());
            } finally {
                if (connection != null) {
                    try {
                        connection.close();
                    } catch (SQLException e) {
                        e.printStackTrace();
                    }
                }
            }
        });
    }
}
