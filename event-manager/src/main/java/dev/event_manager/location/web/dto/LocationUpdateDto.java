package dev.event_manager.location.web.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record LocationUpdateDto(
        @NotBlank(message = "Location name must not be blank")
        @Size(max = 255, message = "Location name must not exceed 255 characters")
        String name,

        @NotBlank(message = "Location address must not be blank")
        @Size(max = 255, message = "Location address must not exceed 255 characters")
        String address,

        @NotNull(message = "Location capacity is required")
        @Min(value = 5, message = "Location capacity must be at least 5")
        Integer capacity,

        String description
) {
}
