package com.velocity.bird.controller;

import com.velocity.bird.dto.SightingRequest;
import com.velocity.bird.dto.SightingResponse;
import com.velocity.bird.service.SightingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.LocalDateTime;
import java.util.List;
import javax.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/sightings")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Sightings", description = "Bird sighting management API")
public class SightingController {

    private final SightingService sightingService;

    @Operation(summary = "Get all sightings", description = "Retrieve a list of all bird sightings")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved list")
    @GetMapping
    public List<SightingResponse> getAllSightings() {
        return sightingService.getAllSightings();
    }

    @Operation(summary = "Get sighting by ID", description = "Retrieve a specific sighting by its ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved sighting"),
        @ApiResponse(responseCode = "404", description = "Sighting not found")
    })
    @GetMapping("/{id}")
    public SightingResponse getSightingById(
        @Parameter(description = "ID of the sighting to retrieve") @PathVariable Long id) {
        return sightingService.getSightingById(id);
    }

    @Operation(summary = "Create a new sighting", description = "Record a new bird sighting")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Sighting created successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid input"),
        @ApiResponse(responseCode = "404", description = "Bird not found")
    })
    @PostMapping
    public ResponseEntity<SightingResponse> createSighting(
        @Valid @RequestBody SightingRequest request) {
        SightingResponse createdSighting = sightingService.createSighting(request);
        return new ResponseEntity<>(createdSighting, HttpStatus.CREATED);
    }

    @Operation(summary = "Update a sighting", description = "Update an existing sighting")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Sighting updated successfully"),
        @ApiResponse(responseCode = "404", description = "Sighting or bird not found"),
        @ApiResponse(responseCode = "400", description = "Invalid input")
    })
    @PutMapping("/{id}")
    public ResponseEntity<SightingResponse> updateSighting(
        @Parameter(description = "ID of the sighting to update") @PathVariable Long id,
        @Valid @RequestBody SightingRequest request) {
        SightingResponse updatedSighting = sightingService.updateSighting(id, request);
        return ResponseEntity.ok(updatedSighting);
    }

    @Operation(summary = "Delete a sighting", description = "Remove a sighting from the system")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Sighting deleted successfully"),
        @ApiResponse(responseCode = "404", description = "Sighting not found")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSighting(
        @Parameter(description = "ID of the sighting to delete") @PathVariable Long id) {
        sightingService.deleteSighting(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Get sightings for a bird", description = "Retrieve all sightings for a specific bird")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved sightings"),
        @ApiResponse(responseCode = "404", description = "Bird not found")
    })
    @GetMapping("/bird/{birdId}")
    public List<SightingResponse> getSightingsByBirdId(
        @Parameter(description = "ID of the bird") @PathVariable Long birdId) {
        return sightingService.getSightingsByBirdId(birdId);
    }

    @Operation(summary = "Search sightings", description = "Search sightings by bird, location, and/or date range")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved matching sightings")
    @GetMapping("/search")
    public List<SightingResponse> searchSightings(
        @RequestParam(required = false) Long birdId,
        @RequestParam(required = false) String location,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to) {
        boolean hasFilters = birdId != null || location != null || from != null || to != null;
        return hasFilters
            ? sightingService.searchSightings(birdId, location, from, to)
            : sightingService.getAllSightings();
    }
}
