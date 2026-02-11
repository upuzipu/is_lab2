package ru.ifmo.lab1.model;

import jakarta.persistence.Embeddable;
import java.io.Serializable;

@Embeddable
public class Location implements Serializable {
    private int x;
    private int y;
    private float z;

    public Location() {
    }

    public Location(int x, int y, float z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public int getX() {
        return x;
    }

    public void setX(int x) {
        this.x = x;
    }

    public int getY() {
        return y;
    }

    public void setY(int y) {
        this.y = y;
    }

    public float getZ() {
        return z;
    }

    public void setZ(float z) {
        this.z = z;
    }
}

