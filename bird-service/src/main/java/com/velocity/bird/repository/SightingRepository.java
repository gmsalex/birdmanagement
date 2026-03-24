package com.velocity.bird.repository;

import com.velocity.bird.model.Sighting;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Repository interface for Sighting entity. Provides CRUD operations and custom queries.
 */
@Repository
public interface SightingRepository extends JpaRepository<Sighting, Long> {

    /**
     * Find all sightings for a specific bird
     */
    List<Sighting> findByBirdId(Long birdId);

    /**
     * Find sightings by bird ID, location, and date range
     */
    @Query("SELECT s FROM Sighting s WHERE " +
        "(:birdId IS NULL OR s.bird.id = :birdId) AND " +
        "(:location IS NULL OR LOWER(s.location) LIKE LOWER(CONCAT('%', :location, '%'))) AND " +
        "(:startDate IS NULL OR s.dateTime >= :startDate) AND " +
        "(:endDate IS NULL OR s.dateTime <= :endDate)")
    List<Sighting> searchSightings(
        @Param("birdId") Long birdId,
        @Param("location") String location,
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate
    );
}
