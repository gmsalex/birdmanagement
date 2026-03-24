package com.velocity.bird.service;

import com.velocity.bird.dto.SightingRequest;
import com.velocity.bird.dto.SightingResponse;
import java.time.LocalDateTime;
import java.util.List;

public interface SightingService {

    /**
     * Get all sightings
     */
    List<SightingResponse> getAllSightings();

    /**
     * Get sighting by ID
     */
    SightingResponse getSightingById(Long id);

    /**
     * Create a new sighting
     */
    SightingResponse createSighting(SightingRequest request);

    /**
     * Update an existing sighting
     */
    SightingResponse updateSighting(Long id, SightingRequest request);

    /**
     * Delete a sighting
     */
    void deleteSighting(Long id);

    /**
     * Get sightings for a specific bird
     */
    List<SightingResponse> getSightingsByBirdId(Long birdId);

    /**
     * Search sightings with multiple criteria
     */
    List<SightingResponse> searchSightings(Long birdId, String location, LocalDateTime startDate,
        LocalDateTime endDate);

}