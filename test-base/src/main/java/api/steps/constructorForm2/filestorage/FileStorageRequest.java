package api.steps.constructorForm2.filestorage;

import java.nio.file.Path;

public record FileStorageRequest(
        String storageType,
        String fileId,
        Path file,
        String fileName
) {}