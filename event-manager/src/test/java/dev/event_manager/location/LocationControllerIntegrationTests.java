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

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;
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
    void shouldCreateLocationWithCapacityFromOpenApiExample() throws Exception {
        LocationCreateDto dummyDto = new LocationCreateDto(
                "Ледовый дворец",
                "г. СПб, Пятилеток 1",
                12300,
                "Спортивно-концертный комплекс в Санкт-Петербурге"
        );

        mockMvc.perform(post("/locations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dummyDto))
                )
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.capacity").value(12300));
    }

    @Test
    void shouldReturnAllLocations() throws Exception {
        createDummyLocation("first-location");
        createDummyLocation("second-location");

        mockMvc.perform(get("/locations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].name", containsInAnyOrder("first-location", "second-location")));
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
                20000,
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
    void shouldClearDescriptionWhenUpdateSendsNull() throws Exception {
        Location locationToUpdate = createDummyLocation();
        LocationUpdateDto updateDto = new LocationUpdateDto(
                "updated-location",
                "updated-address",
                100,
                null
        );

        mockMvc.perform(put("/locations/{id}", locationToUpdate.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateDto))
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.description").value(nullValue()));

        mockMvc.perform(get("/locations/{id}", locationToUpdate.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.description").value(nullValue()));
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
                        .andExpect(jsonPath("$.message").value("Validation error"))
                        .andExpect(jsonPath("$.detailedMessage").value(containsString("name")))
                        .andExpect(jsonPath("$.detailedMessage").value(containsString("capacity")))
                        .andExpect(jsonPath("$.dateTime").isString());
    }

    @Test
    void shouldRejectCapacityBelowMinimum() throws Exception {
        String invalidJson = """
                {
                    "name": "some-location",
                    "address": "some-address",
                    "capacity": 4
                }
                """;

        mockMvc.perform(post("/locations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson)
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation error"))
                .andExpect(jsonPath("$.detailedMessage").value(containsString("capacity")));
    }

    @Test
    void shouldRejectNameLongerThanDatabaseColumn() throws Exception {
        LocationCreateDto dto = new LocationCreateDto(
                "a".repeat(256),
                "some-address",
                10,
                null
        );

        mockMvc.perform(post("/locations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto))
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detailedMessage").value(containsString("name")));
    }

    @Test
    void shouldRejectAddressLongerThanDatabaseColumn() throws Exception {
        LocationCreateDto dto = new LocationCreateDto(
                "some-location",
                "a".repeat(256),
                10,
                null
        );

        mockMvc.perform(post("/locations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto))
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detailedMessage").value(containsString("address")));
    }

    @Test
    void shouldRejectDuplicateNameOnCreate() throws Exception {
        createDummyLocation("duplicate-location");
        LocationCreateDto dto = new LocationCreateDto(
                "duplicate-location",
                "other-address",
                10,
                null
        );

        mockMvc.perform(post("/locations")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto))
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Conflict"));
    }

    @Test
    void shouldRejectDuplicateNameOnUpdate() throws Exception {
        Location first = createDummyLocation("first-location");
        createDummyLocation("second-location");
        LocationUpdateDto dto = new LocationUpdateDto(
                "second-location",
                "some-address",
                10,
                null
        );

        mockMvc.perform(put("/locations/{id}", first.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto))
                )
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Conflict"));
    }

    @Test
    void shouldReturnBadRequestForNonNumericLocationId() throws Exception {
        mockMvc.perform(get("/locations/not-a-number"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Type mismatch"));
    }

    @Test
    void shouldReturnNotFoundForUnknownUrl() throws Exception {
        mockMvc.perform(get("/does-not-exist"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Resource not found"));
    }

    @Test
    void shouldReturnMethodNotAllowedForUnsupportedMethod() throws Exception {
        mockMvc.perform(patch("/locations/1"))
                .andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.message").value("Method not allowed"));
    }

    @Test
    void shouldReturnUnsupportedMediaTypeForUnsupportedContentType() throws Exception {
        mockMvc.perform(post("/locations")
                        .contentType(MediaType.TEXT_PLAIN)
                        .content("{}")
                )
                .andExpect(status().isUnsupportedMediaType())
                .andExpect(jsonPath("$.message").value("Unsupported media type"));
    }

    private Location createDummyLocation() {
        return createDummyLocation("some-location");
    }

    private Location createDummyLocation(String name) {
        return locationService.createLocation(
                new Location(
                        null,
                        name,
                        "some-address",
                        10,
                        "some-description"
                ));
    }
}
