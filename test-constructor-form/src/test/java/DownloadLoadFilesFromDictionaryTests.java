import helpers.constructorForm.ModelHelper;
import helpers.constructorForm.ModelHelper.DictionarySetupResult;
import helpers.junit.annotations.Component;
import io.qameta.allure.*;
import io.restassured.response.Response;
import models.constructorForm.FileUploadRequest;
import models.constructorForm.FileUploadResult;
import models.dictionary.DictionaryModel;
import models.dictionary.FileUploadDto;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.util.List;
import java.util.Map;

import static helpers.constructorForm.ModelHelper.setupTestDictionaryWithCleanup;
import static helpers.constructorForm.ObjectFactory.ObjectType.DICTIONARY;
import static java.lang.System.getProperty;
import static java.nio.file.Paths.get;
import static steps.ConstructorFormSteps.*;
import static steps.FileStorageValidator.loadFileInDictionaryCell;
import static steps.FileStorageValidator.validateUploadResponse;
import static utils.RandomUtils.createNewRandomFile;
import static utils.RandomUtils.generateUniqueFileNameForAutotest;
import static utils.constructorFormUtils.DictionaryHelper.getPivotInstanceIdFormCF;

public class DownloadLoadFilesFromDictionaryTests {

    private static final String TEMP_PATH = get(getProperty("user.dir"), "test-base", "filesForTemp").toString();
    private final String NEW_FILE_RANDOM_NUMBER = generateUniqueFileNameForAutotest();
    private static final int EXPECTED_FILE_SIZE = 12408;
    private static final String FILE_NAME = "download_test_file.docx";

    @Test
    @AllureId("21555")
    @Epic("SMART")
    @Feature("LCS")
    @Story("FileStorage")
    @Component("Загрузка файла")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Загрузить файл с расширением .txt в справочник")
    @Description("Проверить, что можно загрузить текстовый файл")
    void createAndAddElementToCellDictionary() {
        File file = createNewRandomFile(TEMP_PATH, NEW_FILE_RANDOM_NUMBER, EXPECTED_FILE_SIZE, "txt");

        DictionarySetupResult result = ModelHelper.setupTestDictionaryWithoutCleanup(DICTIONARY, true);
        int dictionaryId = result.getDictionaryId();
        DictionaryModel model = result.getDictionaryModel();
        addElementToDictionary(String.valueOf(dictionaryId), model, 200);
        String pivotInstanceGuid = getPivotInstanceIdFormCF(String.valueOf(dictionaryId), 200);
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
        List<Map<String, Object>> payload = createCellPayload(uploadResponse, file);
        Response cellResponse = writeFileToCell(pivotInstanceGuid, payload, 200);
        savePivotChanges(pivotInstanceGuid, 200);
    }

    private List<Map<String, Object>> createCellPayload(FileUploadResult uploadResponse, File file) {
        return List.of(
                Map.of(
                        "column", 3, // число, не массив!
                        "rowsDataIndices", List.of(0), // массив с одним элементом
                        "data", List.of(List.of( // массив массивов
                                Map.of(
                                        "fileName", file.getName(),
                                        "downloadLink", "/api/file/" + uploadResponse.getFileId(),
                                        "fileId", uploadResponse.getFileId(),
                                        "uploadDate", java.time.LocalDate.now().toString(),
                                        "size", (int) file.length()
                                )
                        ))
                )
        );
    }
}