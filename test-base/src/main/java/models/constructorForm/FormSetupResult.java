package models.constructorForm;

import models.dictionary.DictionaryModel;

public class FormSetupResult {
    private final int dictionaryId;
    private final DictionaryModel dictionaryModel;

    public FormSetupResult(int dictionaryId, DictionaryModel dictionaryModel) {
        this.dictionaryId = dictionaryId;
        this.dictionaryModel = dictionaryModel;
    }

    public int getDictionaryId() {
        return dictionaryId;
    }

    public DictionaryModel getDictionaryModel() {
        return dictionaryModel;
    }
}
