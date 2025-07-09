import io.qameta.allure.*;
import io.restassured.response.Response;
import models.constructorForm.UserInfo;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;
import utils.FileDownloadManager;

import java.io.IOException;

import static helpers.DataValueProvider.getDataValues;
import static steps.ConstructorFormSteps.*;
import static utils.FileUtils.readStringFromFile;
import static utils.JsonUtils.checkFixJsonResponseFromServer;
import static utils.JsonUtils.checkingJsonResponseFromServer;

public class ConstructorFormTests{


    @Test
    @Epic("SMART")
    @Feature("LCS")
    @Story("Запросы к ecp-subjects")
    @AllureId("20728")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs")})
    @DisplayName("Получить данные о пользователе")
    @Description("Получить фио, логин, почту, инициалы, разрешения УЗ под которой ведутся работы")
    public void userInfoTest() {
        UserInfo actualUser = userInfo();
        //checkUserInfo(actualUser);
    }

    @Test
    @Epic("SMART")
    @Feature("LCS")
    @Story("Запросы к ecp-subjects")
    @AllureId("20724")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain")})
    @DisplayName("Получить группы доступа пользователя")
    @Description("Проверить получение списка групп доступа пользователя")
    public void checkGetUserAccessGroupList() throws IOException {
        String expectedResult = readStringFromFile(getDataValues("USER_ROLES"));

        Response response = getUserRoles(200);
        checkFixJsonResponseFromServer("Проверить получение групп доступа пользователя из под которого выполняется запрос",
                expectedResult, response);
    }

    @Test
    @Epic("SMART")
    @Feature("LCS")
    @Story("Запросы к ecp-subjects")
    @AllureId("20843")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain")})
    @DisplayName("Список объектов платформы")
    @Description("Проверить получение в ответе списка объектов платформы с описанием каждого объекта")
    public void checkGetListObjectPlatform() throws IOException {
        String expectedResult = readStringFromFile(getDataValues("LIST_OBJECT_PLATFORM"));
        Response response = getListObjectPlatform(200);
        checkingJsonResponseFromServer("Проверить получение в ответе списка объектов платформы с описанием каждого объекта",
                expectedResult, response);
    }

    @Test
    @Epic("SMART")
    @Feature("LCS")
    @Story("Изменение справочника")
    @AllureId("21854")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain")})
    @DisplayName("Скачать файл с расширение .jpg")
    @Description("Проверить, что файл с расширением '.jpg' скачивается")
    public void checkDownloadFileWithExtensionJpg() {
        String downloadPath = "test-base/src/main/resources/filesForTests/directoryForTempFiles";
        String fileName = "1.jpg";
        FileDownloadManager fileDownloadManager = new FileDownloadManager(downloadPath, fileName);
        Response response = getDownloadImage(200);
        fileDownloadManager.downloadAndValidateFile(response);
    }

    @Test
    @Epic("SMART")
    @Feature("LCS")
    @Story("Изменение справочника")
    @AllureId("21847")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain")})
    @DisplayName("Скачать файл с расширение .pdf")
    @Description("Проверить, что файл с расширением '.pdf' скачивается")
    public void checkDownloadFileWithExtensionPdf() {
        String downloadPath = "test-base/src/main/resources/filesForTests/directoryForTempFiles";
        String fileName = "tet.pdf";
        FileDownloadManager fileDownloadManager = new FileDownloadManager(downloadPath, fileName);
        Response response = getDownloadPdf(200);
        fileDownloadManager.downloadAndValidateFile(response);
    }
}