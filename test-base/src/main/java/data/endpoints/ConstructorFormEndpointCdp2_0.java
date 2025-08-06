/*
package data.endpoints;

import lombok.Getter;

import static java.lang.String.format;

@Getter
public enum ConstructorFormEndpointCdp2_0 {
    DELETE_OBJECTS_ENDPOINT,
    FORM_MODEL_ENDPOINT,
    GEt_OBJECT_ID_ENDPOINT,
    META_OBJECT_ENDPOINT,
    SAVE_OBJECT_MODEL_DICTIONARY,
    SAVE_OBJECT_MODEL_FORM,
    USER_INFO_ENDPOINT,
    USER_INFO_BY_ID;

    private static final String CARDS = "cards";
    private static final String DICTIONARIES = "dictionaries";
    private static final String REPOSITORY = "repository";
    private static final String SUBJECTS = "subjects";
    private static final String UPDATES = "updates";

    public String getUrl() {
        return switch (this) {
            case DELETE_OBJECTS_ENDPOINT -> UPDATES + "/api/Updates/Delete";
            case FORM_MODEL_ENDPOINT -> CARDS + "/api/FormModel/%s";
            case GEt_OBJECT_ID_ENDPOINT -> CARDS + "/api/ClientCards/GetObject?id=%s";
            case META_OBJECT_ENDPOINT -> REPOSITORY + "/api/MetaObjects";
            case SAVE_OBJECT_MODEL_DICTIONARY -> DICTIONARIES + "/api/DictionaryModel/SaveObject?dictionaryId=%s";
            case SAVE_OBJECT_MODEL_FORM -> CARDS + "/api/ClientCards/SaveObject?id=%s";
            case USER_INFO_BY_ID -> SUBJECTS + "/api/Users/GetUserById?userId=%s";
            case USER_INFO_ENDPOINT -> SUBJECTS + "/api/Authorization/UserInfo";
        };
    }

    public String getUrlWithValue(String value) {
        return String.format(getUrl(), value);
    }
}
*/
