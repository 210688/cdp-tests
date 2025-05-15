package helpers.factories;

import models.cdp.dicts.DictionarElement.DictionaryData.ValueDict.DictEntry;

public class DictsItemTestFactory {
    public static DictEntry createItem(String nickAttr, String value) {
        return new DictEntry()
                .setNickAttr(nickAttr)
                .setValue(value)
                .setDeleted(0);
    }
}

