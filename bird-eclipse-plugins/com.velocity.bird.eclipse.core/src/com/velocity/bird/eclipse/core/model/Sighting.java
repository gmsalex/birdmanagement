package com.velocity.bird.eclipse.core.model;

import java.time.LocalDateTime;

public class Sighting {
    private Long id;
    private Long birdId;
    private String birdName;
    private String location;
    private LocalDateTime dateTime;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Sighting() {
    }

    public Sighting(Long birdId, String location, LocalDateTime dateTime) {
        this.birdId = birdId;
        this.location = location;
        this.dateTime = dateTime;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getBirdId() { return birdId; }
    public void setBirdId(Long birdId) { this.birdId = birdId; }

    public String getBirdName() { return birdName; }
    public void setBirdName(String birdName) { this.birdName = birdName; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public LocalDateTime getDateTime() { return dateTime; }
    public void setDateTime(LocalDateTime dateTime) { this.dateTime = dateTime; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    @Override
    public String toString() {
        return "Sighting{id=" + id + ", birdId=" + birdId + ", birdName='" + birdName
                + "', location='" + location + "', dateTime=" + dateTime + '}';
    }
}
