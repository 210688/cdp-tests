package utils;

import helper.FolderHelper;
import helper.junit.CustomListener;
import io.qameta.allure.Allure;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import steps.AssertionService;
import steps.ConstructorFormSteps;

import static helper.DriverSelenoidConfig.configureSelenide;
import static helper.FolderHelper.createFolderAndGetId;
import static io.qameta.allure.Allure.step;
import static org.junit.jupiter.api.TestInstance.Lifecycle.PER_METHOD;

@TestInstance(PER_METHOD)
public class ConstructorFormTestBaseTest {

    public static int folderId;
    protected final ConstructorFormSteps constructorFormSteps = new ConstructorFormSteps();
    protected final AssertionService lcs = new AssertionService();


    @BeforeAll
    @DisplayName("Создать папку для автотестов")
    static void setUp() {
        folderId = createFolderAndGetId();
        step("Создана папка с ID: " + folderId, () -> {
        });
    }

    @AfterAll
    @DisplayName("Действия после теста")
    static void cleanUp() {
        step("Удаление тестовой папки", FolderHelper::deleteFolderWithCreatedElements);
    }
}

