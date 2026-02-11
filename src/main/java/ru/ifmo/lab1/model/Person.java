package ru.ifmo.lab1.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import ru.ifmo.lab1.model.enums.Color;
import java.io.Serializable;

@Entity
@Table(name = "persons", uniqueConstraints = {
    @UniqueConstraint(columnNames = "passport_id")
})
public class Person implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Name cannot be null or empty")
    @Column(nullable = false)
    private String name;

    @Column(name = "eye_color")
    @Enumerated(EnumType.STRING)
    private Color eyeColor;

    @NotNull(message = "Hair color cannot be null")
    @Column(name = "hair_color", nullable = false)
    @Enumerated(EnumType.STRING)
    private Color hairColor;

    @NotNull(message = "Location cannot be null")
    @Embedded
    private Location location;

    @Positive(message = "Height must be greater than 0")
    @Column
    private Double height;

    @Positive(message = "Weight must be greater than 0")
    @Column(nullable = false)
    private float weight;

    @Size(min = 8, message = "Passport ID must be at least 8 characters long")
    @Column(name = "passport_id", unique = true)
    private String passportID;

    @Column(name = "team_name")
    private String teamName;

    public Person() {
    }

    public Person(String name, Color eyeColor, Color hairColor, Location location, 
                  Double height, float weight, String passportID) {
        this.name = name;
        this.eyeColor = eyeColor;
        this.hairColor = hairColor;
        this.location = location;
        this.height = height;
        this.weight = weight;
        this.passportID = passportID;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Color getEyeColor() {
        return eyeColor;
    }

    public void setEyeColor(Color eyeColor) {
        this.eyeColor = eyeColor;
    }

    public Color getHairColor() {
        return hairColor;
    }

    public void setHairColor(Color hairColor) {
        this.hairColor = hairColor;
    }

    public Location getLocation() {
        return location;
    }

    public void setLocation(Location location) {
        this.location = location;
    }

    public Double getHeight() {
        return height;
    }

    public void setHeight(Double height) {
        this.height = height;
    }

    public float getWeight() {
        return weight;
    }

    public void setWeight(float weight) {
        this.weight = weight;
    }

    public String getPassportID() {
        return passportID;
    }

    public void setPassportID(String passportID) {
        this.passportID = passportID;
    }

    public String getTeamName() {
        return teamName;
    }

    public void setTeamName(String teamName) {
        this.teamName = teamName;
    }
}

