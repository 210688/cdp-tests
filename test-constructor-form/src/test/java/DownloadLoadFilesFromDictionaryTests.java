import api.steps.constructorForm2.FormRegistry;
import api.steps.constructorForm2.PivotInstanceSteps;
import api.steps.constructorForm2.filestorage.FileUploadResultAssertions;
import helpers.junit.annotations.Component;
import helpers.junit.annotations.DeleteObjectFromCreate;
import helpers.junit.annotations.cdp_2.ServiceUser;
import helpers.junit.annotations.cdp_2.UseTestFiles;
import io.qameta.allure.*;
import io.restassured.response.Response;
import models.builders.CellPayloadBuilder;
import models.constructorForm.FileUploadResult;
import models.constructorForm.FormSetupResult;
import models.constructorForm.TestElementData;
import models.dictionary.CellPayload;
import models.dictionary.DictionaryModel;
import models.dictionary.FileStructura.PivotInstanceDataDto;
import models.dictionary.FileUploadDto;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;
import utils.FileDownloadManager;

import java.io.File;
import java.util.List;

import static api.steps.constructorForm2.PivotInstanceSteps.getPivotInstanceId;
import static api.steps.constructorForm2.dictionary.DictionarySteps.addElement;
import static helpers.constructorForm.ModelHelper.*;
import static helpers.constructorForm.ObjectType.DICTIONARY;
import static helpers.filestore.FileStoreHelper.clearTempDirectory;
import static java.lang.System.getProperty;
import static java.nio.file.Paths.get;
import static steps.ConstructorFormSteps.*;
import static steps.DynamicFileValidator.validateFileUploadResponse;
import static steps.FileStorageValidator.loadFileInDictionaryCell;
import static steps.FileStorageValidator.validateUploadResponse;
import static utils.RandomUtils.createNewRandomFile;
import static utils.RandomUtils.generateUniqueFileNameForAutotest;
import static utils.constructorFormUtils.AttributeFixtures.file;

@UseTestFiles
@DeleteObjectFromCreate
@ServiceUser
public class DownloadLoadFilesFromDictionaryTests {

    private static final String TEMP_PATH = get(getProperty("user.dir"), "test-base", "filesForTemp").toString();
    private final String NEW_FILE_RANDOM_TXT = generateUniqueFileNameForAutotest();
    private final String NEW_FILE_RANDOM_XML = generateUniqueFileNameForAutotest();
    private static final int EXPECTED_FILE_SIZE = 12408;
    List<TestElementData> testData = List.of(new TestElementData(1, "Тестовый элемент", 1));

    @Test
    @AllureId("21555")
    @Epic("SMART")
    @Feature("LCS")
    @Story("Изменения справочника")
    @Component("Загрузка файла в справочник")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Загрузить и скачать тестовый файл с расширением .txt из справочника")
    @Description("Проверить, что можно загрузить и скачать файл с расширением .txt из справочника")
    void createAndAddFileToCellDictionary(FormRegistry formRegistry) {
        File file = createNewRandomFile(TEMP_PATH, NEW_FILE_RANDOM_TXT, EXPECTED_FILE_SIZE, "txt");
        String expectedPattern = "autotest_[a-f0-9]{4}_\\d{8}_\\d{6}\\.txt";

        FormSetupResult result = setupTestDictionaryWithoutCleanup(
                DICTIONARY,
                testData,
                DEFAULT_ATTRIBUTES,
                file());
        int dictionaryId = result.getDictionaryId();
        DictionaryModel model = result.getDictionaryModel();

        addElement(dictionaryId, model, 200);
        String pivotInstanceGuid = PivotInstanceSteps.getPivotInstanceId(String.valueOf(dictionaryId));

        FileUploadDto request = FileUploadDto.builder()
                .elementId(1)
                .attributeId(20)
                .metaObjectId(dictionaryId)
                .metaObjectType("Dictionary")
                .formFile(file)
                .discriminator("DictionaryFileLinkInfoDto")
                .build();

        FileUploadResult uploadResponse = loadFileInDictionaryCell("S3", "testFile.txt", request, 200);
        validateUploadResponse(uploadResponse);

        List<CellPayload> payload = CellPayloadBuilder.newPayload()
                .withColumn(3)
                .withRowIndex(0)
                .withFile(uploadResponse, file)
                .buildList();

        PivotInstanceDataDto response = writeFileToCell(pivotInstanceGuid, payload, 200);
        savePivotChanges(pivotInstanceGuid, 200);
        validateFileUploadResponse(response, expectedPattern);
        clearTempDirectory(TEMP_PATH);
    }


