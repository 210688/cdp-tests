package base;

import helpers.filestore.FileStoreHelper;
import org.junit.jupiter.api.AfterEach;

import java.util.ArrayList;
import java.util.List;

import static helpers.filestore.Elements.getTrimmedFileId;

public abstract class BaseFileStoreCleanup {

    protected final List<String> fileIdsToDelete = new ArrayList<>();

    protected void addFileToDelete(String fullFileId) {
        fileIdsToDelete.add(getTrimmedFileId(fullFileId));
    }

    @AfterEach
    void tearDownFileStore() {
        fileIdsToDelete.forEach(FileStoreHelper::cleanupFileFromFolder);
        fileIdsToDelete.clear();
    }
}