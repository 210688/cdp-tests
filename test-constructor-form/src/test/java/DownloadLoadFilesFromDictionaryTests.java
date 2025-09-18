import helpers.constructorForm.ModelHelper;
import helpers.constructorForm.ModelHelper.DictionarySetupResult;
import helpers.junit.annotations.Component;
import io.qameta.allure.*;
import models.constructorForm.FileUploadResult;
import models.dictionary.DictionaryModel;
import models.dictionary.FileUploadDto;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;

import java.io.File;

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
        File file = createNewRandomFile(TEMP_PATH, NEW_FILE_RANDOM_NUMBER, EXPECTED_FILE_SIZE, "docx");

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
        FileUploadResult uploadResponse = loadFileInDictionaryCell("Local", "test.txt", request, 200);
        validateUploadResponse(uploadResponse);


        savePivotChanges(pivotInstanceGuid, 200);
    }
}
