package models.cdp.addresses;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class AddressesBuildingRoot {
    @JsonProperty("id")
    private String id;  // UUID как строка

    @JsonProperty("building")
    private Building building;

    // Конструктор по умолчанию
    public void BuildingRoot() {

    }

    // Геттеры и сеттеры
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Building getBuilding() {
        return building;
    }

    public void setBuilding(Building building) {
        this.building = building;
    }

    // Вложенный статический класс для building
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Building {
        @JsonProperty("documentId")
        private String documentId;  // UUID как строка

        @JsonProperty("use")
        private String use;

        @JsonProperty("wallMaterial")
        private String wallMaterial;

        @JsonProperty("floor")
        private int floor;

        // Конструктор по умолчанию
        public Building() {}

        // Геттеры и сеттеры
        public String getDocumentId() {
            return documentId;
        }

        public void setDocumentId(String documentId) {
            this.documentId = documentId;
        }

        public String getUse() {
            return use;
        }

        public void setUse(String use) {
            this.use = use;
        }

        public String getWallMaterial() {
            return wallMaterial;
        }

        public void setWallMaterial(String wallMaterial) {
            this.wallMaterial = wallMaterial;
        }

        public int getFloor() {
            return floor;
        }

        public void setFloor(int floor) {
            this.floor = floor;
        }
    }
}
