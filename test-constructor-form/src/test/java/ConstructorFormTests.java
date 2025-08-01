import helpers.junit.annotations.Comment;
import io.qameta.allure.*;
import io.restassured.response.Response;
import models.constructorForm.FormDto;
import models.constructorForm.UserInfo;
import models.constructorForm.permissions.PermissionObject;
import models.constructorForm.permissions.PermissionsDtoItem;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;
import utils.FileDownloadManager;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

import static helpers.DataValueProvider.getDataValues;
import static helpers.constructorForm.FormHelpers.createTestDictionary;
import static java.lang.System.getProperty;
import static java.nio.file.Paths.get;
import static steps.AssertionService.checkContainsPermission;
import static steps.AssertionService.checkUserData;
import static steps.ConstructorFormSteps.*;
import static utils.FileUtils.readStringFromFile;
import static utils.JsonUtils.checkFixJsonResponseFromServer;
import static utils.JsonUtils.checkingJsonResponseFromServer;

public class ConstructorFormTests{
    private static final String TEMP_PATH = get(getProperty("user.dir"), "test-base", "filesForTemp").toString();


    @Test
    @Epic("SMART")
    @Feature("LCS")
    @Story("Запросы к ecp-subjects")
    @AllureId("20728")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Получить данные о пользователе")
    @Description("Получить фио, логин, почту, разрешения УЗ под которой ведутся работы")
    public void userInfoTest() {
        UserInfo actualUser = userInfo();
        checkUserData(actualUser, "Пользователь Автотест", "autotest@krlb.ru", "cdp_autotest");
    }

    @Test
    @Comment("Запрос выполняется слишком долго")
    @Epic("SMART")
    @Feature("LCS")
    @Story("Запросы к ecp-subjects")
    @AllureId("20724")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Получить группы доступа пользователя")
    @Description("Проверить получение списка групп доступа пользователя")
    public void checkGetUserAccessGroupList() throws IOException {
        String expectedResult = readStringFromFile(getDataValues("USER_ROLES"));

        Response response = getUserRoles(200);
        checkFixJsonResponseFromServer("Проверить получение групп доступа пользователя из под которого выполняется запрос",
                expectedResult, response);
    }

    @Test
    @Comment("Запрос выполняется слишком долго")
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
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Скачать файл с расширение .jpg")
    @Description("Проверить, что файл с расширением '.jpg' скачивается")
    public void checkDownloadFileWithExtensionJpg() {
        FileDownloadManager fileDownloadManager = new FileDownloadManager(TEMP_PATH, "1.jpg");
        Response response = getDownloadImage(200);
        fileDownloadManager.downloadAndValidateFile(response);
    }

    @Test
    @Epic("SMART")
    @Feature("LCS")
    @Story("Изменение справочника")
    @AllureId("21847")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Скачать файл с расширение .pdf")
    @Description("Проверить, что файл с расширением '.pdf' скачивается")
    public void checkDownloadFileWithExtensionPdf() {
        FileDownloadManager fileDownloadManager = new FileDownloadManager(TEMP_PATH, "test.pdf");
        Response response = getDownloadPdf(200);
        fileDownloadManager.downloadAndValidateFile(response);
    }

    @Test
    @Epic("SMART")
    @Feature("LCS")
    @Story("Изменение внешнего справочника")
    @AllureId("20792")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Добавить доступ на чтение")
    @Description("Проверить, что добавляется доступ на чтение справочника у пользователя")
    public void checkAddUserFromRead() {
        FormDto createdDictionary = createTestDictionary();
        int dictionaryId = createdDictionary.getId();
        String code = createdDictionary.getCode();
        saveModelDictionary(String.valueOf(dictionaryId), code, 200);

        PermissionsDtoItem item = new PermissionsDtoItem()
                .setSubjectId("ecp_autotests")
                .setPermissions("All")
                .setPermissionObject(new PermissionObject()
                        .setDiscriminator("SimplePermissionObjectDto")
                        .setMetaObjectId(dictionaryId));

        List<PermissionsDtoItem> payload = Collections.singletonList(item);
        addDictionaryReadAccess(payload, 200);
        List<PermissionsDtoItem> responseItems = getUserAccessRightToTheObject(String.valueOf(dictionaryId), 200);
        checkContainsPermission(responseItems, "ecp_autotests", "All");
        deleteAllAccessToObject(String.valueOf(dictionaryId), 200);
    }
}

