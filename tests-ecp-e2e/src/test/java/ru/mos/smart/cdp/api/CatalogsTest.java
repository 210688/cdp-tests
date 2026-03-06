package ru.mos.smart.cdp.api;

import api.steps.cdp.catalogs.CatalogSteps;
import helpers.junit.annotations.*;
import io.qameta.allure.*;
import io.restassured.response.Response;
import models.cdp.catalog.CatalogDoc;
import models.cdp.catalog.CatalogsPublishRoot;
import models.cdp.catalog.catalogCrudUpdate.CatalogAttributs;
import models.cdp.catalog.catalogCrudUpdate.CatalogDictionary;
import models.cdp.catalog.catalogCsv.CsvBuild;
import models.cdp.erknm.ErknmData;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static api.steps.cdp.catalogs.CatalogSteps.*;
import static data.enums.loadTestFiles.DocumentValueProvider.getDocumentValue;
import static org.apache.http.HttpStatus.SC_NOT_FOUND;
import static org.apache.http.HttpStatus.SC_OK;
import static utils.AssertionUtils.JsonAssertions.*;
import static utils.ErrorMessage.DELETE_DOCUMENT_PUBLISH;
import static utils.FileUtils.readStringFromFile;
import static utils.SoftAssertUtils.assertAll;


