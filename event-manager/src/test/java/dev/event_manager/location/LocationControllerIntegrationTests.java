package dev.event_manager.location;

import dev.event_manager.AbstractTest;
import dev.event_manager.location.repository.LocationRepository;
import dev.event_manager.location.service.Location;
import dev.event_manager.location.service.LocationService;
import dev.event_manager.location.web.dto.LocationCreateDto;
import dev.event_manager.location.web.dto.LocationUpdateDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class LocationControllerIntegrationTests extends AbstractTest {

    @Autowired
    private LocationService locationService;
    @Autowired
    private LocationRepository locationRepository;

    @BeforeEach
    void cleanDatabase() {
        locationRepository.deleteAll();
    }

    @Test
    void shouldCreateLocationAndSaveToDatabase() throws Exception {
        LocationCreateDto dummyDto = new LocationCreateDto(
                "some-location",
                "some-address",
                10,
                "some-description"
        );

        String responseJson = mockMvc.perform(post("/locations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dummyDto))
                )       .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value(dummyDto.name()))
                .andExpect(jsonPath("$.address").value(dummyDto.address()))
                .andExpect(jsonPath("$.capacity").value(dummyDto.capacity()))
                .andReturn().getResponse().getContentAsString();

        Long id = objectMapper.readTree(responseJson).get("id").asLong();

        mockMvc.perform(get("/locations/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value(dummyDto.name()))
                .andExpect(jsonPath("$.address").value(dummyDto.address()))
                .andExpect(jsonPath("$.capacity").value(dummyDto.capacity()));
    }

    @Test
    void shouldDeleteLocation() throws Exception {
        Location locationToDelete = createDummyLocation();

        mockMvc.perform(delete("/locations/{id}", locationToDelete.getId()))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/locations/{id}", locationToDelete.getId()))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldUpdateLocationAndSaveToDatabase() throws Exception {
        Location locationToUpdate = createDummyLocation();

        LocationUpdateDto dummyDto = new LocationUpdateDto(
                "updated-location",
                "updated-address",
                100,
                "updated-description"
        );

        mockMvc.perform(put("/locations/{id}",locationToUpdate.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dummyDto))
                )       .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value(dummyDto.name()))
                .andExpect(jsonPath("$.address").value(dummyDto.address()))
                .andExpect(jsonPath("$.capacity").value(dummyDto.capacity()))
                .andExpect(jsonPath("$.description").value(dummyDto.description()));

        mockMvc.perform(get("/locations/{id}", locationToUpdate.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value(dummyDto.name()))
                .andExpect(jsonPath("$.address").value(dummyDto.address()))
                .andExpect(jsonPath("$.capacity").value(dummyDto.capacity()))
                .andExpect(jsonPath("$.description").value(dummyDto.description()));
    }

    @Test
    void shouldThrowNoFoundLocation() throws Exception {
        mockMvc.perform(get("/locations/{id}", 1))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldThrowValidationError() throws Exception {
        String invalidJson = """
            {
                "address": "some-address",
                "capacity": 1
            }
            """;
        mockMvc.perform(post("/locations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson)
                )       .andExpect(status().isBadRequest())
                        .andExpect(jsonPath("$.message").exists());
    }

    private Location createDummyLocation() {
        return locationService.createLocation(
                new Location(
                        null,
                        "some-location",
                        "some-address",
                        10,
                        "some-description"
                ));
    }
}
