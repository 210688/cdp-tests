package utils.constructorFormUtils;

import models.dictionary.DictionaryModel;
import models.dictionary.Element;

public final class DictionaryDebugView {

    private DictionaryDebugView() {}

    public static String view(DictionaryModel model) {
        if (model == null) return "DictionaryModel{null}";

        Integer nameIndex;
        if (model.getAttributes() != null) {
            int idx = model.getAttributes().indexOf("NAME");
            if (idx >= 0) {
                nameIndex = idx;
            } else {
                nameIndex = null;
            }
        } else {
            nameIndex = null;
        }

        var elementsView = model.getElements() == null
                ? "null"
                : model.getElements().stream()
                .map(e -> elementView(e, nameIndex))
                .toList();

        return "DictionaryModel{" +
                "attributes=" + model.getAttributes() +
                ", elements=" + elementsView +
                '}';
    }

    private static String elementView(Element element, Integer nameIndex) {
        if (nameIndex != null) {
            var values = element.getValues();
            if (values != null && values.size() > nameIndex) {
                return "Element{name='" + values.get(nameIndex) + "'}";
            }
        }
        return "Element{values=" + element.getValues() + "}";
    }
}

