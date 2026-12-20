package dev.event_manager.location;

import dev.event_manager.location.repository.LocationEntity;
import dev.event_manager.location.repository.LocationRepository;
import dev.event_manager.location.service.Location;
import dev.event_manager.location.service.LocationService;
import jakarta.persistence.EntityExistsException;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LocationServiceJUnitTests {

    @Mock
    private LocationRepository locationRepository;

    @Mock
    private LocationPersistenceMapper locationPersistenceMapper;

    @InjectMocks
    private LocationService locationService;

    @Test
    void getLocationById_shouldReturnLocation_whenExists() {
        Long id = 1L;
        LocationEntity entity = new LocationEntity();
        Location expected = mock(Location.class);

        when(locationRepository.findById(id)).thenReturn(Optional.of(entity));
        when(locationPersistenceMapper.toDomain(entity)).thenReturn(expected);

        Location result = locationService.getLocationById(id);

        assertEquals(expected, result);
        verify(locationRepository).findById(id);
    }

    @Test
    void getLocationById_shouldThrowNotFound_whenNotExists() {
        Long id = 1L;
        when(locationRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> locationService.getLocationById(id));
        verifyNoInteractions(locationPersistenceMapper);
    }

    @Test
    void createLocation_shouldSaveAndReturnLocation_whenNameIsUnique() {
        Location input = mock(Location.class);
        when(input.getName()).thenReturn("Main Hall");

        LocationEntity entity = new LocationEntity();
        LocationEntity savedEntity = new LocationEntity();
        Location expected = mock(Location.class);

        when(locationRepository.existsByName("Main Hall")).thenReturn(false);
        when(locationPersistenceMapper.toEntity(input)).thenReturn(entity);
        when(locationRepository.save(entity)).thenReturn(savedEntity);
        when(locationPersistenceMapper.toDomain(savedEntity)).thenReturn(expected);

        Location result = locationService.createLocation(input);

        assertEquals(expected, result);
        verify(locationRepository).save(entity);
    }

    @Test
    void createLocation_shouldThrowEntityExists_whenNameAlreadyExists() {
        Location input = mock(Location.class);
        when(input.getName()).thenReturn("Main Hall");
        when(locationRepository.existsByName("Main Hall")).thenReturn(true);

        assertThrows(EntityExistsException.class, () -> locationService.createLocation(input));
        verify(locationRepository, never()).save(any());
    }

    @Test
    void updateLocation_shouldUpdateAndReturnLocation_whenNameChangedAndUnique() {
        Long id = 1L;
        Location input = mock(Location.class);
        when(input.getId()).thenReturn(id);
        when(input.getName()).thenReturn("New Hall");
        when(input.getAddress()).thenReturn("New Address");
        when(input.getCapacity()).thenReturn(100);
        when(input.getDescription()).thenReturn("New Desc");

        LocationEntity entity = new LocationEntity();
        entity.setName("Old Hall");

        Location domainFromEntity = mock(Location.class);
        Location updatedDomain = mock(Location.class);

        when(locationRepository.findById(id)).thenReturn(Optional.of(entity));
        when(locationRepository.existsByName("New Hall")).thenReturn(false);
        when(locationPersistenceMapper.toDomain(entity)).thenReturn(domainFromEntity);
        when(domainFromEntity.updateDetails("New Hall", "New Address", 100, "New Desc"))
                .thenReturn(updatedDomain);

        Location result = locationService.updateLocation(input);

        assertEquals(updatedDomain, result);
        verify(locationPersistenceMapper).updateLocation(updatedDomain, entity);
    }

    @Test
    void updateLocation_shouldNotCheckNameUniqueness_whenNameNotChanged() {
        Long id = 1L;
        Location input = mock(Location.class);
        when(input.getId()).thenReturn(id);
        when(input.getName()).thenReturn("Same Hall");
        when(input.getAddress()).thenReturn("Address");
        when(input.getCapacity()).thenReturn(50);
        when(input.getDescription()).thenReturn("Desc");

        LocationEntity entity = new LocationEntity();
        entity.setName("Same Hall");

        Location domainFromEntity = mock(Location.class);
        Location updatedDomain = mock(Location.class);

        when(locationRepository.findById(id)).thenReturn(Optional.of(entity));
        when(locationPersistenceMapper.toDomain(entity)).thenReturn(domainFromEntity);
        when(domainFromEntity.updateDetails("Same Hall", "Address", 50, "Desc"))
                .thenReturn(updatedDomain);

        Location result = locationService.updateLocation(input);

        assertEquals(updatedDomain, result);
        verify(locationRepository, never()).existsByName(any());
        verify(locationPersistenceMapper).updateLocation(updatedDomain, entity);
    }

    @Test
    void updateLocation_shouldThrowNotFound_whenIdNotExists() {
        Long id = 1L;
        Location input = mock(Location.class);
        when(input.getId()).thenReturn(id);
        when(locationRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> locationService.updateLocation(input));
        verifyNoInteractions(locationPersistenceMapper);
    }

    @Test
    void updateLocation_shouldThrowEntityExists_whenNewNameAlreadyTaken() {
        Long id = 1L;
        Location input = mock(Location.class);
        when(input.getId()).thenReturn(id);
        when(input.getName()).thenReturn("Taken Hall");

        LocationEntity entity = new LocationEntity();
        entity.setName("Old Hall");

        when(locationRepository.findById(id)).thenReturn(Optional.of(entity));
        when(locationRepository.existsByName("Taken Hall")).thenReturn(true);

        assertThrows(EntityExistsException.class, () -> locationService.updateLocation(input));
        verifyNoInteractions(locationPersistenceMapper);
    }

    @Test
    void deleteLocation_shouldDelete_whenExists() {
        Long id = 1L;
        when(locationRepository.existsById(id)).thenReturn(true);

        locationService.deleteLocation(id);

        verify(locationRepository).deleteById(id);
    }

    @Test
    void deleteLocation_shouldThrowNotFound_whenNotExists() {
        Long id = 1L;
        when(locationRepository.existsById(id)).thenReturn(false);

        assertThrows(EntityNotFoundException.class, () -> locationService.deleteLocation(id));
        verify(locationRepository, never()).deleteById(any());
    }

    @Test
    void getAllLocations_shouldReturnMappedList() {
        LocationEntity entity1 = new LocationEntity();
        entity1.setId(1L);
        LocationEntity entity2 = new LocationEntity();
        entity2.setId(2L);
        Location domain1 = mock(Location.class);
        Location domain2 = mock(Location.class);

        when(locationRepository.findAll()).thenReturn(List.of(entity1, entity2));
        when(locationPersistenceMapper.toDomain(entity1)).thenReturn(domain1);
        when(locationPersistenceMapper.toDomain(entity2)).thenReturn(domain2);

        List<Location> result = locationService.getAllLocations();

        assertEquals(List.of(domain1, domain2), result);
    }
}
