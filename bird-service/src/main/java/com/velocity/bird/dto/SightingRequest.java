package com.velocity.bird.dto;

import java.time.LocalDateTime;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import lombok.Data;

/**
 * Data Transfer Object for creating/updating sightings
 */
@Data
public class SightingRequest {

    @NotNull(message = "Bird ID is required")
    private Long birdId;

    @NotBlank(message = "Location is required")
    private String location;

    @NotNull(message = "Date and time are required")
    private LocalDateTime dateTime;
}
