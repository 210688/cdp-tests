package helpers.constructorForm;

import models.constructorForm.FileUploadDto;

import java.io.File;

public final class FileUploadRequestFactory {

    private FileUploadRequestFactory() {
    }

    public static FileUploadDto create(
            int metaObjectId,
            String metaObjectType,
            String discriminator,
            File file
    ) {
        return FileUploadDto.builder()
                .elementId(1)
                .attributeId(20)
                .metaObjectId(metaObjectId)
                .metaObjectType(metaObjectType)
                .formFile(file)
                .discriminator(discriminator)
                .build();
    }
}