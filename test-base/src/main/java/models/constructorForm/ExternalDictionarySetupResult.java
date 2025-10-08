package models.constructorForm;

public record ExternalDictionarySetupResult(int externalDictionaryId) {

    public int getExternalDictionaryId() {
        return externalDictionaryId;
    }
}