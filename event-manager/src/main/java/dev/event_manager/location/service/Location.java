package dev.event_manager.location.service;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.ToString;

@Getter
@ToString
@AllArgsConstructor
public class Location {

    private final Long id;

    private String name;
    private String address;
    private Integer capacity;
    private String description;

    public Location updateDetails(
            String name,
            String address,
            Integer capacity,
            String description) {
        this.name = name;
        this.address = address;
        this.capacity = capacity;
        this.description = description;
        return this;
    }
}
