package dev.event_manager.location.repository;

import org.springframework.data.jpa.repository.JpaRepository;


public interface LocationRepository extends JpaRepository<LocationEntity, Long> {

    boolean existsByName(String name);
}
