package models.constructorForm;

import com.fasterxml.jackson.annotation.JsonProperty;

public class DictModelItem {
    @JsonProperty("discriminator")
    private String discriminator;

    @JsonProperty("id")
    private Integer id;

    // Конструкторы
    public DictModelItem() {
    }

    public DictModelItem(String discriminator, Integer id) {
        this.discriminator = discriminator;
        this.id = id;
    }

    // Геттеры
    public String getDiscriminator() {
        return discriminator;
    }

    public Integer getId() {
        return id;
    }

    // Сеттеры с возвратом this (fluent-style)
    public DictModelItem setDiscriminator(String discriminator) {
        this.discriminator = discriminator;
        return this;  // ← ключевой момент!
    }

    public DictModelItem setId(Integer id) {
        this.id = id;
        return this;  // ← ключевой момент!
    }
}