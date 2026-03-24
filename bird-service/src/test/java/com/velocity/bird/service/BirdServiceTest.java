package com.velocity.bird.service;

import com.velocity.bird.exception.ResourceNotFoundException;
import com.velocity.bird.model.Bird;
import com.velocity.bird.repository.BirdRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BirdServiceTest {

    @Mock
    private BirdRepository birdRepository;

    @InjectMocks
    private BirdService birdService;

    private Bird testBird;

    @BeforeEach
    void setUp() {
        testBird = new Bird("Blue Jay", "Blue", 85.0, 30.0);
        testBird.setId(1L);
    }

    @Test
    void testGetAllBirds() {
        List<Bird> birds = Arrays.asList(testBird, new Bird("Cardinal", "Red", 45.0, 22.0));
        when(birdRepository.findAll()).thenReturn(birds);
        List<Bird> result = birdService.getAllBirds();
        assertEquals(2, result.size());
        verify(birdRepository, times(1)).findAll();
    }

    @Test
    void testGetBirdById_Success() {
        when(birdRepository.findById(1L)).thenReturn(Optional.of(testBird));
        Bird result = birdService.getBirdById(1L);
        assertNotNull(result);
        assertEquals("Blue Jay", result.getName());
        verify(birdRepository, times(1)).findById(1L);
    }

    @Test
    void testGetBirdById_NotFound() {
        when(birdRepository.findById(anyLong())).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> {
            birdService.getBirdById(999L);
        });
        verify(birdRepository, times(1)).findById(999L);
    }

    @Test
    void testCreateBird() {
        when(birdRepository.existsByNameIgnoreCase(anyString())).thenReturn(false);
        when(birdRepository.save(any(Bird.class))).thenReturn(testBird);
        Bird result = birdService.createBird(testBird);
        assertNotNull(result);
        assertEquals("Blue Jay", result.getName());
        verify(birdRepository, times(1)).save(any(Bird.class));
    }

    @Test
    void testUpdateBird() {
        Bird updatedDetails = new Bird("Blue Jay Modified", "Dark Blue", 90.0, 32.0);
        when(birdRepository.findById(1L)).thenReturn(Optional.of(testBird));
        when(birdRepository.save(any(Bird.class))).thenReturn(testBird);
        Bird result = birdService.updateBird(1L, updatedDetails);
        assertNotNull(result);
        verify(birdRepository, times(1)).findById(1L);
        verify(birdRepository, times(1)).save(any(Bird.class));
    }

    @Test
    void testDeleteBird() {
        when(birdRepository.findById(1L)).thenReturn(Optional.of(testBird));
        doNothing().when(birdRepository).delete(any(Bird.class));
        birdService.deleteBird(1L);
        verify(birdRepository, times(1)).findById(1L);
        verify(birdRepository, times(1)).delete(testBird);
    }
}
