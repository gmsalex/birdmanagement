package com.velocity.bird.controller;

import com.velocity.bird.model.Bird;
import com.velocity.bird.service.BirdService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import javax.validation.Valid;
import lombok.RequiredArgsConstructor;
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
@RequestMapping("/api/birds")
@RequiredArgsConstructor
@Tag(name = "Birds", description = "Bird management API")
public class BirdController {

    private final BirdService birdService;

    @Operation(summary = "Get all birds", description = "Retrieve a list of all birds in the system")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved list")
    @GetMapping
    public List<Bird> getAllBirds() {
        return birdService.getAllBirds();
    }

    @Operation(summary = "Get bird by ID", description = "Retrieve a specific bird by its ID")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved bird"),
        @ApiResponse(responseCode = "404", description = "Bird not found")
    })
    @GetMapping("/{id}")
    public Bird getBirdById(
        @Parameter(description = "ID of the bird") @PathVariable Long id) {
        return birdService.getBirdById(id);
    }

    @Operation(summary = "Create a new bird", description = "Add a new bird to the system")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Bird created successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid input")
    })
    @PostMapping
    public ResponseEntity<Bird> createBird(@Valid @RequestBody Bird bird) {
        Bird createdBird = birdService.createBird(bird);
        return new ResponseEntity<>(createdBird, HttpStatus.CREATED);
    }

    @Operation(summary = "Update a bird", description = "Update an existing bird's information")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Bird updated successfully"),
        @ApiResponse(responseCode = "404", description = "Bird not found"),
        @ApiResponse(responseCode = "400", description = "Invalid input")
    })
    @PutMapping("/{id}")
    public Bird updateBird(
        @Parameter(description = "ID of the bird to update") @PathVariable Long id,
        @Valid @RequestBody Bird bird) {
        return birdService.updateBird(id, bird);
    }

    @Operation(summary = "Delete a bird", description = "Remove a bird from the system")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Bird deleted successfully"),
        @ApiResponse(responseCode = "404", description = "Bird not found")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBird(
        @Parameter(description = "ID of the bird to delete") @PathVariable Long id) {
        birdService.deleteBird(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Search birds", description = "Search birds by name and/or color")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved matching birds")
    @GetMapping("/search")
    public List<Bird> searchBirds(
        @Parameter(description = "Bird name to search for") @RequestParam(required = false) String name,
        @Parameter(description = "Bird color to search for") @RequestParam(required = false) String color) {
        return birdService.searchBirds(name, color);
    }
}
