package models.constructorForm;

import models.dictionary.Element;

import java.util.Arrays;

public record TestElementData(int id, String name, int order) {

    /**
     * Преобразует данные тестового элемента в объект Element
     */
    public Element toElement() {
        return new Element(Arrays.asList(id, name, order));
    }
}
