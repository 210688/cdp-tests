package models.constructorForm;

/** Результат полной TUS-загрузки: ID временной TUS-сессии и созданный файл. */
public record TusFileUploadResult(
        String tusFileGuid,
        FileUploadResult fileUploadResult
) {
}
