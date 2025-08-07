package helpers.filestore;

import helpers.EnvironmentHelper;
import models.cdp.filestore.FolderData;
import models.cdp.filestore.FolderData.Attrs;

import static helpers.EnvironmentHelper.getCurrentEnvironment;

public class FilestoreCreateFolderHelper {

    private static final String DESCRIPTION = "Для тестирования";
    private static final String TYPE = "string";
    private static final String ZERO_VALUE = "0";
    private static final String FOLDER_ID_STAGE = "cad7cb65-162b-43c5-9cf2-4924a7fdd625";
    private static final String FOLDER_ID_PREPROD = "4e6371d4-67d5-4061-9531-c1fa0bbb9739";
    private static final String FOLDER_ID_PROD = "841ed15e-d736-404a-a543-ac242e9f3e30";

    public static FolderData createFolderBasedOnEnvironment(String description, String folderName) {
        EnvironmentHelper.Environment currentEnvironment = getCurrentEnvironment();

        return switch (currentEnvironment) {
            case PREPROD -> createFolderPreprod(description, folderName);
            case PROD -> createFolderProd(description, folderName);
            case STAGE -> createFolderStage(description, folderName);
            case PREPRODCDPV2 -> null;
            case PRODCDPV2 -> null;
        };
    }

    public static FolderData createFolderStage(String description, String folderName) {
        return createFolder(description, folderName, FOLDER_ID_STAGE);
    }

    public static FolderData createFolderPreprod(String description, String folderName) {
        return createFolder(description, folderName, FOLDER_ID_PREPROD);
    }

    public static FolderData createFolderProd(String description, String folderName) {
        return createFolder(description, folderName, FOLDER_ID_PROD);
    }

    private static FolderData createFolder(String description, String folderName, String folderId) {
        Attrs attrs = new Attrs(
                description,
                ZERO_VALUE,
                false,
                TYPE,
                DESCRIPTION
        );
        return new FolderData(attrs, folderName, folderId);
    }
}


