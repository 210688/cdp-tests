package models.cdp.dicts;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Getter;

@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties(ignoreUnknown = true)
public class DictionaryData {

    private String nickDictionary;
    private String nameDictionary;
    private String systemName;
    private String comment;
    private String nick;
    private String name;
    private String dataType;

    public DictionaryData setNickDictionary(String nickDictionary) {
        this.nickDictionary = nickDictionary;
        return this;
    }

    public DictionaryData setNameDictionary(String nameDictionary) {
        this.nameDictionary = nameDictionary;
        return this;
    }

    public DictionaryData setSystemName(String systemName) {
        this.systemName = systemName;
        return this;
    }

    public DictionaryData setComment(String comment) {
        this.comment = comment;
        return this;
    }

    public DictionaryData setNick(String nick) {
        this.nick = nick;
        return this;
    }

    public DictionaryData setName(String name) {
        this.name = name;
        return this;
    }

    public DictionaryData setDataType(String dataType) {
        this.dataType = dataType;
        return this;
    }
}
