import io.qameta.allure.AllureId;
import io.qameta.allure.Description;
import io.qameta.allure.Owner;
import io.restassured.response.Response;
import models.LoadTestUser;
import models.constructor_form.UserInfo;
import models.dictionary.DictionaryModel;
import models.dictionary.Element;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;
import pages.cdp2.LoginPage;
import utils.FileDownloadManager;

import java.util.Arrays;
import java.util.List;

import static authorization.AuthorizationSpec.getAuthCookieForConstructorForm;
import static helper.DataValueProvider.getDataValues;
import static java.lang.Thread.sleep;
import static steps.AssertionService.checkDictionarySizeAndContents;
import static steps.AssertionService.checkUserLogin;
import static steps.ConstructorFormSteps.*;
import static utils.FileUtils.readStringFromResource;
import static utils.JsonUtils.checkFixJsonResponseFromServer;
import static utils.JsonUtils.checkingJsonResponseFromServer;

public class ConstructorFormTests {

    LoginPage loginPage = new LoginPage();

    @Test
    @Owner("Soldatov")
    @Tags({@Tag("catalogs"), @Tag("mdm"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("positive"), @Tag("miss")})
    @DisplayName("Скачать и сохранить справочник в формате JSON")
    @Description("Проверить успешное скачивание и сохранение справочника в формате JSON")
    void checkExportSystemDictionary() throws InterruptedException {
        LoadTestUser user = new LoadTestUser(29);
        loginPage.openAutorizationPageWithGosSudir();
        loginPage.authorizationInGovernmentEmployee(user.getLogin(), user.getPassword());
        sleep(50000);
    }

    @Test
    @AllureId("20728")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs")})
    @DisplayName("Получить данные о пользователе")
    @Description("Получить фио, логин, почту, инициалы, разрешения УЗ под которой ведутся работы")
    public void userInfoTest() {
        UserInfo actualUser = userInfo();
        checkUserLogin(actualUser);
    }

    @Test
    @AllureId("28226")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain")})
    @DisplayName("Добавить элементы в тестовый справочник")
    @Description("Проверить корректность добавления элементов в тестовый справочник")
    public void checkCreateAndDeleteElementDictionaryTest() {
        Element element1 = new Element(Arrays.asList(1, "Тестовый элемент для проверки заполнения 1", 1));
        Element element2 = new Element(Arrays.asList(2, "Тестовый элемент для проверки заполнения 2", 2));

        DictionaryModel dictionaryElementData = new DictionaryModel(
                Arrays.asList("ID", "NAME", "ORD"),
                Arrays.asList(element1, element2)
        );

        addElementInDictionaryAutotest(dictionaryElementData, 200);
        DictionaryModel listElementDictionary = getElementDictionary(200);
        checkDictionarySizeAndContents(listElementDictionary, List.of("Тестовый элемент для проверки заполнения 1",
                "Тестовый элемент для проверки заполнения 2"), 2);
        deleteElementInDictionary(200);
    }

    @Test
    @AllureId("28449")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain")})
    @DisplayName("Добавить и удалить элементы тестового справочника")
    @Description("Проверить, добавления и последующее удаление элементов в тестовом справочнике")
    public void checkCreateAndCheckDeleteElementDictionaryTest() {
        Element element1 = new Element(Arrays.asList(1, "Тестовый элемент для проверки заполнения 1", 1));
        Element element2 = new Element(Arrays.asList(2, "Тестовый элемент для проверки заполнения 2", 2));

        DictionaryModel dictionaryElementData = new DictionaryModel(
                Arrays.asList("ID", "NAME", "ORD"),
                Arrays.asList(element1, element2)
        );
        addElementInDictionaryAutotest(dictionaryElementData, 200);
        deleteElementInDictionary(200);
        DictionaryModel listElementDictionary = getElementDictionary(200);
        checkDictionarySizeAndContents(listElementDictionary, List.of(), 0);
    }

    @Test
    @AllureId("20724")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain")})
    @DisplayName("Получить группы доступа пользователя")
    @Description("Проверить получение списка групп доступа пользователя")
    public void checkGetUserAccessGroupList() {
        String expectedResult = readStringFromResource(getDataValues("USER_ROLES"));

        Response response = getUserRoles(200);
        checkFixJsonResponseFromServer("Проверить получение групп доступа пользователя из под которого выполняется запрос",
                expectedResult, response);
    }

    @Test
    @AllureId("20843")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain")})
    @DisplayName("Список объектов платформы")
    @Description("Проверить получение в ответе списка объектов платформы с описанием каждого объекта")
    public void checkGetListObjectPlatform() {
        String expectedResult = readStringFromResource(getDataValues("LIST_OBJECT_PLATFORM"));

        Response response = getListObjectPlatform(200);
        checkingJsonResponseFromServer("Проверить получение в ответе списка объектов платформы с описанием каждого объекта",
                expectedResult, response);
    }

    @Test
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