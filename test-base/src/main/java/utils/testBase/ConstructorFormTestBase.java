package utils.testBase;

import helpers.FolderHelper;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.TestInstance;
import org.slf4j.Logger;
import steps.AssertionService;
import steps.ConstructorFormSteps;

import static helpers.FolderHelper.createFolderAndGetId;
import static io.qameta.allure.Allure.step;
import static org.junit.jupiter.api.TestInstance.Lifecycle.PER_CLASS;
import static org.slf4j.LoggerFactory.getLogger;

@TestInstance(PER_CLASS)
public class ConstructorFormTestBase {

    protected static final Logger logger = getLogger(ConstructorFormTestBase.class);

    public static int folderId;
    protected final ConstructorFormSteps constructorFormSteps = new ConstructorFormSteps();
    protected final AssertionService lcs = new AssertionService();

    @BeforeAll
    @DisplayName("Создать папку для автотестов")
    void globalSetUp() {
        folderId = createFolderAndGetId();
        logger.info("Создана тестовая папка с ID: {}", folderId);
    }

    @AfterAll
    @DisplayName("Удаление тестовой папки после выполнения всех тестов")
    static void cleanUp() {
        logger.info("Начинаем удаление тестовой папки с ID: {}", folderId);
        step("Удаление тестовой папки", () -> FolderHelper.deleteFolderWithCreatedElements(folderId));
    }
}

