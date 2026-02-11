package ru.ifmo.lab1.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import ru.ifmo.lab1.model.enums.Color;
import ru.ifmo.lab1.model.enums.DragonCharacter;
import ru.ifmo.lab1.model.enums.DragonType;
import java.io.Serializable;
import java.util.Date;

@Entity
@Table(name = "dragons")
public class Dragon implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Positive(message = "ID must be greater than 0")
    private Integer id;

    @NotBlank(message = "Name cannot be null or empty")
    @Column(nullable = false)
    private String name;

    @NotNull(message = "Coordinates cannot be null")
    @Embedded
    private Coordinates coordinates;

    @NotNull(message = "Creation date cannot be null")
    @Column(name = "creation_date", nullable = false, updatable = false)
    @Temporal(TemporalType.TIMESTAMP)
    private Date creationDate;

    @NotNull(message = "Cave cannot be null")
    @ManyToOne(fetch = FetchType.EAGER, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "cave_id", nullable = false)
    private DragonCave cave;

    @ManyToOne(fetch = FetchType.EAGER, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "killer_id")
    private Person killer;

    @NotNull(message = "Age cannot be null")
    @Positive(message = "Age must be greater than 0")
    @Column(nullable = false)
    private Integer age;

    @Column
    @Enumerated(EnumType.STRING)
    private Color color;

    @Column(name = "type")
    @Enumerated(EnumType.STRING)
    private DragonType type;

    @NotNull(message = "Character cannot be null")
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private DragonCharacter character;

    @OneToOne(fetch = FetchType.EAGER, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "head_id")
    private DragonHead head;

    @PrePersist
    protected void onCreate() {
        if (creationDate == null) {
            creationDate = new Date();
        }
    }

    public Dragon() {
    }

    public Dragon(String name, Coordinates coordinates, DragonCave cave, 
                  Person killer, Integer age, Color color, DragonType type, 
                  DragonCharacter character, DragonHead head) {
        this.name = name;
        this.coordinates = coordinates;
        this.cave = cave;
        this.killer = killer;
        this.age = age;
        this.color = color;
        this.type = type;
        this.character = character;
        this.head = head;
        this.creationDate = new Date();
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Coordinates getCoordinates() {
        return coordinates;
    }

    public void setCoordinates(Coordinates coordinates) {
        this.coordinates = coordinates;
    }

    public Date getCreationDate() {
        return creationDate;
    }

    public void setCreationDate(Date creationDate) {
        this.creationDate = creationDate;
    }

    public DragonCave getCave() {
        return cave;
    }

    public void setCave(DragonCave cave) {
        this.cave = cave;
    }

    public Person getKiller() {
        return killer;
    }

    public void setKiller(Person killer) {
        this.killer = killer;
    }

    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        this.age = age;
    }

    public Color getColor() {
        return color;
    }

    public void setColor(Color color) {
        this.color = color;
    }

    public DragonType getType() {
        return type;
    }

    public void setType(DragonType type) {
        this.type = type;
    }

    public DragonCharacter getCharacter() {
        return character;
    }

    public void setCharacter(DragonCharacter character) {
        this.character = character;
    }

    public DragonHead getHead() {
        return head;
    }

    public void setHead(DragonHead head) {
        this.head = head;
    }
}

