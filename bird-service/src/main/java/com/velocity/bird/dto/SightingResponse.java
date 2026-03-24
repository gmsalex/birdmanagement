package com.velocity.bird.dto;

import java.time.LocalDateTime;
import lombok.Data;

@Data
public class SightingResponse {

    private Long id;
    private Long birdId;
    private String birdName;
    private String location;
    private LocalDateTime dateTime;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
