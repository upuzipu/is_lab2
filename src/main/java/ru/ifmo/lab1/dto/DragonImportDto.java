package ru.ifmo.lab1.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import ru.ifmo.lab1.model.enums.Color;
import ru.ifmo.lab1.model.enums.DragonCharacter;
import ru.ifmo.lab1.model.enums.DragonType;

@JsonIgnoreProperties(ignoreUnknown = true)
public class DragonImportDto {

    private String name;
    private Integer age;
    private DragonCharacter character;
    private DragonType type;
    private Color color;
    private CoordinatesDto coordinates;
    private CaveDto cave;
    private PersonDto killer;
    private HeadDto head;

    public DragonImportDto() {
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Integer getAge() { return age; }
    public void setAge(Integer age) { this.age = age; }

    public DragonCharacter getCharacter() { return character; }
    public void setCharacter(DragonCharacter character) { this.character = character; }

    public DragonType getType() { return type; }
    public void setType(DragonType type) { this.type = type; }

    public Color getColor() { return color; }
    public void setColor(Color color) { this.color = color; }

    public CoordinatesDto getCoordinates() { return coordinates; }
    public void setCoordinates(CoordinatesDto coordinates) { this.coordinates = coordinates; }

    public CaveDto getCave() { return cave; }
    public void setCave(CaveDto cave) { this.cave = cave; }

    public PersonDto getKiller() { return killer; }
    public void setKiller(PersonDto killer) { this.killer = killer; }

    public HeadDto getHead() { return head; }
    public void setHead(HeadDto head) { this.head = head; }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class CoordinatesDto {
        private Float x;
        private Integer y;

        public Float getX() { return x; }
        public void setX(Float x) { this.x = x; }
        public Integer getY() { return y; }
        public void setY(Integer y) { this.y = y; }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class CaveDto {
        private Double depth;
        private Integer numberOfTreasures;

        public Double getDepth() { return depth; }
        public void setDepth(Double depth) { this.depth = depth; }
        public Integer getNumberOfTreasures() { return numberOfTreasures; }
        public void setNumberOfTreasures(Integer numberOfTreasures) { this.numberOfTreasures = numberOfTreasures; }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class PersonDto {
        private String name;
        private Color eyeColor;
        private Color hairColor;
        private LocationDto location;
        private Double height;
        /** Number to accept both integer (80) and decimal (65.5) from JSON */
        private Number weight;
        private String passportID;

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public Color getEyeColor() { return eyeColor; }
        public void setEyeColor(Color eyeColor) { this.eyeColor = eyeColor; }
        public Color getHairColor() { return hairColor; }
        public void setHairColor(Color hairColor) { this.hairColor = hairColor; }
        public LocationDto getLocation() { return location; }
        public void setLocation(LocationDto location) { this.location = location; }
        public Double getHeight() { return height; }
        public void setHeight(Double height) { this.height = height; }
        public Number getWeight() { return weight; }
        public void setWeight(Number weight) { this.weight = weight; }
        public String getPassportID() { return passportID; }
        public void setPassportID(String passportID) { this.passportID = passportID; }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class LocationDto {
        private Integer x;
        private Integer y;
        private Float z;

        public Integer getX() { return x; }
        public void setX(Integer x) { this.x = x; }
        public Integer getY() { return y; }
        public void setY(Integer y) { this.y = y; }
        public Float getZ() { return z; }
        public void setZ(Float z) { this.z = z; }
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class HeadDto {
        private Double size;
        private Long eyesCount;

        public Double getSize() { return size; }
        public void setSize(Double size) { this.size = size; }
        public Long getEyesCount() { return eyesCount; }
        public void setEyesCount(Long eyesCount) { this.eyesCount = eyesCount; }
    }
}
