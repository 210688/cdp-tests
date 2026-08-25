package models.constructorForm.filestore;

public record TusUploadContext(
        byte[] content,
        String fileName,
        String tusFileGuid,
        String uploadUrl
) {
}
