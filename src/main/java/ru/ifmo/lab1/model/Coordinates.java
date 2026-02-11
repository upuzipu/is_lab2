package ru.ifmo.lab1.model;

import jakarta.persistence.Embeddable;
import java.io.Serializable;

@Embeddable
public class Coordinates implements Serializable {
    private float x;
    private int y;

    public Coordinates() {
    }

    public Coordinates(float x, int y) {
        this.x = x;
        this.y = y;
    }

    public float getX() {
        return x;
    }

    public void setX(float x) {
        this.x = x;
    }

    public int getY() {
        return y;
    }

    public void setY(int y) {
        this.y = y;
    }
}

