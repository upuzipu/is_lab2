package ru.ifmo.lab1.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import java.io.Serializable;

@Entity
@Table(name = "dragon_heads")
public class DragonHead implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Size cannot be null")
    @Column(nullable = false)
    private Double size;

    @Column(name = "eyes_count", nullable = false)
    private long eyesCount;

    public DragonHead() {
    }

    public DragonHead(Double size, long eyesCount) {
        this.size = size;
        this.eyesCount = eyesCount;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Double getSize() {
        return size;
    }

    public void setSize(Double size) {
        this.size = size;
    }

    public long getEyesCount() {
        return eyesCount;
    }

    public void setEyesCount(long eyesCount) {
        this.eyesCount = eyesCount;
    }
}

