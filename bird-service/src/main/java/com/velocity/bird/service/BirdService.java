package com.velocity.bird.service;

import com.velocity.bird.model.Bird;
import java.util.List;

public interface BirdService {

    List<Bird> getAllBirds();

    Bird getBirdById(Long id);

    Bird createBird(Bird bird);

    Bird updateBird(Long id, Bird birdDetails);

    void deleteBird(Long id);

    List<Bird> searchBirds(String name, String color);
}
