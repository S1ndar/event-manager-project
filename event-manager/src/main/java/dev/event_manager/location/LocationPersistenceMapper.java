package dev.event_manager.location;

import dev.event_manager.location.repository.LocationEntity;
import dev.event_manager.location.service.Location;
import org.mapstruct.*;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.ERROR
)
public interface LocationPersistenceMapper {

    Location toDomain(LocationEntity locationEntity);

    LocationEntity toEntity(Location domain);

    @Mapping(target = "id",ignore = true)
    void updateLocation(Location domain, @MappingTarget LocationEntity locationEntity);
}
