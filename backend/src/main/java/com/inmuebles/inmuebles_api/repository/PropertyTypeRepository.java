package com.inmuebles.inmuebles_api.repository;

import com.inmuebles.inmuebles_api.model.PropertyType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;
import java.util.Optional;

public interface PropertyTypeRepository extends JpaRepository<PropertyType, UUID> {
    boolean existsByDescriptionIgnoreCase(String description);
    Optional<PropertyType> findByDescriptionIgnoreCase(String description);
}
