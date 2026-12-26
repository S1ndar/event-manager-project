package dev.event_manager.location.web.dto;

public record LocationResponseDto(
        Long id,
        String name,
        String address,
        Integer capacity,
        String description
) {
}
