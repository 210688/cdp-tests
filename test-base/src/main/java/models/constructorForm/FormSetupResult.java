package models.constructorForm;

import models.dictionary.DictionaryModel;

public class FormSetupResult {

    private final int dictionaryId;
    private final DictionaryModel model;

    public FormSetupResult(int dictionaryId, DictionaryModel model) {
        this.dictionaryId = dictionaryId;
        this.model = model;
    }

    public int getDictionaryId() {
        return dictionaryId;
    }

    public DictionaryModel getModel() {
        return model;
    }
}