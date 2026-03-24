package com.velocity.bird.service;

import com.velocity.bird.exception.ResourceNotFoundException;
import com.velocity.bird.model.Bird;
import com.velocity.bird.repository.BirdRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class BirdServiceImpl implements BirdService {

    private final BirdRepository birdRepository;

    @Override
    public List<Bird> getAllBirds() {
        return birdRepository.findAll();
    }

    @Override
    public Bird getBirdById(Long id) {
        return birdRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Bird not found with id: " + id));
    }

    @Override
    public Bird createBird(Bird bird) {
        return birdRepository.save(bird);
    }

    @Transactional
    @Override
    public Bird updateBird(Long id, Bird birdDetails) {
        Bird bird = getBirdById(id);
        bird.setName(birdDetails.getName());
        bird.setColor(birdDetails.getColor());
        bird.setWeight(birdDetails.getWeight());
        bird.setHeight(birdDetails.getHeight());
        return bird;
    }

    @Override
    public void deleteBird(Long id) {
        Bird bird = getBirdById(id);
        birdRepository.delete(bird);
    }

    @Override
    public List<Bird> searchBirds(String name, String color) {
        return birdRepository.searchBirds(name, color);
    }
}
