package com.velocity.bird.service;

import com.velocity.bird.dto.SightingRequest;
import com.velocity.bird.dto.SightingResponse;
import com.velocity.bird.exception.ResourceNotFoundException;
import com.velocity.bird.model.Bird;
import com.velocity.bird.model.Sighting;
import com.velocity.bird.repository.SightingRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service layer for Sighting operations. Handles business logic and coordinates with the
 * repository.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class SightingServiceImpl implements SightingService {

    private final SightingRepository sightingRepository;
    private final BirdService birdService;

    /**
     * Get all sightings
     */
    @Transactional
    public List<SightingResponse> getAllSightings() {
        return sightingRepository.findAll().stream()
            .map(this::convertToResponse)
            .collect(Collectors.toList());
    }

    /**
     * Get sighting by ID
     */
    @Transactional
    public SightingResponse getSightingById(Long id) {
        Sighting sighting = sightingRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Sighting not found with id: " + id));
        return convertToResponse(sighting);
    }

    /**
     * Create a new sighting
     */
    @Transactional
    public SightingResponse createSighting(SightingRequest request) {
        Bird bird = birdService.getBirdById(request.getBirdId());

        Sighting sighting = new Sighting();
        sighting.setBird(bird);
        sighting.setLocation(request.getLocation());
        sighting.setDateTime(request.getDateTime());

        Sighting savedSighting = sightingRepository.save(sighting);
        return convertToResponse(savedSighting);
    }

    /**
     * Update an existing sighting
     */
    @Transactional
    public SightingResponse updateSighting(Long id, SightingRequest request) {
        Sighting sighting = sightingRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Sighting not found with id: " + id));

        if (!Objects.equals(sighting.getBird().getId(), request.getBirdId())) {
            Bird newBird = birdService.getBirdById(request.getBirdId());
            sighting.setBird(newBird);
        }
        sighting.setLocation(request.getLocation());
        sighting.setDateTime(request.getDateTime());
        Sighting updatedSighting = sightingRepository.save(sighting);
        return convertToResponse(updatedSighting);
    }

    /**
     * Delete a sighting
     */
    @Transactional
    public void deleteSighting(Long id) {
        Sighting sighting = sightingRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Sighting not found with id: " + id));
        sightingRepository.delete(sighting);
    }

    /**
     * Get sightings for a specific bird
     */
    @Transactional
    public List<SightingResponse> getSightingsByBirdId(Long birdId) {
        birdService.getBirdById(birdId);
        return sightingRepository.findByBirdId(birdId).stream()
            .map(this::convertToResponse)
            .collect(Collectors.toList());
    }

    /**
     * Search sightings with multiple criteria
     */
    @Transactional
    public List<SightingResponse> searchSightings(Long birdId, String location,
        LocalDateTime startDate, LocalDateTime endDate) {
        return sightingRepository.searchSightings(birdId, location, startDate, endDate).stream()
            .map(this::convertToResponse)
            .collect(Collectors.toList());
    }

    /**
     * Convert Sighting entity to SightingResponse DTO
     */
    private SightingResponse convertToResponse(Sighting sighting) {
        SightingResponse response = new SightingResponse();
        response.setId(sighting.getId());
        response.setBirdId(sighting.getBird().getId());
        response.setBirdName(sighting.getBird().getName());
        response.setLocation(sighting.getLocation());
        response.setDateTime(sighting.getDateTime());
        response.setCreatedAt(sighting.getCreatedAt());
        response.setUpdatedAt(sighting.getUpdatedAt());
        return response;
    }
}
