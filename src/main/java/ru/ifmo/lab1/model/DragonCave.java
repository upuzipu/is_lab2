package ru.ifmo.lab1.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.io.Serializable;

@Entity
@Table(name = "dragon_caves")
public class DragonCave implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Depth cannot be null")
    @Column(nullable = false)
    private Double depth;

    @Positive(message = "Number of treasures must be greater than 0")
    @Column(name = "number_of_treasures", nullable = false)
    private int numberOfTreasures;

    public DragonCave() {
    }

    public DragonCave(Double depth, int numberOfTreasures) {
        this.depth = depth;
        this.numberOfTreasures = numberOfTreasures;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Double getDepth() {
        return depth;
    }

    public void setDepth(Double depth) {
        this.depth = depth;
    }

    public int getNumberOfTreasures() {
        return numberOfTreasures;
    }

    public void setNumberOfTreasures(int numberOfTreasures) {
        this.numberOfTreasures = numberOfTreasures;
    }
}

