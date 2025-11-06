import api.steps.constructor_form.FormRegistry;
import helpers.constructorForm.ModelHelper;
import helpers.junit.annotations.Component;
import helpers.junit.annotations.DeleteObjectFromCreate;
import io.qameta.allure.*;
import models.builders.CellPayloadBuilder;
import models.constructorForm.FileUploadResult;
import models.constructorForm.FormSetupResult;
import models.constructorForm.attributes.Attribute;
import models.dictionary.CellPayload;
import models.dictionary.DictionaryModel;
import models.dictionary.FileStructura.PivotInstanceDataDto;
import models.dictionary.FileUploadDto;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;
import utils.constructorFormUtils.AttributeUtils;

import java.io.File;
import java.util.List;

import static helpers.constructorForm.ModelHelper.*;
import static helpers.constructorForm.ObjectFactory.ObjectType.DICTIONARY;
import static java.lang.System.getProperty;
import static java.nio.file.Paths.get;
import static steps.ConstructorFormSteps.*;
import static steps.DynamicFileValidator.validateFileUploadResponse;
import static steps.FileStorageValidator.loadFileInDictionaryCell;
import static steps.FileStorageValidator.validateUploadResponse;
import static utils.RandomUtils.createNewRandomFile;
import static utils.RandomUtils.generateUniqueFileNameForAutotest;
import static utils.constructorFormUtils.AttributeUtils.FILE;
import static utils.constructorFormUtils.DictionaryHelper.getPivotInstanceIdFormCF;

@DeleteObjectFromCreate
public class DownloadLoadFilesFromDictionaryTests {

    private static final String TEMP_PATH = get(getProperty("user.dir"), "test-base", "filesForTemp").toString();
    private final String NEW_FILE_RANDOM_TXT = generateUniqueFileNameForAutotest();
    private final String NEW_FILE_RANDOM_XML = generateUniqueFileNameForAutotest();
    private static final int EXPECTED_FILE_SIZE = 12408;

    @Test
    @AllureId("21555")
    @Epic("SMART")
    @Feature("LCS")
    @Story("Изменения справочника")
    @Component("Загрузка файла в справочник")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Загрузить файл с расширением .txt в справочник")
    @Description("Проверить, что можно загрузить текстовый файл")
    void createAndAddFileToCellDictionary(FormRegistry formRegistry) {
        File file = createNewRandomFile(TEMP_PATH, NEW_FILE_RANDOM_TXT, EXPECTED_FILE_SIZE, "txt");
        String expectedPattern = "autotest_[a-f0-9]{4}_\\d{8}_\\d{6}\\.txt";

        FormSetupResult result = setupTestDictionaryWithCleanup(formRegistry,
                DICTIONARY,
                DEFAULT_ATTRIBUTES,
                FILE);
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

        List<CellPayload> payload = CellPayloadBuilder.newPayload()
                .withColumn(3)
                .withRowIndex(0)
                .withFile(uploadResponse, file)
                .buildList();

        PivotInstanceDataDto response = writeFileToCell(pivotInstanceGuid, payload, 200);
        savePivotChanges(pivotInstanceGuid, 200);
        validateFileUploadResponse(response, expectedPattern);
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

        FormSetupResult result = setupTestDictionaryWithCleanup(formRegistry,
                DICTIONARY,
                DEFAULT_ATTRIBUTES,
                FILE);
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

        FileUploadResult uploadResponse = loadFileInDictionaryCell("Local", "testFile.xml", request, 200);
        validateUploadResponse(uploadResponse);

        List<CellPayload> payload = CellPayloadBuilder.newPayload()
                .withColumn(3)
                .withRowIndex(0)
                .withFile(uploadResponse, file)
                .buildList();

        PivotInstanceDataDto response = writeFileToCell(pivotInstanceGuid, payload, 200);
        savePivotChanges(pivotInstanceGuid, 200);
        validateFileUploadResponse(response, expectedPattern);

    }
}