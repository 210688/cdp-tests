package utils.testBase;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;
import org.slf4j.Logger;
import steps.AssertionService;
import steps.ConstructorFormSteps;

import static helpers.FolderHelper.createFolderAndGetId;
import static org.junit.jupiter.api.TestInstance.Lifecycle.*;
import static org.junit.jupiter.api.TestInstance.Lifecycle.PER_METHOD;
import static org.slf4j.LoggerFactory.getLogger;

@TestInstance(PER_CLASS)
public abstract class ConstructorFormTestBase {

    protected final Logger logger = getLogger(getClass());

    public static int folderId;
    protected final ConstructorFormSteps constructorFormSteps = new ConstructorFormSteps();
    protected final AssertionService lcs = new AssertionService();


    @BeforeAll
    @DisplayName("Создать папку для автотестов")
    void globalSetUp() {
        System.out.println(">>> BeforeAll из базового класса");
        folderId = createFolderAndGetId();
        logger.info("Создана тестовая папка с ID: {}", folderId);
    }

/*    @AfterAll
    @DisplayName("Удаление тестовой папки после выполнения всех тестов")
    static void cleanUp() {
        logger.info("Начинаем удаление тестовой папки с ID: {}", folderId);
        step("Удаление тестовой папки", () -> FolderHelper.deleteFolderWithCreatedElements(folderId));
    }*/
}

