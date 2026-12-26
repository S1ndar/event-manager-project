package dev.event_manager.location.service;

import dev.event_manager.location.LocationPersistenceMapper;
import dev.event_manager.location.repository.LocationEntity;
import dev.event_manager.location.repository.LocationRepository;
import jakarta.persistence.EntityExistsException;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

@Slf4j
@Service
@RequiredArgsConstructor
public class LocationService {
    private final LocationRepository locationRepository;
    private final LocationPersistenceMapper locationPersistenceMapper;

    public Location getLocationById(Long id){
        log.info("getLocationById {}", id);
        LocationEntity locationEntity = locationRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(String.format("Location with id %s not found", id)));
        return locationPersistenceMapper.toDomain(locationEntity);
    }

    @Transactional
    public Location createLocation(Location location){
        log.info("createLocation {}", location);
        if(locationRepository.existsByName(location.getName())){
            throw new EntityExistsException(String.format("Location with name %s already exists", location.getName()));
        }
        LocationEntity locationEntity = locationPersistenceMapper.toEntity(location);
        return locationPersistenceMapper.toDomain(locationRepository.save(locationEntity));
    }

    @Transactional
    public Location updateLocation(Location location){
        log.info("updateLocation {}", location);
        LocationEntity locationEntity = locationRepository.findById(location.getId())
                .orElseThrow(() -> new EntityNotFoundException(String.format("Location with id %s not found", location.getId())));

        boolean isNameChanged = !Objects.equals(locationEntity.getName(), location.getName());
        if (isNameChanged && locationRepository.existsByName(location.getName())) {
            throw new EntityExistsException(
                    String.format("Location with name %s already exists", location.getName())
            );
        }
        Location locationUpdated = locationPersistenceMapper.toDomain(locationEntity)
                .updateDetails(
                        location.getName(),
                        location.getAddress(),
                        location.getCapacity(),
                        location.getDescription()
                );

        locationPersistenceMapper.updateLocation(locationUpdated,locationEntity);
        return locationUpdated;
    }

    @Transactional
    public void deleteLocation(Long id){
        log.info("deleteLocation {}", id);
        if(!locationRepository.existsById(id)){
            throw new EntityNotFoundException(String.format("Location with id %s not found", id));
        }
        locationRepository.deleteById(id);
    }

    public List<Location> getAllLocations(){
        log.info("getAllLocations");
        return locationRepository.findAll().stream()
                .map(locationPersistenceMapper::toDomain)
                .toList();
    }


}
