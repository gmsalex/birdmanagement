package com.velocity.bird.controller;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.velocity.bird.model.Bird;
import com.velocity.bird.repository.BirdRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class BirdControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private BirdRepository birdRepository;

    @BeforeEach
    void setUp() {
        birdRepository.deleteAll();
    }

    @Test
    void testGetAllBirds() throws Exception {
        Bird bird1 = new Bird("Blue Jay", "Blue", 85.0, 30.0);
        Bird bird2 = new Bird("Cardinal", "Red", 45.0, 22.0);
        birdRepository.save(bird1);
        birdRepository.save(bird2);

        mockMvc.perform(get("/api/birds"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON))
            .andExpect(jsonPath("$", hasSize(2)))
            .andExpect(jsonPath("$[0].name", is("Blue Jay")))
            .andExpect(jsonPath("$[1].name", is("Cardinal")));
    }

    @Test
    void testGetBirdById() throws Exception {
        Bird bird = new Bird("Blue Jay", "Blue", 85.0, 30.0);
        Bird savedBird = birdRepository.save(bird);

        mockMvc.perform(get("/api/birds/" + savedBird.getId()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name", is("Blue Jay")))
            .andExpect(jsonPath("$.color", is("Blue")))
            .andExpect(jsonPath("$.weight", is(85.0)))
            .andExpect(jsonPath("$.height", is(30.0)));
    }

    @Test
    void testGetBirdById_NotFound() throws Exception {
        mockMvc.perform(get("/api/birds/999"))
            .andExpect(status().isNotFound());
    }

    @Test
    void testCreateBird() throws Exception {
        String birdJson = "{\"name\":\"Sparrow\",\"color\":\"Brown\",\"weight\":25.0,\"height\":15.0}";

        mockMvc.perform(post("/api/birds")
                .contentType(MediaType.APPLICATION_JSON)
                .content(birdJson))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.name", is("Sparrow")))
            .andExpect(jsonPath("$.color", is("Brown")))
            .andExpect(jsonPath("$.id", notNullValue()));
    }

    @Test
    void testCreateBird_InvalidData() throws Exception {
        String invalidBirdJson = "{\"name\":\"\",\"color\":\"Brown\",\"weight\":-5.0,\"height\":15.0}";

        mockMvc.perform(post("/api/birds")
                .contentType(MediaType.APPLICATION_JSON)
                .content(invalidBirdJson))
            .andExpect(status().isBadRequest());
    }

    @Test
    void testUpdateBird() throws Exception {
        Bird bird = new Bird("Blue Jay", "Blue", 85.0, 30.0);
        Bird savedBird = birdRepository.save(bird);

        String updatedBirdJson = "{\"name\":\"Blue Jay Modified\",\"color\":\"Dark Blue\",\"weight\":90.0,\"height\":32.0}";

        mockMvc.perform(put("/api/birds/" + savedBird.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(updatedBirdJson))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name", is("Blue Jay Modified")))
            .andExpect(jsonPath("$.color", is("Dark Blue")))
            .andExpect(jsonPath("$.weight", is(90.0)));
    }

    @Test
    void testDeleteBird() throws Exception {
        Bird bird = new Bird("Blue Jay", "Blue", 85.0, 30.0);
        Bird savedBird = birdRepository.save(bird);

        mockMvc.perform(delete("/api/birds/" + savedBird.getId()))
            .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/birds/" + savedBird.getId()))
            .andExpect(status().isNotFound());
    }

    @Test
    void testSearchBirdsByName() throws Exception {
        Bird bird1 = new Bird("Blue Jay", "Blue", 85.0, 30.0);
        Bird bird2 = new Bird("Blue Tit", "Blue", 11.0, 12.0);
        Bird bird3 = new Bird("Cardinal", "Red", 45.0, 22.0);
        birdRepository.save(bird1);
        birdRepository.save(bird2);
        birdRepository.save(bird3);

        mockMvc.perform(get("/api/birds/search?name=Blue"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(2)))
            .andExpect(jsonPath("$[*].name", containsInAnyOrder("Blue Jay", "Blue Tit")));
    }

    @Test
    void testSearchBirdsByColor() throws Exception {
        Bird bird1 = new Bird("Blue Jay", "Blue", 85.0, 30.0);
        Bird bird2 = new Bird("Cardinal", "Red", 45.0, 22.0);
        birdRepository.save(bird1);
        birdRepository.save(bird2);

        mockMvc.perform(get("/api/birds/search?color=Blue"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(1)))
            .andExpect(jsonPath("$[0].color", is("Blue")));
    }
}
