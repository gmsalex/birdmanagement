package com.velocity.bird.eclipse.core.model;

import java.time.LocalDateTime;

public class Bird {
    private Long id;
    private String name;
    private String color;
    private Double weight;
    private Double height;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Bird() {
    }

    public Bird(String name, String color, Double weight, Double height) {
        this.name = name;
        this.color = color;
        this.weight = weight;
        this.height = height;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }

    public Double getWeight() { return weight; }
    public void setWeight(Double weight) { this.weight = weight; }

    public Double getHeight() { return height; }
    public void setHeight(Double height) { this.height = height; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    @Override
    public String toString() {
        return "Bird{id=" + id + ", name='" + name + "', color='" + color
                + "', weight=" + weight + ", height=" + height + '}';
    }
}
