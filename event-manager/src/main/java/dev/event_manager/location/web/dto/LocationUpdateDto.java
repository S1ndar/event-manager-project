package dev.event_manager.location.web.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record LocationUpdateDto(
        @NotBlank(message = "Location name must not be blank")
        String name,

        @NotBlank(message = "Location address must not be blank")
        String address,

        @NotNull(message = "Location capacity is required")
        @Min(value = 5, message = "Location capacity must be at least 5")
        Integer capacity,

        String description
) {
}

