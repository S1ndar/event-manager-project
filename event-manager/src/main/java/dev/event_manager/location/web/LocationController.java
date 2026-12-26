package dev.event_manager.location.web;

import dev.event_manager.location.LocationWebMapper;
import dev.event_manager.location.repository.LocationEntity;
import dev.event_manager.location.service.Location;
import dev.event_manager.location.service.LocationService;
import dev.event_manager.location.web.dto.LocationCreateDto;
import dev.event_manager.location.web.dto.LocationResponseDto;
import dev.event_manager.location.web.dto.LocationUpdateDto;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/locations")
@Slf4j
@RequiredArgsConstructor
public class LocationController {
    private final LocationService locationService;
    private final LocationWebMapper locationWebMapper;

    @GetMapping("/{locationId}")
    public ResponseEntity<LocationResponseDto> getLocation(
            @PathVariable @Valid Long locationId
    ) {
        log.info("getLocation {}", locationId);
        Location location = locationService.getLocationById(locationId);
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(locationWebMapper.toResponseDto(location));
    }

    @GetMapping
    public ResponseEntity<List<LocationResponseDto>> getLocations(){
        log.info("getLocations");
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(locationWebMapper.toResponseDtoList(locationService.getAllLocations()));
    }

    @PostMapping
    public ResponseEntity<LocationResponseDto> createLocation(
            @RequestBody @Valid LocationCreateDto locationCreateDto
    ){
        log.info("createLocation {}", locationCreateDto);
        var location = locationService.createLocation(locationWebMapper.toDomain(locationCreateDto));
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(locationWebMapper.toResponseDto(location));
    }

    @PutMapping("/{locationId}")
    public ResponseEntity<LocationResponseDto> updateLocation(
            @PathVariable @Valid Long locationId,
            @RequestBody @Valid LocationUpdateDto locationUpdateDto
    ){
        log.info("updateLocation {} {}", locationId,locationUpdateDto);
        var updatedLocation = locationService
                .updateLocation(locationWebMapper.toUpdateDomain(locationId, locationUpdateDto));
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(locationWebMapper.toResponseDto(updatedLocation));
    }

    @DeleteMapping("/{locationId}")
    public ResponseEntity<Void> deleteLocation(
            @PathVariable @Valid Long locationId
    ){
        log.info("deleteLocation {}", locationId);
        locationService.deleteLocation(locationId);
        return ResponseEntity
                .status(HttpStatus.NO_CONTENT)
                .build();
    }


}