    @Test
    @AllureId("21855")
    @Epic("SMART")
    @Feature("LCS")
    @Story("Изменения справочника")
    @Component("Загрузка файла в справочник")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Загрузить файл с расширением .xml в справочник")
    @Description("Проверить, что можно загрузить файл c расширение xml в ячейку справочника")
    void createAndAddFileToCellDictionaryForFormatXml(FormRegistry formRegistry) {
        File file = createNewRandomFile(TEMP_PATH, NEW_FILE_RANDOM_XML, EXPECTED_FILE_SIZE, "xml");
        String expectedPattern = "autotest_[a-f0-9]{4}_\\d{8}_\\d{6}\\.xml";

        FormSetupResult result = setupTestDictionaryWithoutCleanup(
                //formRegistry,
                DICTIONARY,
                testData,
                DEFAULT_ATTRIBUTES,
                file());
        int dictionaryId = result.getDictionaryId();
        DictionaryModel model = result.getDictionaryModel();

        addElement(dictionaryId, model, 200);
        String pivotInstanceGuid = getPivotInstanceId(String.valueOf(dictionaryId));

        FileUploadDto request = FileUploadDto.builder()
                .elementId(1)
                .attributeId(20)
                .metaObjectId(dictionaryId)
                .metaObjectType("Dictionary")
                .formFile(file)
                .discriminator("DictionaryFileLinkInfoDto")
                .build();

        FileUploadResult uploadResponse = loadFileInDictionaryCell("Local", "testFile.xml", request, 200);
        FileUploadResultAssertions.assertThat(uploadResponse)
                .hasValidStructure();

        List<CellPayload> payload = CellPayloadBuilder.newPayload()
                .withColumn(3)
                .withRowIndex(0)
                .withFile(uploadResponse, file)
                .buildList();

        PivotInstanceDataDto response = writeFileToCell(pivotInstanceGuid, payload, 200);
        savePivotChanges(pivotInstanceGuid, 200);
        validateFileUploadResponse(response, expectedPattern);
        clearTempDirectory(TEMP_PATH);
    }

    @Test
    @AllureId("31834")
    @Epic("SMART")
    @Feature("LCS")
    @Story("Изменения справочника")
    @Component("Скачивание файла из справочника")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Скачать файл из тестового справочника")
    @Description("Проверить, что тестовый файл успешно скачивается после загрузки в справочник")
    void createAndDownloadFileToCellDictionary(FormRegistry formRegistry) {
        File file = createNewRandomFile(TEMP_PATH, NEW_FILE_RANDOM_TXT, EXPECTED_FILE_SIZE, "xml");
        String expectedPattern = "autotest_[a-f0-9]{4}_\\d{8}_\\d{6}\\.xml";
        FileDownloadManager fileDownloadManager = new FileDownloadManager(TEMP_PATH, "testFile.txt");

        FormSetupResult result = setupTestDictionaryWithCleanup(
                formRegistry,
                DICTIONARY,
                testData,
                DEFAULT_ATTRIBUTES,
                file());
        int dictionaryId = result.getDictionaryId();
        DictionaryModel model = result.getDictionaryModel();

        addElement(dictionaryId, model, 200);
        String pivotInstanceGuid = PivotInstanceSteps.getPivotInstanceId(String.valueOf(dictionaryId));

        FileUploadDto request = FileUploadDto.builder()
                .elementId(1)
                .attributeId(20)
                .metaObjectId(dictionaryId)
                .metaObjectType("Dictionary")
                .formFile(file)
                .discriminator("DictionaryFileLinkInfoDto")
                .build();

        FileUploadResult uploadResponse = loadFileInDictionaryCell("Local", "testFile.txt", request, 200);
        validateUploadResponse(uploadResponse);
        String fileId = uploadResponse.getFileId();

        List<CellPayload> payload = CellPayloadBuilder.newPayload()
                .withColumn(3)
                .withRowIndex(0)
                .withFile(uploadResponse, file)
                .buildList();

        PivotInstanceDataDto response = writeFileToCell(pivotInstanceGuid, payload, 200);
        savePivotChanges(pivotInstanceGuid, 200);
        validateFileUploadResponse(response, expectedPattern);
        Response resp = getDownloadFileById(fileId, 200);
        fileDownloadManager.downloadAndValidateFile(resp);
        clearTempDirectory(TEMP_PATH);
    }

}