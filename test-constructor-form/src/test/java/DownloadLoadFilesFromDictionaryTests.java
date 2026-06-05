import api.steps.constructorForm2.FormRegistry;
import api.steps.constructorForm2.PivotCellFileSteps;
import api.steps.constructorForm2.PivotInstanceDataAssertions;
import api.steps.constructorForm2.PivotInstanceSteps;
import helpers.constructorForm.FileUploadRequestFactory;
import helpers.junit.annotations.Component;
import helpers.junit.annotations.DeleteObjectFromCreate;
import helpers.junit.annotations.cdp_2.ServiceUser;
import helpers.junit.annotations.cdp_2.TestDir;
import helpers.junit.annotations.cdp_2.UseTestFiles;
import io.qameta.allure.*;
import io.restassured.response.Response;
import models.constructorForm.FileUploadDto;
import models.constructorForm.FileUploadResult;
import models.constructorForm.FormSetupResult;
import models.constructorForm.TestElementData;
import models.dictionary.CellPayload;
import models.dictionary.DictionaryModel;
import models.dictionary.FileStructura.PivotInstanceDataDto;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import utils.FileDownloadManager;

import java.io.File;
import java.nio.file.Path;
import java.util.List;

import static api.steps.constructorForm2.PivotCellFileSteps.addFileToDictionaryCell;
import static api.steps.constructorForm2.PivotInstanceSteps.getPivotInstanceId;
import static api.steps.constructorForm2.dictionary.DictionarySteps.addElement;
import static api.steps.constructorForm2.filestorage.FileUploadResultAssertions.assertThat;
import static helpers.constructorForm.ModelHelper.*;
import static helpers.constructorForm.ObjectType.DICTIONARY;
import static helpers.filestore.FileStoreHelper.clearTempDirectory;
import static java.lang.System.getProperty;
import static java.nio.file.Paths.get;
import static models.builders.CellPayloadBuilder.newPayload;
import static steps.ConstructorFormSteps.*;
import static steps.FileStorageValidator.loadFileInDictionaryCell;
import static utils.RandomUtils.createNewRandomFile;
import static utils.RandomUtils.generateUniqueFileNameForAutotest;
import static utils.TestFileFactory.txt;
import static utils.TestFileFactory.xml;
import static utils.constructorFormUtils.AttributeFixtures.file;

@UseTestFiles
@DeleteObjectFromCreate
@ServiceUser
@Epic("SMART")
@Feature("LCS")
public class DownloadLoadFilesFromDictionaryTests {

    private static final String STORAGE_TYPE = "S3";
    private static final String FILE_NAME = "testFile.txt";
    private static final String META_OBJECT_TYPE = "Dictionary";
    private static final String DISCRIMINATOR = "DictionaryFileLinkInfoDto";
    List<TestElementData> testData = List.of(new TestElementData(1, "Тестовый элемент", 1));

    String xmlContent = """
            <root>
                <value>test</value>
            </root>
            """;

    @AllureId("34219")
    @Story("Изменения справочника")
    @Component("Загрузка файла в справочник")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @ParameterizedTest(name = "Загрузить файл .{0} в ячейку справочника")
    @ValueSource(strings = {"txt", "xml"})
    @DisplayName("Загрузить файл поддерживаемого формата в ячейку справочника")
    @Description("Проверить, что файл поддерживаемого формата можно загрузить и записать в ячейку справочника")
    void shouldUploadFileWithSupportedExtensionToDictionaryCell(
            String extension,
            FormRegistry formRegistry,
            @TestDir Path dir
    ) {

        Path file = switch (extension) {
            case "xml" -> xml(dir, "testFile", xmlContent);
            case "txt" -> txt(dir, "testFile", "Тест загрузки файла");
            default -> throw new IllegalArgumentException(
                    "Неподдерживаемое расширение: " + extension
            );
        };

        FormSetupResult result = setupTestDictionaryWithCleanup(
                formRegistry,
                DICTIONARY,
                testData,
                DEFAULT_ATTRIBUTES,
                file()
        );

        int dictionaryId = result.getDictionaryId();

        addElement(dictionaryId, result.getDictionaryModel(), 200);

        String pivotInstanceGuid = getPivotInstanceId(
                String.valueOf(dictionaryId)
        );

        FileUploadDto request = FileUploadRequestFactory.create(
                dictionaryId,
                META_OBJECT_TYPE,
                DISCRIMINATOR,
                file.toFile()
        );

        FileUploadResult uploadResponse = loadFileInDictionaryCell(
                STORAGE_TYPE,
                FILE_NAME,
                request,
                200
        );

        assertThat(uploadResponse)
                .hasValidStructure()
                .assertAll();

        PivotInstanceDataDto writeResponse = addFileToDictionaryCell(
                pivotInstanceGuid,
                uploadResponse,
                file.toFile()
        );

        PivotInstanceDataAssertions.assertThat(writeResponse)
                .hasUploadedFile(".*\\." + extension)
                .assertAll();
    }

    @Test
    @AllureId("34223")
    @Story("Изменения справочника")
    @Component("Загрузка файла в справочник")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Скачать файл из ячейки справочника")
    @Description("Проверить успешное скачивание файла из ячейки справочника")
    void shouldDownloadFileFromDictionaryCell(
            FormRegistry formRegistry,
            @TestDir Path dir
    ) {
        Path file = txt(dir, "testFile", "Тест загрузки файла в хранилище");

        FormSetupResult result = setupTestDictionaryWithCleanup(
                formRegistry,
                DICTIONARY,
                testData,
                DEFAULT_ATTRIBUTES,
                file()
        );

        int dictionaryId = result.getDictionaryId();

        addElement(dictionaryId, result.getDictionaryModel(), 200);

        String pivotInstanceGuid = getPivotInstanceId(
                String.valueOf(dictionaryId)
        );

        FileUploadDto request = FileUploadRequestFactory.create(
                dictionaryId,
                META_OBJECT_TYPE,
                DISCRIMINATOR,
                file.toFile()
        );

        FileUploadResult uploadResponse = loadFileInDictionaryCell(
                STORAGE_TYPE,
                FILE_NAME,
                request,
                200
        );

        PivotInstanceDataDto writeResponse = addFileToDictionaryCell(
                pivotInstanceGuid,
                uploadResponse,
                file.toFile()
        );


        PivotInstanceDataAssertions.assertThat(writeResponse)
                .hasUploadedFile(".*\\.txt")
                .assertAll();

        Response downloadResponse = getFileFromStorage(
                uploadResponse.getFileId()
        );

        new FileDownloadManager(dir)
                .downloadAndValidate(downloadResponse, ".txt");
    }
}