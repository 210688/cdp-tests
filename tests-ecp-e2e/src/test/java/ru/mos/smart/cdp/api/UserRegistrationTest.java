package ru.mos.smart.cdp.api;

import helpers.junit.annotations.Layer;
import io.qameta.allure.*;
import models.cdp.profileUser.PasswordData;
import models.cdp.profileUser.UserAttributes;
import models.cdp.profileUser.UserData;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static api.steps.cdp.userProfile.UserProfileSteps.assignRandomPasswordToUser;
import static api.steps.cdp.userProfile.UserProfileSteps.createUser;
import static java.lang.System.getProperty;
import static java.nio.file.Paths.get;
import static org.apache.http.HttpStatus.SC_OK;
import static utils.RandomUtils.generatePassword;


@Epic("OASI")
@Feature("CDP")
@Story("IDP-REG")
public class UserRegistrationTest {

    UserData userData = new UserData();
    String job = userData.getJob();
    String organization = userData.getOrganization();
    String snils = userData.getSnils();
    String telephone = userData.getTelephone();
    private String blockedUserDn;
    private static final String TEMP_PATH = get(getProperty("user.dir"), "test-base", "registerUser").toString();
    private static final Logger logger = LoggerFactory.getLogger(UserRegistrationTest.class);


    @Test
    //@AllureId("22018")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("registration"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("ldap"), @Tag("cdp"), @Tag("platform")})
    @DisplayName("Регистрация пользователя в системе")
    @Description("Проверить, что пользователь успешно зарегистрирован в системе")
    void userRegistration() {
        List<String> registeredUsers = new ArrayList<>();
        try {

            for (int i = 0; i < 20; i++) {
                String login = DataUser.getLogin();
                String email = DataUser.getEmail(login);
                UserAttributes regRequestData = new UserAttributes()
                        .setUid(login)
                        .setDisplayName("Тестовый пользователь для автотестов")
                        .setCn("Тестовый пользователь для автотестов")
                        .setGivenName("Тестовый пользователь для автотестов")
                        .setSn("Тестовый пользователь для автотестов")
                        .setTitle(job)
                        .setSnils(snils)
                        .setMail(email)
                        .setOu("Авто")
                        .setTelephoneNumber(telephone)
                        .setOrgDn(organization);
                System.out.println(login);
                createUser(regRequestData, SC_OK);
                registeredUsers.add(login);
            }

            String excelFilePath = TEMP_PATH + "/registered_users.xlsx";
            writeToExcel(registeredUsers, excelFilePath);
        } catch (Exception e) {
            System.err.println("Ошибка при регистрации пользователей: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void writeToExcel(List<String> logins, String filePath) throws IOException {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("Users");

            //Заголовки
            Row headerRow = sheet.createRow(0);
            headerRow.createCell(0).setCellValue("Пользователь");
            headerRow.createCell(1).setCellValue("Пароль");

            //Данные
            for (int i = 0; i < logins.size(); i++) {
                Row row = sheet.createRow(i + 1);
                row.createCell(0).setCellValue(logins.get(i));
                row.createCell(1).setCellValue("");
            }

            //ширина колонок
            sheet.autoSizeColumn(0);
            sheet.autoSizeColumn(1);

            //Сохранение файла
            try (FileOutputStream outputStream = new FileOutputStream(filePath)) {
                workbook.write(outputStream);
                System.out.println("Excel-файл создан: " + filePath);
            }
        }

    }

    private static class DataUser {
        private static final AtomicInteger counter = new AtomicInteger(47);
        private static final String EMAIL_DOMAIN = "@test.ru";

        public static String getLogin() {
            int num = counter.getAndIncrement();
            if (num > 1000) {
                throw new IllegalStateException("Достигнут лимит в 1000 пользователей");
            }
            return String.format("cdp-test%d", num);
        }

        public static String getEmail(String login) {
            return login + EMAIL_DOMAIN;
        }
    }

    /**
     * Генерация паролей для пользователей из Excel-файла
     */
    @Test
    void generateRandomPasswordUser() throws IOException {
        // ==================================================
        // 1. ФОРМИРОВАНИЕ ПУТИ К ФАЙЛУ
        // ==================================================
        String excelPath = Paths.get(TEMP_PATH, "registered_users.xlsx").toString();
        logger.info("Начинаем обработку файла: {}", excelPath);

        try {
            // ==================================================
            // 2. ОТКРЫТИЕ EXCEL-ФАЙЛА ДЛЯ ЧТЕНИЯ/ЗАПИСИ
            // ==================================================
            FileInputStream fis = new FileInputStream(excelPath);
            Workbook workbook = WorkbookFactory.create(fis);
            Sheet sheet = workbook.getSheetAt(0);

            // ==================================================
            // 3. ОБРАБОТКА КАЖДОГО ПОЛЬЗОВАТЕЛЯ в файле Excel
            // ==================================================
            for (int i = 1; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue; //игнорируем/пропускаем пустые строки

                //3.1. Получить логин из первой колонки
                Cell loginCell = row.getCell(0);
                if (loginCell == null) continue;

                String login = loginCell.getStringCellValue().trim();
                if (login.isEmpty()) continue;

                // ==================================================
                // 4. ГЕНЕРАЦИЯ ПАРОЛЯ
                // ==================================================
                String password = generatePassword(); //Метод для генерации рандомного пароля

                // 4.1. Формируем DN для составления логина
                String dn = "uid=" + login + ",ou=Кронверк Лаб,ou=Подрядные организации,ou=Пользователи";

                // 4.2. Создание объекта с данными пароля
                PasswordData passwordData = new PasswordData()
                        .setChangeAutorId(null)
                        .setDn(dn)
                        .setPassword(password);

                // 4.3. Генерация рандомного пароля для пользователя
                assignRandomPasswordToUser(passwordData, 200);

                // ==================================================
                // 5. ЗАПИСЬ ПАРОЛЯ В EXCEL
                // ==================================================
                Cell passwordCell = row.getCell(1);
                if (passwordCell == null) {
                    passwordCell = row.createCell(1); //Если ячейки нет то создаем
                }
                passwordCell.setCellValue(password); //Записываем пароль в ячейку
            }

            // ==================================================
            // 6. СОХРАНЯЕМ ИЗМЕНЕНИЯ
            // ==================================================
            fis.close(); // Закрытие потока чтения
            FileOutputStream fos = new FileOutputStream(excelPath);
            workbook.write(fos);
            fos.close();
            workbook.close();

        } catch (IOException e) {
            System.err.println("Ошибка при работе с Excel файлом: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