@Epic("OASI")
@Feature("CDP")
@Story("CATALOGS")
public class CatalogsTest {
    @Test
    @AllureId("20367")
    @Owner("Soldatov")
    @Layer("api")
    @Tags({@Tag("ehd"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("dicts"), @Tag("mdm"), @Tag("positive"), @Tag("platform")})
    @Component("Справочники")
    @DisplayName("Получить информацию о каталоге по его коду и источнику данных")
    @Description("Проверить, что в ответе содержится информация о запрошенном каталоге")
    void getCatalogSpec() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("CATALOG_DOCUMENT"));
        CatalogDoc document = getCatalogDocument("EHD", 147, SC_OK);
        checkCatalogModelJson(document, expectedResponse);
        checkCatalogData(document, 147, "EHD",
                "Органы записи актов гражданского состояния " +
                "(структурные подразделения Управления ЗАГС Москвы)");
        assertAll();
    }

    @Test
    @Comment(description = "На проде нельзя запускать автоматические процессы")
    @AllureId("24792")
    @Owner("Gordienko")
    @Layer("api")
    @OnPreprodAndStageAndLcsOnly
    @Tags({@Tag("ehd"), @Tag("stage"), @Tag("preprod"), @Tag("onlyStageAndPreprod"), @Tag("cdp"), @Tag("dicts"),
            @Tag("mdm"), @Tag("positive"), @Tag("platform")})
    @Component("Справочники")
    @DisplayName("Запустить автоматический процесс публикации данных каталога в ОДОПМ")
    @Description("Проверить, что отображается запущенный автоматический процесс публикации данных каталога в ОДОПМ")
    void startTheAutomaticProcessOfPublishingCatalogDataInOdpms() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("CATALOGS_ODOPM_START_AUTO_PROCESS_RESPONSE"));
        Response response = CatalogSteps.startTheAutomaticProcessOfPublishingCatalogDataInOdpms("MKA", "337", SC_OK);
        verifyThatTheRunningAutomaticProcessOfPublishingCatalogDataInOdpsIsDisplayed(expectedResponse, response);
    }

    @Test
    @Comment(description = "На проде нельзя запускать бизнес-процесс")
    @AllureId("24793")
    @Owner("Gordienko")
    @Layer("api")
    @OnPreprodAndStageAndLcsOnly
    @Tags({@Tag("ehd"), @Tag("stage"), @Tag("preprod"), @Tag("onlyStageAndPreprod"), @Tag("cdp"), @Tag("dicts"),
            @Tag("mdm"), @Tag("positive"), @Tag("platform")})
    @Component("Справочники")
    @DisplayName("Запустить бизнес-процесс публикации данных каталога в ОДОПМ")
    @Description("Проверить, что запустился бизнес-процесс публикации данных каталога в ОДОПМ")
    void launchTheBusinessProcessOfPublishingCatalogDataInOdpm() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("CATALOGS_ODOPM_START_BPM_PROCESS_RESPONSE"));
        Response response = CatalogSteps.launchTheBusinessProcessOfPublishingCatalogDataInOdpm("MKA", "337", SC_OK);
        checkJsonEquality("Проверить, что запустился бизнес-процесс публикации данных каталога в ОДОПМ",
                expectedResponse, response);
    }

    @Test
    @Comment(description = "На проде нельзя запускать генерацию csv файлов")
    @AllureId("24141")
    @Owner("Gordienko")
    @Layer("api")
    @OnPreprodAndStageAndLcsOnly
    @Tags({@Tag("ehd"), @Tag("stage"), @Tag("preprod"), @Tag("onlyStageAndPreprod"), @Tag("cdp"), @Tag("dicts"),
            @Tag("mdm"), @Tag("positive"), @Tag("platform")})
    @Component("Справочники")
    @DisplayName("Запустить генерацию csv файлов для загрузки код каталога и код источника из архива")
    @Description("Проверить, что запустилась генерация csv файлов для загрузки код каталога и код источника из архива")
    void startGeneratingCsvFilesToDownloadTheCatalogFromTheArchive() {
        CsvBuild builds = CatalogSteps.startGeneratingCsvFilesToDownloadTheCatalogFromTheArchive("EHD", "4235", SC_OK);
        checkThatTheGenerationOfCsvFilesForLoadingTheCatalogFromTheArchiveHasStarted
                (builds, "EHD", "4235");
    }

    @Test
    @Defect({
            "https://itpm.mos.ru/browse/CDP-1532",
            "https://itpm.mos.ru/browse/CDP-1533"
    })
    @Comment(description = "На проде нельзя запускать загрузку каталогов. Заведены дефекты на отсутствие правильных ответов от сервера")
    @AllureId("24778")
    @Owner("Gordienko")
    @Layer("api")
    @OnPreprodAndStageAndLcsOnly
    @Tags({@Tag("ehd"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("dicts"),
            @Tag("mdm"), @Tag("positive"), @Tag("platform"), @Tag("defect")})
    @Component("Справочники")
    @DisplayName("Запустить загрузку всех связанных с указанным каталогом справочников из внешнего ЕХД")
    @Description("Проверить, что запустилась загрузка всех связанных с указанным каталогом справочников из внешнего ЕХД")
    void startDownloadingAllReferenceBooksAssociatedWithTheSpecifiedDirectoryFromAnExternalExd() {
        Response response = CatalogSteps.startDownloadingAllReferenceBooksAssociatedWithTheSpecifiedDirectoryFromAnExternalExd
                ("EHD", "4235", SC_OK);
        CatalogSteps.checkThatTheDownloadOfAllReferenceBooksAssociatedWithTheSpecifiedDirectoryFrom(response.getBody().asString());
    }

    @Test
    @Defect({
            "https://itpm.mos.ru/browse/CDP-1532",
            "https://itpm.mos.ru/browse/CDP-1533"
    })
    @Comment(description = "На проде нельзя запускать загрузку каталогов. Заведены дефекты на отсутствие правильных ответов от сервера")
    @AllureId("24689")
    @Owner("Gordienko")
    @Layer("api")
    @OnPreprodAndStageAndLcsOnly
    @Tags({@Tag("ehd"), @Tag("stage"), @Tag("preprod"), @Tag("onlyStageAndPreprod"), @Tag("cdp"), @Tag("dicts"),
            @Tag("mdm"), @Tag("positive"), @Tag("platform"), @Tag("defect")})
    @Component("Справочники")
    @DisplayName("Запустить загрузку/обновление информации обо всех справочниках ЕХД для указанного источника")
    @Description("Проверить, что запустилась загрузка/обновления информации обо всех справочниках ЕХД для указанного источника")
    void startDownloadingUpdatingInformationAboutAllEhdDirectoriesForTheSpecifiedSource() {
        Response response = CatalogSteps.startDownloadingUpdatingInformationAboutAllEhdDirectoriesForTheSpecifiedSource("EHD", SC_OK);
        CatalogSteps.checkThatTheDownloadUpdateOfInformationAboutAll(response.getBody().asString());
    }

    @Test
    @Defect({
            "https://itpm.mos.ru/browse/CDP-1532",
            "https://itpm.mos.ru/browse/CDP-1533"
    })
    @Comment(description = "На проде нельзя запускать загрузку каталогов. Заведены дефекты на отсутствие правильных ответов от сервера")
    @AllureId("24780")
    @Owner("Gordienko")
    @Layer("api")
    @OnPreprodAndStageAndLcsOnly
    @Tags({@Tag("ehd"), @Tag("stage"), @Tag("preprod"), @Tag("onlyStageAndPreprod"), @Tag("cdp"), @Tag("dicts"),
            @Tag("mdm"), @Tag("positive"), @Tag("platform"), @Tag("defect")})
    @Component("Справочники")
    @DisplayName("Запустить загрузку всех связанных с указанным каталогом справочников из внешнего ЕХД(ehd)")
    @Description("Проверить, что запустилась загрузка всех связанных с указанным каталогом справочников из внешнего ЕХД")
    void startDownloadingAllReferenceBooksAssociatedWithTheSpecifiedDirectoryFromAnExternal() {
        Response response = CatalogSteps.startDownloadingAllReferenceBooksAssociatedWithTheSpecifiedDirectoryFromAnExternal("4235", SC_OK);
        CatalogSteps.checkThatTheDownloadOfAllReferenceBooksAssociatedWithTheSpecifiedDirectory(response.getBody().asString());
    }

    @Test
    @Comment(description = "На проде нельзя запускать загрузку каталога из архива")
    @AllureId("24775")
    @Owner("Gordienko")
    @Layer("api")
    @OnPreprodAndStageAndLcsOnly
    @Tags({@Tag("ehd"), @Tag("stage"), @Tag("preprod"), @Tag("onlyStageAndPreprod"), @Tag("cdp"), @Tag("dicts"),
            @Tag("mdm"), @Tag("positive"), @Tag("platform")})
    @Component("Справочники")
    @DisplayName("Запустить загрузку каталога из архива")
    @Description("Проверить, что запустилась загрузка каталога из архива")
    void startDownloadingTheCatalogFromTheArchive() {
        CatalogSteps.startDownloadingTheCatalogFromTheArchive("4235", SC_OK);
    }

    @Test
    @Defect({
            "https://itpm.mos.ru/browse/CDP-1532",
            "https://itpm.mos.ru/browse/CDP-1533"
    })
    @Comment(description = "На проде нельзя запускать загрузку каталогов. Заведены дефекты на отсутствие правильных ответов от сервера")
    @AllureId("24785")
    @Owner("Gordienko")
    @Layer("api")
    @OnPreprodAndStageAndLcsOnly
    @Tags({@Tag("ehd"), @Tag("stage"), @Tag("preprod"), @Tag("onlyStageAndPreprod"), @Tag("cdp"), @Tag("dicts"),
            @Tag("mdm"), @Tag("positive"), @Tag("platform"), @Tag("defect")})
    @Component("Справочники")
    @DisplayName("Запустить загрузку/обновление данных геометрии")
    @Description("Проверить, что запустилась загрузка/обновлениий данных геометрии")
    void startLoadingUpdatingGeometryData() {
        Response response = CatalogSteps.startLoadingUpdatingGeometryData("EHD", "4235", SC_OK);
        CatalogSteps.checkThatGeometryDataLoadingUpdatesHaveStarted(response.getBody().asString());
    }

    @Test
    @Defect({
            "https://itpm.mos.ru/browse/CDP-1532",
            "https://itpm.mos.ru/browse/CDP-1533"
    })
    @Comment(description = "На проде нельзя запускать загрузку данных геометрий. Заведены дефекты на отсутствие правильных ответов от сервера")
    @AllureId("24786")
    @Owner("Gordienko")
    @Layer("api")
    @OnPreprodAndStageAndLcsOnly
    @Tags({@Tag("ehd"), @Tag("stage"), @Tag("preprod"), @Tag("onlyStageAndPreprod"), @Tag("cdp"), @Tag("dicts"),
            @Tag("mdm"), @Tag("positive"), @Tag("platform"), @Tag("defect")})
    @Component("Справочники")
    @DisplayName("Запустить загрузку/обновление данных геометрии(srid)")
    @Description("Проверить, что запустилась загрузка/обновлениий данных геометрии(srid)")
    void startLoadingUpdatingGeometryDataSrid() {
        Response response = CatalogSteps.startLoadingUpdatingGeometryDataSrid("EHD", "4235", "1", SC_OK);
        checkThatTheDownloadUpdateOfInformationStarted("Проверить, что запустилась загрузка/обновлений данных геометрии(srid)",
                response.getBody().asString());
    }

    @Test
    @Defect({
            "https://itpm.mos.ru/browse/CDP-1532",
            "https://itpm.mos.ru/browse/CDP-1533"
    })
    @Comment(description = "На проде нельзя запускать загрузку обо всех каталогах. Заведены дефекты на отсутствие правильных ответов от сервера")
    @AllureId("24806")
    @Owner("Gordienko")
    @Layer("api")
    @OnPreprodAndStageAndLcsOnly
    @Tags({@Tag("ehd"), @Tag("stage"), @Tag("preprod"), @Tag("onlyStageAndPreprod"), @Tag("cdp"), @Tag("dicts"),
            @Tag("mdm"), @Tag("positive"), @Tag("platform")})
    @Component("Справочники")
    @DisplayName("Запустить загрузку/обновление информации обо всех каталогах ЕХД")
    @Description("Проверить, что запустилась загрузка/обновлений информации обо всех каталогах ЕХД")
    void startDownloadingUpdatingInformationAboutAllEhdDirectories() {
        Response response = CatalogSteps.startDownloadingUpdatingInformationAboutAllEhdDirectories(SC_OK);
        checkThatTheDownloadUpdateOfInformationStarted("Проверить, что запустилась загрузка/обновлений информации обо всех каталогах ЕХД",
                response.getBody().asString());
    }

    @Test
    @Defect("https://itpm.mos.ru/browse/CDP-2328")
    @AllureId("24702")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("ehd"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("dicts"),
            @Tag("mdm"), @Tag("positive"), @Tag("platform")})
    @Component("Справочники")
    @DisplayName("Обновить данные документа заданного типа через JSON Patch (частичное) через PUT")
    @Description("Проверить, что обновляются данные документа заданного типа со значением 20 с JSON Patch (частичное) через PUT")
    void updateDocumentDataOfAGivenTypeViaJsonPatchPartialViaPut() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("CATALOGS_CRUD_PATCH_ID_RESPONSE_20"));
        Response response = updateDocumentDataOfAGivenTypeViaJsonPatchPartialViaPut20("CATALOGSPEC",
                "0bcf77b0-53da-41c1-afe0-e2ac343ff8e1", SC_OK);
        checkThatTheDocumentDataWithValue20PartialIsUpdated(expectedResponse, response);
        String expectedResponses = readStringFromFile(getDocumentValue("CATALOGS_CRUD_PATCH_ID_RESPONSE_15"));
        Response responses = updateDocumentDataOfAGivenTypeViaJsonPatchPartialViaPut15("CATALOGSPEC",
                "0bcf77b0-53da-41c1-afe0-e2ac343ff8e1", SC_OK);
        checkThatTheDocumentDataWithValue15PartialIsUpdated(expectedResponses, responses);
    }

    @Test
    @Defect({
            "https://itpm.mos.ru/browse/CDP-1532",
            "https://itpm.mos.ru/browse/CDP-1533"
    })
    @Comment(description = "На проде нельзя запускать загрузку обо всех справочниках. Заведены дефекты на отсутствие правильных ответов от сервера")
    @AllureId("24783")
    @Owner("Soldatov")
    @Layer("api")
    @OnPreprodAndStageAndLcsOnly
    @Tags({@Tag("ehd"), @Tag("stage"), @Tag("preprod"), @Tag("onlyStageAndPreprod"), @Tag("cdp"), @Tag("dicts"),
            @Tag("mdm"), @Tag("positive"), @Tag("platform"), @Tag("defect")})
    @Component("Справочники")
    @DisplayName("Запустить загрузку/обновление информации обо всех справочниках ЕХД")
    @Description("Проверить, что запустилась загрузка/обновлений информации обо всех справочниках ЕХД")
    void startDownloadingUpdatingInformationAboutAllEhdCatalogs() {
        Response response = CatalogSteps.startDownloadingUpdatingInformationAboutAllEhdCatalogs(SC_OK);
        checkThatTheDownloadUpdateOfInformationStarted("Проверить, что запустилась загрузка/обновлений информации обо всех справочниках ЕХД",
                response.getBody().asString());
    }

    @Test
    @Defect({
            "https://itpm.mos.ru/browse/CDP-1532",
            "https://itpm.mos.ru/browse/CDP-1533"
    })
    @Comment(description = "На проде нельзя запускать загрузку. Заведены дефекты на отсутствие правильных ответов от сервера")
    @AllureId("24690")
    @Owner("Soldatov")
    @Layer("api")
    @OnPreprodAndStageAndLcsOnly
    @Tags({@Tag("ehd"), @Tag("stage"), @Tag("preprod"), @Tag("onlyStageAndPreprod"), @Tag("cdp"), @Tag("dicts"),
            @Tag("mdm"), @Tag("positive"), @Tag("platform"), @Tag("defect")})
    @Component("Справочники")
    @DisplayName("Запустить загрузку/обновление справочника из внешнего ЕХД")
    @Description("Проверить, что запустилась загрузка/обновление справочника из внешнего ЕХД")
    void checkLoadUpdatingDictExternalEhd() {
        Response response = startLoadAndUpdateDictFromExternalEhd("EHD", 1996, 200);
        checkThatTheDownloadUpdateOfInformationStarted("Проверить, что запустилась загрузка/обновлений справочника из внешнего ЕХД",
                response.getBody().asString());
    }

    @Test
    @Defect({
            "https://itpm.mos.ru/browse/CDP-1532",
            "https://itpm.mos.ru/browse/CDP-1533"
    })
    @Comment(description = "На проде нельзя запускать загрузку. Заведены дефекты на отсутствие правильных ответов от сервера")
    @AllureId("24148")
    @Owner("Soldatov")
    @Layer("api")
    @OnPreprodAndStageAndLcsOnly
    @Tags({@Tag("ehd"), @Tag("stage"), @Tag("preprod"), @Tag("onlyStageAndPreprod"), @Tag("defect")})
    @Component("Справочники")
    @DisplayName("Запустить обновление справочной информации в каталогах")
    @Description("Проверить, что запустилось обновление справочной информации в каталоге справочник районов")
    void checkLoadDictDataFromEhd() {
        Response response = startUpdateInformationCatalogs("EHD", 61, 200);
        checkThatTheDownloadUpdateOfInformationStarted(
                "Проверить, что запустилось обновление справочной информации в каталоге справочник районов",
                response.getBody().asString());
    }

    @Test
    @Defect({
            "https://itpm.mos.ru/browse/CDP-1532",
            "https://itpm.mos.ru/browse/CDP-1533"
    })
    @Comment(description = "На проде нельзя запускать загрузку. Заведены дефекты на отсутствие правильных ответов от сервера")
    @AllureId("24779")
    @Owner("Soldatov")
    @Layer("api")
    @OnPreprodAndStageAndLcsOnly
    @Tags({@Tag("ehd"), @Tag("stage"), @Tag("preprod"), @Tag("onlyStageAndPreprod"), @Tag("cdp"), @Tag("dicts"),
            @Tag("mdm"), @Tag("positive"), @Tag("platform"), @Tag("miss"), @Tag("defect")})
    @Component("Справочники")
    @DisplayName("Запустить загрузку/обновление справочника из внешнего EHD")
    @Description("Проверить, что запустилась загрузка/обновление справочника из внешнего ЕХД")
    void checkLoadUpdatingDictFromExternalEhd() {
        Response response = startLoadAndUpdateDictFromEhd(61, 200);
        checkThatTheDownloadUpdateOfInformationStarted("Проверить, что запустилась загрузка/обновлений справочника из внешнего EHD",
                response.getBody().asString());
    }

    @Test
    @Defect({
            "https://itpm.mos.ru/browse/CDP-1532",
            "https://itpm.mos.ru/browse/CDP-1533"
    })
    @Comment(description = "На проде нельзя запускать загрузку. Заведены дефекты на отсутствие правильных ответов от сервера")
    @AllureId("24781")
    @Owner("Soldatov")
    @Layer("api")
    @OnPreprodAndStageAndLcsOnly
    @Tags({@Tag("ehd"), @Tag("stage"), @Tag("preprod"), @Tag("onlyStageAndPreprod"), @Tag("cdp"), @Tag("dicts"),
            @Tag("mdm"), @Tag("positive"), @Tag("platform"), @Tag("miss"), @Tag("defect")})
    @Component("Справочники")
    @DisplayName("Запустить загрузку/обновление информации обо всех справочниках и каталогах ЕХД")
    @Description("Проверить, что запустилась загрузка/обновление информации обо всех справочниках и каталогах ЕХД")
    void checkLoadUpdatingCatalogAndDictFromEhd() {
        Response response = startLoadAndUpdateInformationDictAndCatalogEhd(200);
        checkThatTheDownloadUpdateOfInformationStarted("Проверить, что запустилась загрузка/обновление информации " +
                        "обо всех справочниках и каталогах ЕХД",
                response.getBody().asString());
    }

    @Test
    @Defect({
            "https://itpm.mos.ru/browse/CDP-1532",
            "https://itpm.mos.ru/browse/CDP-1533"
    })
    @Comment(description = "На проде нельзя запускать загрузку. Заведены дефекты на отсутствие правильных ответов от сервера")
    @AllureId("24776")
    @Owner("Soldatov")
    @Layer("api")
    @OnPreprodAndStageAndLcsOnly
    @Tags({@Tag("ehd"), @Tag("stage"), @Tag("preprod"), @Tag("onlyStageAndPreprod"), @Tag("cdp"), @Tag("dicts"),
            @Tag("mdm"), @Tag("positive"), @Tag("platform"), @Tag("miss"), @Tag("defect")})
    @Component("Справочники")
    @DisplayName("Запустить загрузку/обновление каталога из внешнего ЕХД")
    @Description("Проверить, что запустилась загрузка/обновление каталога из внешнего ЕХД")
    void checkLoadUpdatingCatalogFromEhd() {
        Response response = startLoadAndUpdateCatalogFromEhd(61, 200);
        checkThatTheDownloadUpdateOfInformationStarted("Проверить, что запустилась загрузка/обновление информации " +
                        "обо всех справочниках и каталогах ЕХД",
                response.getBody().asString());
    }

    @Test
    @Defect({
            "https://itpm.mos.ru/browse/CDP-1532",
            "https://itpm.mos.ru/browse/CDP-1533"
    })
    @Comment(description = "На проде нельзя запускать загрузку. Заведены дефекты на отсутствие правильных ответов от сервера")
    @AllureId("24777")
    @Owner("Soldatov")
    @Layer("api")
    @OnPreprodAndStageAndLcsOnly
    @Tags({@Tag("ehd"), @Tag("stage"), @Tag("preprod"), @Tag("onlyStageAndPreprod"), @Tag("cdp"), @Tag("dicts"),
            @Tag("mdm"), @Tag("positive"), @Tag("platform"), @Tag("miss"), @Tag("defect")})
    @Component("Справочники")
    @DisplayName("Запустить загрузку/обновление каталога из внешнего ЕХД по коду источника")
    @Description("Проверить, что запустилась загрузка/обновление каталога из внешнего ЕХД по коду источника")
    void checkLoadUpdatingCatalogFromExternalEhd() {
        Response response = startLoadAndUpdateCatalogFromExternalEhd("EHD", 61, 200);
        checkThatTheDownloadUpdateOfInformationStarted("Проверить, что запустилась загрузка/обновление каталога " +
                        "из внешнего ЕХД по коду источника",
                response.getBody().asString());
    }

    @Test
    @Defect({
            "https://itpm.mos.ru/browse/CDP-1532",
            "https://itpm.mos.ru/browse/CDP-1533"
    })
    @Comment(description = "На проде нельзя запускать загрузку. Заведены дефекты на отсутствие правильных ответов от сервера")
    @AllureId("24782")
    @Owner("Soldatov")
    @Layer("api")
    @OnPreprodAndStageAndLcsOnly
    @Tags({@Tag("ehd"), @Tag("stage"), @Tag("preprod"), @Tag("onlyStageAndPreprod"), @Tag("cdp"), @Tag("dicts"),
            @Tag("mdm"), @Tag("positive"), @Tag("platform"), @Tag("miss"), @Tag("defect")})
    @Component("Справочники")
    @DisplayName("Запустить загрузку спецификации каталога ЕХД")
    @Description("Проверить, что запустилась загрузка спецификации каталога ЕХД")
    void checkDownloadingUpdatingSpecificationCatalogEhd() {
        Response response = startDownloadingUpdatingSpecificationCatalogEhd(61, 200);
        checkThatTheDownloadUpdateOfInformationStarted("Проверить, что запустилась загрузка спецификации каталога ЕХД",
                response.getBody().asString());
    }

    @Test
    @Defect({
            "https://itpm.mos.ru/browse/CDP-1532",
            "https://itpm.mos.ru/browse/CDP-1533"
    })
    @Comment(description = "На проде нельзя запускать загрузку, Заведены дефекты мы не знаем правильный ответ от сервера")
    @AllureId("24805")
    @Owner("Soldatov")
    @Layer("api")
    @OnPreprodAndStageAndLcsOnly
    @Tags({@Tag("ehd"), @Tag("stage"), @Tag("preprod"), @Tag("onlyStageAndPreprod"), @Tag("cdp"), @Tag("dicts"),
            @Tag("mdm"), @Tag("positive"), @Tag("platform"), @Tag("miss"), @Tag("defect")})
    @Component("Справочники")
    @DisplayName("Запустить загрузку/обновление спецификации каталога ЕХД")
    @Description("Проверить, что запустилась загрузка/обновление спецификации каталога ЕХД")
    void checkDownloadingUpdatingSpecificationSpecsCatalogEhd() {
        Response response = startLoadAndUpdateCatalogFromExternalEhd("EHD", 61, 200);
        checkThatTheDownloadUpdateOfInformationStarted("Проверить, что запустилась загрузка/обновление спецификации каталога ЕХД",
                response.getBody().asString());
    }

    @Test
    @Defect("https://itpm.mos.ru/browse/CDP-2328")
    @AllureId("24722")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("ehd"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("dicts"),
            @Tag("mdm"), @Tag("positive"), @Tag("platform")})
    @Component("Справочники")
    @DisplayName("Обновить данные документа заданного типа \"CATALOGSPEC\" через JSON Patch (частичное) Patch в catalogs")
    @Description("Проверить, что обновляются данные документа заданного типа \"CATALOGSPEC\" со значением 20 с JSON Patch (частичное) через Patch")
    void updateDocumentDataOfAGivenTypeViaJsonPatchPartialPatchCatalogs() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("CATALOGS_CRUD_PATCH_ID_RESPONSE_20"));
        Response response = updateDocumentDataOfAGivenTypeViaJsonPatchPartialPatch20("CATALOGSPEC", "0bcf77b0-53da-41c1-afe0-e2ac343ff8e1", SC_OK);
        checkThatTheDocumentDataWithValue20PartialIsUpdated(expectedResponse, response);
        String expectedResponses = readStringFromFile(getDocumentValue("CATALOGS_CRUD_PATCH_ID_RESPONSE_15"));
        Response responses = updateDocumentDataOfAGivenTypeViaJsonPatchPartialPatch15("CATALOGSPEC", "0bcf77b0-53da-41c1-afe0-e2ac343ff8e1", SC_OK);
        checkThatTheDocumentDataWithValue15PartialIsUpdated(expectedResponses, responses);
    }

    @Test
    @AllureId("24800")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("ehd"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("dicts"),
            @Tag("mdm"), @Tag("positive"), @Tag("platform")})
    @Component("Справочники")
    @DisplayName("Получить xsd-схему по имени схемы \"publish\"")
    @Description("Проверить, что получаем xsd-схему по имени схемы \"publish\"")
    void getXsdSchemaBySchemaNamePublish() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("CATALOGS_SCHEMA_BYXSD_RESPONSE"));
        Response responses = CatalogSteps.getXsdSchemaBySchemaNamePublish("publish", SC_OK);
        checkXmlEquality("Проверить, что получаем xsd-схему по имени схемы \"publish\"", expectedResponse, responses);
    }

    @Test
    @AllureId("24798")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("ehd"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("dicts"),
            @Tag("mdm"), @Tag("positive"), @Tag("platform")})
    @Component("Справочники")
    @DisplayName("Получить xsd-схему по типу документа \"CATALOG\"")
    @Description("Проверить, что получаем xsd-схему по типу документа \"CATALOG\"")
    void getXsdSchemaForDocumentTypeCatalog() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("CATALOGS_SCHEMA_BY_DOCTYPE_RESPONSE"));
        Response responses = CatalogSteps.getXsdSchemaForDocumentTypeCatalog("CATALOG", SC_OK);
        checkXmlEquality("Проверить, что получаем xsd-схему по типу документа \"CATALOG\"", expectedResponse, responses);
    }

    @Test
    @Defect("https://itpm.mos.ru/browse/CDP-2147, Баг с разным ответом от сервера")
    @AllureId("24862")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("ehd"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("dicts"), @Tag("mdm"), @Tag("positive"),
            @Tag("platform"), @Tag("defect")})
    @Component("Справочники")
    @DisplayName("Структура JSON по типу документа \"PUBLISH\"")
    @Description("Проверить структуру JSON-ответа для документа типа \"PUBLISH\"")
    void getOrGenerateJsonExampleByDocumentTypePublish() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("CATALOGS_SCHEMA_SAMPLE_BY_DOCTYPE_RESPONSE"));
        Response responses = CatalogSteps.getOrGenerateJsonExampleByDocumentTypePublish("PUBLISH", SC_OK);
        checkJsonEquality("Проверить, что в ответе получаем данные по типу документа" +
                " \"PUBLISH\"", expectedResponse, responses);
    }

    @Test
    @AllureId("24771")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("ehd"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("dicts"),
            @Tag("mdm"), @Tag("positive"), @Tag("platform")})
    @Component("Справочники")
    @DisplayName("Поиск документов заданного типа \"DICTIONARY\"")
    @Description("Получить поиск документов заданного типа \"DICTIONARY\"")
    void searchForDocumentsOfTheGivenTypeDictionaryByJsonNodes() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("CATALOGS_CRUD_FIND_RESPONSE"));
        Response responses = CatalogSteps.searchForDocumentsOfTheGivenTypeDictionaryByJsonNodes("DICTIONARY", SC_OK);
        checkJsonEquality("Получить поиск документов заданного типа \"DICTIONARY\"",
                expectedResponse, responses);
    }

    @Test
    @AllureId("24772")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("ehd"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("dicts"),
            @Tag("mdm"), @Tag("positive"), @Tag("platform")})
    @Component("Справочники")
    @DisplayName("Поиск идентификаторов документов заданного типа \"DICTIONARY\"")
    @Description("Получить поиск идентификаторов документов заданного типа \"DICTIONARY\"")
    void searchForDocumentIdentifiersOfTheGivenTypeDictionaryByJsonNodes() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("CATALOGS_CRUD_FIND_IDS_RESPONSE"));
        Response response = CatalogSteps.searchForDocumentIdentifiersOfTheGivenTypeDictionaryByJsonNodes("DICTIONARY", SC_OK);
        checkJsonEquality("Получить поиск идентификаторов документов заданного типа \"DICTIONARY\"",
                expectedResponse, response);
    }

    @Test
    @AllureId("24723")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("ehd"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("dicts"),
            @Tag("mdm"), @Tag("positive"), @Tag("platform")})
    @Component("Справочники")
    @DisplayName("Обновить документ заданного типа \"DICTIONARY\" (полное)")
    @Description("Проверить, что обновляется документ заданного типа \"DICTIONARY\" (полное)")
    void updateDocumentOfSpecifiedTypeDictionaryFull() throws IOException {
        String documentId = getDocumentValue("CATALOGS_CRUD_UPDATE_ID");
        updateDocumentAndCheck(documentId, 61, "Справочник районов", 146, "EHD",
                "CATALOGS_CRUD_UPDATE_RESPONSE",
                "Проверить, что обновляется документ заданного типа \"DICTIONARY\" (полное)"
        );
        updateDocumentAndCheck(documentId, 611, "Справочник районов!", 1461, "EHD!",
                "CATALOGS_CRUD_UPDATE_RESPONSE_RENAME",
                "Проверить, что обновляется документ заданного типа \"DICTIONARY\" (полное) с изменёнными" +
                        " параметрами code, name, total, sourceId"
        );
    }

    @Test
    @AllureId("24774")
    @Owner("Kozlov")
    @Layer("api")
    @Tags({@Tag("ehd"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("dicts"),
            @Tag("mdm"), @Tag("positive"), @Tag("platform")})
    @Component("Справочники")
    @DisplayName("Получить описание всех типов документов модуля \"CATALOGS\"")
    @Description("Проверить получение описания типов документов \"CATALOG\",\"SOURCE\",\"DICTIONARY\",\"PUBLISH\",\"CATALOGSPEC\" модуля \"CATALOGS\"")
    void getDescriptionAllTypesOfDocumentsCatalogs() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("CATALOGS_DOCUMENT_TYPES_ALL_RESPONSE"));
        Response response = CatalogSteps.getDescriptionAllTypesOfDocumentsCatalogs(SC_OK);
        checkJsonEquality("Проверить получение описания всех типов документов \"CATALOG\",\"SOURCE\",\"DICTIONARY\",\"PUBLISH\",\"CATALOGSPEC\" модуля  \"CATALOGS\"",
                expectedResponse, response);
    }

    @Test
    @AllureId("24773")
    @Owner("Kozlov")
    @Layer("api")
    @Tags({@Tag("ehd"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("dicts"),
            @Tag("mdm"), @Tag("positive"), @Tag("platform")})
    @Component("Справочники")
    @DisplayName("Получить описание типа документа \"CATALOGSPEC\" по модулю \"CATALOGS\"")
    @Description("Проверить получение описания типа документа \"CATALOGSPEC\" по модулю \"CATALOGS\"")
    void getDescriptionOfDocumentTypeCatalogspec() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("CATALOGS_DOCUMENT_TYPES_CATALOGSPEC_RESPONSE"));
        Response response = CatalogSteps.getDescriptionOfDocumentTypeCatalogspec(SC_OK);
        checkJsonEquality("Проверить получение описания типа документа \"CATALOGSPEC\" по модулю \"CATALOGS\"",
                expectedResponse, response);
    }

    private CatalogAttributs createCatalogAttributs(String documentId, int code, String name, int total, String sourceId) {
        CatalogDictionary catalogDictionary = new CatalogDictionary()
                .setId(documentId)
                .setCode(code)
                .setName(name)
                .setTotal(total)
                .setSourceId(sourceId);
        return new CatalogAttributs()
                .setId(documentId)
                .setDictionary(catalogDictionary);
    }


    private void updateDocumentAndCheck(String documentId, int code, String name, int total, String sourceId, String responseFileKey, String checkMessage) throws IOException {
        CatalogAttributs catalogAttributs = createCatalogAttributs(documentId, code, name, total, sourceId);
        performUpdateAndCheck(catalogAttributs, responseFileKey, checkMessage);
    }


    private void performUpdateAndCheck(CatalogAttributs catalogAttributs, String responseFileKey, String checkMessage) throws IOException {
        CatalogAttributs response = CatalogSteps.updateDocumentOfSpecifiedTypeDictionaryFull(
                catalogAttributs, "DICTIONARY", catalogAttributs.getId(), SC_OK);

        String expectedResponse = readStringFromFile(getDocumentValue(responseFileKey));
        checkJsonEquality(checkMessage, expectedResponse, response);
    }

    @Test
    @AllureId("24150")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("ehd"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("dicts"),
            @Tag("mdm"), @Tag("positive"), @Tag("platform")})
    @Component("Справочники")
    @DisplayName("Получить справочник по его коду и источнику данных")
    @Description("Проверить, что получаем справочник по его коду и источнику данных")
    void getInformationAboutDirectoryByItsCodeAndDataSource() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("CATALOGS_DICT_RESPONSE"));
        Response response = CatalogSteps.getInformationAboutDirectoryByItsCodeAndDataSource("1961", "EHD", SC_OK);
        checkJsonEquality("Проверить, что получаем справочник по его коду и источнику данных",
                expectedResponse, response);
    }

    @Test
    @AllureId("24694")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("ehd"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("dicts"),
            @Tag("mdm"), @Tag("positive"), @Tag("platform")})
    @Component("Справочники")
    @DisplayName("Получить справочник с загруженными данными по его коду и источнику данных")
    @Description("Проверить, что получаем справочник с загруженными данными по его коду и источнику данных")
    void getInformationAboutLoadedDataInTheDirectoryByItsCodeAndDataSource() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("CATALOGS_DICT_ENTRIES_RESPONSE"));
        Response response = CatalogSteps.getInformationAboutLoadedDataInTheDirectoryByItsCodeAndDataSource("111", "EHD", SC_OK);
        checkJsonEquality("Проверить, что получаем справочник с загруженными данными по его коду и источнику данных",
                expectedResponse, response);
    }

    @Test
    @AllureId("24650")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("ehd"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("dicts"),
            @Tag("mdm"), @Tag("positive"), @Tag("platform")})
    @Component("Справочники")
    @DisplayName("Получить информацию обо всех непустых каталогах")
    @Description("Проверить, что получаем информацию обо всех непустых каталогах")
    void getInformationAboutAllNonEmptyDirectories() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("CATALOGS_NOEMPTY_RESPONSE"));
        Response response = CatalogSteps.getInformationAboutAllNonEmptyDirectories(SC_OK);
        checkJsonBlockEquality("Проверить, что получаем информацию обо всех непустых каталогах",
                expectedResponse,
                response,
                "id",
                getDocumentValue("CATALOGS_NOEMPTY_ID"));
    }

    @Test
    @AllureId("24651")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("ehd"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("dicts"),
            @Tag("mdm"), @Tag("positive"), @Tag("platform")})
    @Component("Справочники")
    @DisplayName("Получить информацию о непустых каталогах по коду источника")
    @Description("Проверить, что получаем информацию обо всех непустых каталогах по коду источника")
    void getInformationAboutNonEmptyDirectoriesBySourceCode() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("CATALOGS_NOEMPTY_EHD_RESPONSE"));
        Response response = CatalogSteps.getInformationAboutNonEmptyDirectoriesBySourceCode("EHD", SC_OK);
        checkJsonBlockEquality("Проверить, что получаем информацию обо всех непустых каталогах по коду источника",
                expectedResponse,
                response,
                "id",
                getDocumentValue("CATALOGS_NOEMPTY_EHD_ID"));
    }

    @Test
    @AllureId("24693")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("ehd"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("dicts"),
            @Tag("mdm"), @Tag("positive"), @Tag("platform")})
    @Component("Справочники")
    @DisplayName("Получить информацию о загруженных данных в справочник по dictId")
    @Description("Проверить, что получаем информацию о загруженных данных в справочник по dictId")
    void getInformationAboutLoadedDataInTheDirectoryByDictId() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("CATALOGS_DICT_ENTRIES_DICT_ID_RESPONSE"));
        Response response = CatalogSteps.getInformationAboutLoadedDataInTheDirectoryByDictId("002ebfe0-02cb-4c5e-9a29-4c5e63e49d46", SC_OK);
        checkJsonBlockEquality("Проверить, что получаем информацию о загруженных данных в справочник по dictId",
                expectedResponse,
                response,
                "id",
                getDocumentValue("CATALOGS_DICT_ENTRIES_DICT_ID"));
    }

    @Test
    @AllureId("24692")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("ehd"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("dicts"),
            @Tag("mdm"), @Tag("positive"), @Tag("platform")})
    @Component("Справочники")
    @DisplayName("Получить информацию обо всех справочниках")
    @Description("Проверить, что получаем информацию обо всех справочниках")
    void getInformationAboutAllDirectories() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("CATALOGS_DICT_ALL_RESPONSE"));
        Response response = CatalogSteps.getInformationAboutAllDirectories(SC_OK);
        checkJsonBlockEquality("Проверить, что получаем информацию обо всех справочниках",
                expectedResponse,
                response,
                "id",
                getDocumentValue("CATALOGS_DICT_ALL_ID"));
    }

    @Test
    @AllureId("24652")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("ehd"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("dicts"),
            @Tag("mdm"), @Tag("positive"), @Tag("platform")})
    @Component("Справочники")
    @DisplayName("Получить информацию о спецификации атрибутов каталога по его коду и источнику данных")
    @Description("Проверить, что получаем информацию о спецификации атрибутов каталога по его коду \"4235\"" +
            " и источнику данных \"EHD\"")
    void getInformationAboutTheSpecificationOfAttributesOfDirectory() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("CATALOGS_SPECS_RESPONSE"));
        Response response = CatalogSteps.getInformationAboutTheSpecificationOfAttributesOfDirectory(getDocumentValue("CATALOGS_SPECS_ID"), "EHD", SC_OK);
        checkJsonBlockEquality("Проверить, что получаем информацию о спецификации атрибутов каталога по его коду" +
                        " \"4235\" и источнику данных \"EHD\"",
                expectedResponse,
                response,
                "id",
                getDocumentValue("CATALOGS_SPEC_ID"));
    }

    @Test
    @AllureId("24649")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("ehd"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("dicts"),
            @Tag("mdm"), @Tag("positive"), @Tag("platform")})
    @Component("Справочники")
    @DisplayName("Получить информацию обо всех каталогах")
    @Description("Проверить, что получаем информацию обо всех каталогах")
    void getInformationAboutAllCatalogs() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("CATALOGS_ALL_ID"));
        Response response = CatalogSteps.getInformationAboutAllCatalogs(SC_OK);
        checkJsonBlockEquality("Проверить, что получаем информацию обо всех каталогах",
                expectedResponse,
                response,
                "id",
                "00000b75-cca5-48b6-8bf8-584267b126a9");
    }

    @Test
    @AllureId("24801")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("ehd"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("dicts"),
            @Tag("mdm"), @Tag("positive"), @Tag("platform")})
    @Component("Справочники")
    @DisplayName("Получить описание xsd-схемы в json-формате по типу документа")
    @Description("Проверить, что получаем описание xsd-схемы в json-формате по типу документа")
    void getXsdSchemaDescriptionInJsonFormatByDocumentType() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("CATALOGS_SCHEMA_JSON_REPRESENTATION_RESPONSE"));
        Response response = CatalogSteps.getXsdSchemaDescriptionInJsonFormatByDocumentType("PUBLISH", SC_OK);
        checkJsonEquality("Проверить, что получаем описание xsd-схемы в json-формате по типу документа",
                expectedResponse, response);
    }

    @Test
    @Defect("https://itpm.mos.ru/browse/CDP-2141")
    @AllureId("24802")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("ehd"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("dicts"),
            @Tag("mdm"), @Tag("positive"), @Tag("platform"), @Tag("defect")})
    @Component("Справочники")
    @DisplayName("Получить json-пример по имени схемы")
    @Description("Проверить, что получаем json-пример по имени схемы")
    void getJsonExampleBySchemaName() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("CATALOGS_SCHEMA_BY_XSD_RESPONSE"));
        Response response = CatalogSteps.getJsonExampleBySchemaName("publish", SC_OK);
        checkJsonEquality("Проверить, что получаем json-пример по имени схемы",
                expectedResponse, response);
    }

    @Test
    @AllureId("24674")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("ehd"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("dicts"),
            @Tag("mdm"), @Tag("positive"), @Tag("platform")})
    @Component("Справочники")
    @DisplayName("Получить данные процесса публикации и результата публикации по ид")
    @Description("Проверить, что получаем данные процесса публикации и результата публикации по ид")
    void getPublishingProcessAndPublishingResultDataById() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("CATALOGS_DATA_BUFF_ID_RESPONSE"));
        Response response = CatalogSteps.getPublishingProcessAndPublishingResultDataById(getDocumentValue("CATALOGS_DATA_BUFF_ID"), SC_OK);
        checkJsonEquality("Проверить, что получаем данные процесса публикации и результата публикации по ид",
                expectedResponse,
                response);
    }

    @Test
    @AllureId("24764")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("ehd"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("dicts"),
            @Tag("mdm"), @Tag("positive"), @Tag("platform")})
    @Component("Справочники")
    @DisplayName("Получить записи лога документа/виртуальной сущности определенного типа в catalogs")
    @Description("Проверить, что получаем записи лога документа/виртуальной сущности определенного типа в catalogs")
    void getLogEntriesOfDocumentVirtualEntityOfCertainTypeInCatalogs() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("CATALOGS_LOG_DOC_ID_RESPONSE"));
        Response response = CatalogSteps.getLogEntriesOfDocumentVirtualEntityOfCertainTypeInCatalogs("CATALOGSPEC",
                getDocumentValue("CATALOGS_LOG_DOC_ID"), "ASC", SC_OK);
        checkJsonBlockEquality("Проверить, что получаем записи лога документа/виртуальной сущности определенного" +
                        " типа в catalogs",
                expectedResponse,
                response,
                "id",
        getDocumentValue("CATALOGS_LOG_DOCS_ID"));
    }

    @Test
    @AllureId("24765")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("ehd"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("dicts"),
            @Tag("mdm"), @Tag("positive"), @Tag("platform")})
    @Component("Справочники")
    @DisplayName("Получить записи лога документа и виртуальных сущностей с тем же идентификатором в catalogs")
    @Description("Проверить, что получаем записи лога документа и виртуальных сущностей с тем же идентификатором в catalogs")
    void getLogEntriesOfDocumentAndVirtualEntitiesWithTheSameIdInCatalogs() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("CATALOGS_LOG_DOC_ID_RESPONSE"));
        Response response = CatalogSteps.getLogEntriesOfDocumentAndVirtualEntitiesWithTheSameIdInCatalogs
                (getDocumentValue("CATALOGS_LOG_DOC_ID"), "ASC", SC_OK);
        checkJsonBlockEquality("Проверить, что получаем записи лога документа и виртуальных сущностей с тем же" +
                        " идентификатором в catalogs",
                expectedResponse,
                response,
                "id",
                getDocumentValue("CATALOGS_LOG_DOCS_ID"));
    }

    @Test
    @AllureId("24769")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("ehd"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("dicts"),
            @Tag("mdm"), @Tag("positive"), @Tag("platform")})
    @Component("Справочники")
    @DisplayName("Получить документы заданного типа \"CATALOG\" по массиву идентификаторов")
    @Description("Проверить, что получаем документы заданного типа \"CATALOG\" по массиву идентификаторов")
    void getReadTheDocumentsInTheBackTypeCatalogByMassiveIdentifiers() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("CATALOGS_CRUD_FETCH_RESPONSE"));
        Response response = CatalogSteps.getReadTheDocumentsInTheBackTypeCatalogByMassiveIdentifiers("CATALOG", SC_OK);
        checkJsonEquality("Проверить, что получаем документы заданного типа \"CATALOG\" по массиву идентификаторов",
                expectedResponse, response);
    }

    @Test
    @AllureId("24770")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("ehd"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("dicts"),
            @Tag("mdm"), @Tag("positive"), @Tag("platform")})
    @Component("Справочники")
    @DisplayName("Получить документ заданного типа \"CATALOG\" по идентификатору")
    @Description("Проверить, что получаем документ заданного типа \"CATALOG\" по идентификатору")
    void getDocumentOfTheSpecifiedTypeCatalogByIdentifier() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("CATALOGS_CRUD_FETCH_ID_RESPONSE"));
        Response response = CatalogSteps.getDocumentOfTheSpecifiedTypeCatalogByIdentifier("CATALOG",
                getDocumentValue("CATALOGS_CRUD_FETCH_ID"), SC_OK);
        checkJsonEquality("Проверить, что получаем документ заданного типа \"CATALOG\" по идентификатору",
                expectedResponse, response);
    }

    @Test
    @AllureId("24675")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("ehd"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("dicts"),
            @Tag("mdm"), @Tag("positive"), @Tag("platform")})
    @Component("Справочники")
    @DisplayName("Получить данные процессов публикации и результатов публикации каталога по его коду и источнику данных")
    @Description("Проверить, что получаем данные процессов публикации и результатов публикации каталога по его коду и источнику данных")
    void getDataOnPublishingProcessesAndPublishingResultsOfCatalogByItsCodeAndDataSource() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("CATALOGS_DATA_BUFF_PUBLISH_RESPONSE"));
        Response response = CatalogSteps.getDataOnPublishingProcessesAndPublishingResultsOfCatalogByItsCodeAndDataSource(getDocumentValue
                ("CATALOGS_DATA_BUFF_PUBLISH_CODE"), "0", "16", getDocumentValue
                ("CATALOGS_DATA_BUFF_PUBLISH_SOURCE_CODE"), SC_OK);
        checkJsonBlockEquality("Проверить, что получаем данные процессов публикации и результатов публикации" +
                        " каталога по его коду и источнику данных",
                expectedResponse,
                response,
                "processId",
                getDocumentValue("CATALOGS_DATA_BUFF_PUBLISH_ID"));
    }

    @Test
    @AllureId("24687")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("ehd"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("dicts"), @Tag("mdm"),
            @Tag("positive"), @Tag("platform")})
    @DisplayName("Получить данные справочника по его коду и источнику данных")
    @Description("Проверить, что получаем данные справочника по его коду и источнику данных")
    void getDirectoryDataByItsCodeAndDataSource() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("CATALOGS_DATA_DICT_RESPONSE"));
        Response response = CatalogSteps.getDirectoryDataByItsCodeAndDataSource("989", "0", "16", "EHD", SC_OK);
        checkJsonEquality("Проверить, что получаем данные справочника по его коду и источнику данных",
                expectedResponse, response);
    }

    @Test
    @Defect("https://itpm.mos.ru/browse/CDP-2142")
    @AllureId("24671")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("ehd"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("dicts"), @Tag("mdm"),
            @Tag("positive"), @Tag("platform"), @Tag("defect")})
    @DisplayName("Получить данные временного каталога по его коду и источнику данных, отфильтрованных по статусам публикации")
    @Description("Проверить, что получаем данные временного каталога по его коду и источнику данных, отфильтрованных по статусам публикации")
    void getTemporaryDirectoryDataByItsCodeAndDataSourceFilteredByPublicationStatuses() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("CATALOGS_DATA_BUFF_CATALOG_RESPONSE"));
        Response response = CatalogSteps.getTemporaryDirectoryDataByItsCodeAndDataSourceFilteredByPublicationStatuses
                (getDocumentValue("CATALOGS_DATA_BUFF_PUBLISH_CODE"), "0", "16", getDocumentValue
                        ("CATALOGS_DATA_BUFF_PUBLISH_SOURCE_CODE"), "TRUE", SC_OK);
        checkJsonEquality("Проверить, что получаем данные временного каталога по его коду и источнику данных," +
                " отфильтрованных по статусам публикации", expectedResponse, response);
    }

    @Test
    @AllureId("24768")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("ehd"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("dicts"), @Tag("mdm"),
            @Tag("positive"), @Tag("platform")})
    @DisplayName("Получить общее количество количество документов заданного типа \"PUBLISH\"")
    @Description("Проверить, что получаем общее количество количество документов заданного типа \"PUBLISH\" на текущий день")
    void getTheNumberOfDocumentsOfTheSpecifiedTypePublish() {
        Response response = CatalogSteps.getTheNumberOfDocumentsOfTheSpecifiedTypePublish("PUBLISH", SC_OK);
        CatalogSteps.verifyThatWeReceiveTheNumberOfDocumentsOfTheSpecifiedTypePublish(response);

    }

    @Test
    @Defect("https://itpm.mos.ru/browse/CDP-2143")
    @AllureId("24146")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("ehd"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("dicts"), @Tag("mdm"),
            @Tag("positive"), @Tag("platform"), @Tag("defect")})
    @DisplayName("Получить данные временного каталога по ид документа публикации и статусам публикации")
    @Description("Проверить, что получаем данные временного каталога по ид документа публикации и статусам публикации")
    void getTemporaryCatalogDataByPublicationDocumentIdAndPublicationStatus() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("CATALOGS_DATA_BUFF_CATALOG_PUBLISH_DOC_ID_RESPONSE"));
        Response response = CatalogSteps.getTemporaryCatalogDataByPublicationDocumentIdAndPublicationStatus(getDocumentValue
                ("CATALOGS_DATA_BUFF_CATALOG_PUBLISH_DOC_ID"), "TRUE", SC_OK);
        checkJsonBlockEqualityAttributes("Проверить, что получаем данные временного каталога по ид документа публикации и" +
                        " статусам публикации",
                expectedResponse,
                response,
                "id",
                getDocumentValue("CATALOGS_DATA_BUFF_CATALOG_ID"));
    }

    @Test
    @Defect("https://itpm.mos.ru/browse/CDP-2038")
    @AllureId("24151")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("ehd"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("dicts"), @Tag("mdm"),
            @Tag("positive"), @Tag("platform"), @Tag("defect")})
    @DisplayName("Получить геометрию документа \"catalogEntryId\"")
    @Description("Проверить, что получаем геометрию документа \"catalogEntryId\"")
    void getGeometriesByDocument() {
        CatalogSteps.getGeometriesByDocument("fa35e57e-e2b1-4daa-8f50-57f8ab38efe8", 200);
    }

    @Test
    @AllureId("24767")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("ehd"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("dicts"), @Tag("mdm"),
            @Tag("positive"), @Tag("platform")})
    @DisplayName("Получить полную информацию записи лога документа в catalogs")
    @Description("Проверить, что получаем полную информацию записи лога докумена в catalogs")
    void getFullDetailsOfVirtualEntityDocumentLogEntryInCatalogs() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("CATALOGS_LOG_ROW_ID_RESPONSE"));
        Response response = CatalogSteps.getFullDetailsOfVirtualEntityDocumentLogEntryInCatalogs(getDocumentValue("CATALOGS_LOG_ROW_ID"), SC_OK);
        checkJsonEquality("Проверить, что получаем полную информацию записи лога документа в catalogs",
                expectedResponse, response);

    }

    @Test
    @AllureId("24804")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("ehd"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("dicts"), @Tag("mdm"),
            @Tag("positive"), @Tag("platform")})
    @DisplayName("Получить список кодов источников данных каталога")
    @Description("Проверить, что получаем список кодов источников данных каталога")
    void getListOfSourceCodes() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("CATALOGS_SOURCE_CODES_RESPONSE"));
        Response response = CatalogSteps.getListOfSourceCodes(SC_OK);
        checkJsonEquality("Проверить, что получаем список кодов источников данных каталога",
                expectedResponse, response);
    }

    @Test
    @AllureId("24672")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("ehd"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("dicts"), @Tag("mdm"),
            @Tag("positive"), @Tag("platform")})
    @DisplayName("Получить количество записей временного каталога по его коду и источнику данных, отфильтрованных по статусам публикации")
    @Description("Проверить, что получаем количество записей временного каталога по его коду \"106443\" и источнику данных \"EHD\"," +
            " отфильтрованных по статусам публикации")
    void getTheNumberOfRecordsInTemporaryDirectoryByItsCodeAndDataSourceFilteredByPublicationStatuses() {
        Response response = CatalogSteps.getTheNumberOfRecordsInTemporaryDirectoryByItsCodeAndDataSource
                (getDocumentValue("CATALOGS_DATA_BUFF_CATALOG_CODE"),
                        getDocumentValue("CATALOGS_DATA_BUFF_SOURCE_CODE"), "TRUE", SC_OK);
        CatalogSteps.verifyThatWeGetTheNumberOfRecordsOfTheTemporaryDirectoryByItsCodeAndDataSource(response);
    }

    @Test
    @AllureId("24797")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("ehd"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("dicts"), @Tag("mdm"),
            @Tag("positive"), @Tag("platform")})
    @DisplayName("Получить информацию реестра по процессам публикации данных каталога")
    @Description("Проверить, что получаем информацию реестра по процессам публикации данных каталога")
    void getInformationOnPublishingProcesses() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("CATALOGS_PUBLISH_RESPONSE"));
        Response response = CatalogSteps.getInformationOnPublishingProcesses(getDocumentValue("CATALOGS_PUBLISH_ID"), SC_OK);
        checkJsonEquality("Проверить, что получаем информацию реестра по процессам публикации данных каталога",
                expectedResponse, response);
    }

    @Test
    @Defect("https://itpm.mos.ru/browse/CDP-2094")
    @AllureId("24794")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("ehd"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("dicts"), @Tag("mdm"),
            @Tag("positive"), @Tag("platform"), @Tag("defect")})
    @DisplayName("Получить информацию о статусе публикации в ОДОПМ")
    @Description("Проверить, что получаем информацию о статусе публикации в ОДОПМ")
    void getInformationAboutThePublicationStatusInOdpms() {
        CatalogSteps.getInformationAboutThePublicationStatusInOdpms(getDocumentValue("CATALOGS_DATA_BUFF_CATALOG_CODE"),
                getDocumentValue("CATALOGS_DATA_BUFF_SOURCE_CODE"), "1", SC_NOT_FOUND);
    }

    @Test
    @Defect("https://itpm.mos.ru/browse/CDP-2112")
    @AllureId("24691")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("ehd"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("dicts"), @Tag("mdm"),
            @Tag("positive"), @Tag("platform"), @Tag("defect")})
    @DisplayName("Получить типизированные данные каталога по ид глобальных идентификаторов объектов")
    @Description("Проверить, что получаем типизированные данные каталога по ид глобальных идентификаторов объектов")
    void getTypedDirectoryDataByGlobalObjectIdentifier() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("CATALOGS_PUBLISH_RESPONSE"));
        Response response = CatalogSteps.getTypedDirectoryDataByGlobalObjectIdentifier("102205", "1103080663", "EHD", SC_OK);
        checkJsonEquality("Проверить, что получаем типизированные данные каталога по ид глобальных" +
                " идентификаторов объектов", expectedResponse, response);
    }

    @Test
    @AllureId("24147")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("ehd"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("dicts"), @Tag("mdm"),
            @Tag("positive"), @Tag("platform")})
    @DisplayName("Получить текущее количество записей каталогов")
    @Description("Проверить, что получаем текущее количество записей каталогов с данными реестров информации")
    void getTheCurrentNumberOfDirectoryEntries() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("CATALOGS_DATA_CATALOG_COUNTS_RESPONSE"));
        Response response = CatalogSteps.getTheCurrentNumberOfDirectoryEntries(SC_OK);
        checkJsonBlockEquality("Проверить, что получаем текущее количество записей каталогов с данными реестров информации",
                expectedResponse,
                response,
                "sourceId",
                getDocumentValue("CATALOGS_DATA_CATALOG_COUNTS_ID"));
    }

    @Test
    @Defect("https://itpm.mos.ru/browse/CDP-2145")
    @AllureId("24676")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("ehd"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("dicts"), @Tag("mdm"),
            @Tag("positive"), @Tag("platform"), @Tag("defect")})
    @DisplayName("Получить типизированные данные каталога по его коду и источнику данных")
    @Description("Проверить, что получаем типизированные данные каталога по его коду \"1001\" и источнику данных \"EHD\"")
    void getTypedDataOfCatalogByItsCodeAndDataSource() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("CATALOGS_DATA_CATALOG_DATA_RESPONSE"));
        Response response = CatalogSteps.getTypedDataOfCatalogByItsCodeAndDataSource(getDocumentValue("CATALOGS_DATA_CATALOG_COUNTS_CATALOG_CODE"),
                "1", "16", getDocumentValue("CATALOGS_DATA_CATALOG_COUNTS_SOURCE_CODE"), SC_OK);
        checkJsonBlockEqualityAttributes("Проверить, что получаем типизированные данные каталога по его коду" +
                        " \"1001\" и источнику данных \"EHD\"",
                expectedResponse,
                response,
                "id",
                getDocumentValue("CATALOGS_DATA_CATALOG_DATA_ID"));
    }

    @Test
    @Defect("https://itpm.mos.ru/browse/CDP-2146")
    @AllureId("24677")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("ehd"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("dicts"), @Tag("mdm"),
            @Tag("positive"), @Tag("platform"), @Tag("defect")})
    @DisplayName("Получить типизированные данные каталога по ид глобальных идентификаторов записей")
    @Description("Проверить, что получаем типизированные данные каталога по ид глобальных идентификаторов записей")
    void getTypedDirectoryDataByGlobalEntryIdentifiers() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("CATALOGS_DATA_CATALOG_DATA_FIND_BY_RESPONSE"));
        Response response = CatalogSteps.getTypedDirectoryDataByGlobalEntryIdentifiers(SC_OK);
        checkJsonEquality("Проверить, что получаем типизированные данные каталога по ид глобальных идентификаторов записей",
                expectedResponse, response);
    }

    @Test
    @AllureId("24789")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("ehd"), @Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("cdp"), @Tag("dicts"), @Tag("mdm"),
            @Tag("positive"), @Tag("platform")})
    @DisplayName("Сохранить статусы и публикации данных каталога в ОДОПМ")
    @Description("Проверить, что сохраняются статусы и публикации данных каталога в ОДОПМ")
    void saveTheStatusesAndPublicationsOfTheCatalogDataInTheOdpms() {
        Response response = CatalogSteps.saveTheStatusesAndPublicationsOfTheCatalogDataInTheOdpms
                (getDocumentValue("CATALOGS_DATA_BUFF_CATALOG_PUBLISH_DOC_ID"), SC_OK);
        CatalogSteps.checkThatTheStatusesAndPublicationsOfTheCatalogDataAreSavedInTheOdpms(response);
    }

    @Test
    @AllureId("24701")
    @OnPreprodAndStageAndLcsOnly
    @Comment(description = "Нельзя создавать документы на проде для catalogs")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("ehd"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("dicts"), @Tag("mdm"),
            @Tag("positive"), @Tag("platform"), @Tag("onPreprodAndStageOnly")})
    @DisplayName("Создать документ заданного типа \"PUBLISH\"")
    @Description("Проверить, что создаётся документ заданного типа \"PUBLISH\"")
    void createDocumentOfTheSpecifiedTypePublish() {
        CatalogsPublishRoot actualDocumentSend = CatalogSteps.createDocumentOfTheSpecifiedTypePublish("PUBLISH", SC_OK);
        CatalogSteps.verifyThatDocumentOfTheSpecifiedTypePublishIsBeingCreated(actualDocumentSend,
                "UGD_EHD", "odopm", "116945");
        String eventId = actualDocumentSend.getId();
        CatalogsPublishRoot documentDelete = CatalogSteps.deleteDocumentOfTheSpecifiedTypePublish(eventId, "PUBLISH", SC_OK);
        CatalogSteps.verifyThatDocumentOfTheSpecifiedTypePublishIsBeingDelete(documentDelete,
                "UGD_EHD", "odopm", "116945");
        ErknmData errorMessage = CatalogSteps.deleteAgainDocumentOfTheSpecifiedTypePublish(eventId, "PUBLISH", SC_NOT_FOUND);
        CatalogSteps.verifyThatTheDocumentWasActuallyDeletedForTheGivenTypePublish(errorMessage, DELETE_DOCUMENT_PUBLISH.content);

    }

    @Test
    @Defect("https://itpm.mos.ru/browse/CDP-2330")
    @AllureId("24673")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("ehd"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("dicts"), @Tag("mdm"),
            @Tag("positive"), @Tag("platform"), @Tag("prod"), @Tag("defect")})
    @DisplayName("Получить данные текущего процесса публикации")
    @Description("Проверить, что получаем данные текущего процесса публикации")
    void getDataFromTheCurrentPublishingProcess() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("CATALOGS_DATA_BUFF_PROCESS_MODEL_RESPONSE"));
        Response response = CatalogSteps.getDataFromTheCurrentPublishingProcess(getDocumentValue("CATALOGS_DATA_BUFF_PROCESS_MODEL_ID"), SC_OK);
        checkJsonEquality("Проверить, что получаем данные текущего процесса публикации",
                expectedResponse, response);
    }

    @Test
    @AllureId("24788")
    @Owner("Gordienko")
    @Layer("api")
    @Tags({@Tag("ehd"), @Tag("stage"), @Tag("preprod"), @Tag("cdp"), @Tag("dicts"), @Tag("mdm"),
            @Tag("positive"), @Tag("platform"), @Tag("prod")})
    @DisplayName("Получить сообщение направляемое в ОДОПМ")
    @Description("Проверить, что получаем сообщение направляемое в ОДОПМ")
    void receiveMessageSentToTheOdpmc() throws IOException {
        String expectedResponse = readStringFromFile(getDocumentValue("CATALOGS_ODOPM_MESSAGE_RESPONSE"));
        Response response = CatalogSteps.receiveMessageSentToTheOdpmc(getDocumentValue("CATALOGS_ODOPM_STATUS_CODE"),
                getDocumentValue("CATALOGS_ODOPM_STATUS_SOURCE_CODE"), getDocumentValue("CATALOGS_ODOPM_ODGECT_ID"), SC_OK);
        String actualBody = response.getBody().asString();
        String actualId = actualBody.substring(actualBody.indexOf("<id>") + 4, actualBody.indexOf("</id>"));
        expectedResponse = expectedResponse.replace("PLACEHOLDER", actualId);
        checkXmlEquality("Проверить, что получаем сообщение направляемое в ОДОПМ",
                expectedResponse, response);
    }
}





