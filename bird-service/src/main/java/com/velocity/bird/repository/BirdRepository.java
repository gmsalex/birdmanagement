package com.velocity.bird.repository;

import com.velocity.bird.model.Bird;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface BirdRepository extends JpaRepository<Bird, Long> {

    /**
     * Find birds by name and color
     */
    @Query("SELECT b FROM Bird b WHERE " +
        "(:name IS NULL OR LOWER(b.name) LIKE LOWER(CONCAT('%', :name, '%'))) AND " +
        "(:color IS NULL OR LOWER(b.color) LIKE LOWER(CONCAT('%', :color, '%')))")
    List<Bird> searchBirds(@Param("name") String name, @Param("color") String color);

    /**
     * Check if a bird with the given name exists
     */
    boolean existsByNameIgnoreCase(String name);
}
