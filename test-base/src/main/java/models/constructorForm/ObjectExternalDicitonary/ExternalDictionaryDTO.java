package models.constructorForm.ObjectExternalDicitonary;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class ExternalDictionaryDTO {
    private boolean applyFiltersInPlace;
    private CacheSettings cacheSettings;
    private Object userAttributePermissionsSettings;
    private DictionaryStructure dictionaryStructure;
    private int id;
    private String name;
    private String code;
    private String author;
    private String description;
    private String dictionaryType;
    private String tableName;
    private boolean isHistoryEnabled;
    private int databaseId;
    private boolean isAccessRightsEnabled;
    private Object hierarchies;
    private Object locales;
    private boolean isNotificationDisabled;
    private ViewOptions viewOptions;
    private boolean isDataSourceExternal;
    private Object parameters;
    private String discriminator;
}



