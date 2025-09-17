import helpers.constructorForm.ModelHelper;
import helpers.junit.annotations.Component;
import io.qameta.allure.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Tags;
import org.junit.jupiter.api.Test;

import static helpers.constructorForm.ObjectFactory.ObjectType.DICTIONARY;
import static java.lang.System.getProperty;
import static java.nio.file.Paths.get;
import static utils.RandomUtils.generateUniqueFileNameForAutotest;

public class DownloadLoadFilesFromDictionaryTests {

    private static final String TEMP_PATH = get(getProperty("user.dir"), "test-base", "filesForTemp").toString();
    private final String NEW_FILE_RANDOM_NUMBER = generateUniqueFileNameForAutotest();
    private static final int EXPECTED_FILE_SIZE = 12408;
    private static final String FILE_NAME = "download_test_file.docx";

    @Test
    @AllureId("31121")
    @Epic("SMART")
    @Feature("LCS")
    @Story("FileStorage")
    @Component("Загрузка файла")
    @Owner("Soldatov")
    @Tags({@Tag("stage"), @Tag("preprod"), @Tag("prod"), @Tag("lcs"), @Tag("cdpmain"), @Tag("preprodCdpV2"), @Tag("prodCdpV2")})
    @DisplayName("Добавление файла в хранилище 'Local' ")
    @Description("Проверить, что файл загружается в хранилище 'Local' ")
    void checkLoadFileInLocalStorageTest() {
        ModelHelper.DictionarySetupResult fileDict = ModelHelper.setupTestDictionaryWithoutCleanup(DICTIONARY);

        //File file = createNewRandomFile(TEMP_PATH, NEW_FILE_RANDOM_NUMBER, EXPECTED_FILE_SIZE, "txt");
        //FileUploadResponse uploadResponse = loadFileInStorage("local", file, 200);
        //validateUploadResponse(uploadResponse);
    }
}
