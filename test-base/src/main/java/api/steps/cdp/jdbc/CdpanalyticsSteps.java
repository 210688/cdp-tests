package api.steps.cdp.jdbc;

import org.junit.jupiter.api.Assertions;
import ru.mos.smart.helpers.postgres.ConnectPostgresql;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import static io.qameta.allure.Allure.step;


public class CdpanalyticsSteps {

    public static void testScriptResults() {
        step("Проверить, что запрос отправляет SELECT * FROM cdpanalytics.bpm LIMIT 10", () -> {
            executeQuery("SELECT * FROM cdpanalytics.bpm LIMIT 10", "name");
        });
    }

    public static void testDatabaseChangelog() {
        step("Проверить, что запрос отправляет SELECT * FROM cdpanalytics.databasechangelog LIMIT 10", () -> {
            executeQuery("SELECT * FROM cdpanalytics.databasechangelog LIMIT 10", "author");
        });
    }

    public static void testDatabaseChangelogLock() {
        step("Проверить, что запрос отправляет SELECT * FROM cdpanalytics.databasechangeloglock LIMIT 10", () -> {
            executeQuery("SELECT * FROM cdpanalytics.databasechangeloglock LIMIT 10", "locked");
        });
    }

    public static void testProcess() {
        step("Проверить, что запрос отправляет SELECT * FROM cdpanalytics.process LIMIT 10", () -> {
            executeQuery("SELECT * FROM cdpanalytics.process LIMIT 10", "bpm_id");
        });
    }

    public static void testRights() {
        step("Проверить, что запрос отправляет SELECT * FROM cdpanalytics.rights LIMIT 10", () -> {
            executeQuery("SELECT * FROM cdpanalytics.rights LIMIT 10", "name");
        });
    }

    public static void testTask() {
        step("Проверить, что запрос отправляет SELECT * FROM cdpanalytics.task LIMIT 10", () -> {
            executeQuery("SELECT * FROM cdpanalytics.task LIMIT 10", "task_id");
        });
    }

    public static void testTaskRight() {
        step("Проверить, что запрос отправляет SELECT * FROM cdpanalytics.task_right LIMIT 10", () -> {
            executeQuery("SELECT * FROM cdpanalytics.task_right LIMIT 10", "right_id");
        });
    }

    private static void executeQuery(String sqlExecute, String checkField) {
        step("Запустить скрипт: " + sqlExecute, () -> {
            Connection connection = null;
            try {
                connection = ConnectPostgresql.getConnection();
                try (Statement statement = connection.createStatement();
                     ResultSet resultSet = statement.executeQuery(sqlExecute)) {
                    Assertions.assertTrue(resultSet.isBeforeFirst(), "Нет данных, удовлетворяющих запросу: " + sqlExecute);
                    while (resultSet.next()) {
                        // Проверки в зависимости от поля
                        switch (checkField) {
                            case "name":
                                String name = resultSet.getString("name");
                                Assertions.assertNotNull(name, "Имя не должно быть NULL");
                                Assertions.assertFalse(name.trim().isEmpty(), "Имя не должно быть пустым");
                                break;

                            case "author":
                                String author = resultSet.getString("author");
                                Assertions.assertNotNull(author, "Автор не должен быть NULL");
                                Assertions.assertFalse(author.trim().isEmpty(), "Автор не должен быть пустым");
                                break;

                            case "locked":
                                String lockGranted = resultSet.getString("lockgranted");
                                Assertions.assertTrue(lockGranted == null || lockGranted.trim().isEmpty(), "LockGranted должно быть NULL или пустым");
                                break;

                            case "bpm_id":
                                String bpmId = resultSet.getString("bpm_id");
                                Assertions.assertNotNull(bpmId, "BPM_ID не должен быть NULL");
                                Assertions.assertFalse(bpmId.trim().isEmpty(), "BPM_ID не должен быть пустым");
                                break;

                            case "description":
                                String description = resultSet.getString("description");
                                Assertions.assertNotNull(description, "Описание не должно быть NULL");
                                Assertions.assertFalse(description.trim().isEmpty(), "Описание не должно быть пустым");
                                break;

                            case "task_id":
                                String taskId = resultSet.getString("task_id");
                                Assertions.assertNotNull(taskId, "Task ID не должен быть NULL");
                                Assertions.assertFalse(taskId.trim().isEmpty(), "Task ID не должен быть пустым");
                                break;

                            case "right_id":
                                String rightId = resultSet.getString("right_id");
                                Assertions.assertNotNull(rightId, "Right ID не должен быть NULL");
                                Assertions.assertFalse(rightId.trim().isEmpty(), "Right ID не должен быть пустым");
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
