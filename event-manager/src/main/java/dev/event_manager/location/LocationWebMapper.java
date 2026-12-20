package dev.event_manager.location;

import dev.event_manager.location.service.Location;
import dev.event_manager.location.web.dto.LocationCreateDto;
import dev.event_manager.location.web.dto.LocationResponseDto;
import dev.event_manager.location.web.dto.LocationUpdateDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface LocationWebMapper {

    LocationResponseDto toResponseDto(Location location);

    List<LocationResponseDto> toResponseDtoList(List<Location> locations);

    @Mapping(target = "id", ignore = true)
    Location toDomain(LocationCreateDto locationCreateDto);

    @Mapping(target = "id",source = "id")
    Location toUpdateDomain(Long id, LocationUpdateDto locationUpdateDto);
    
}
