package com.inmuebles.inmuebles_api.service.impl;

import com.inmuebles.inmuebles_api.dto.PropertyTypeRequest;
import com.inmuebles.inmuebles_api.dto.PropertyTypeResponse;
import com.inmuebles.inmuebles_api.exception.PropertyTypeInUseException;
import com.inmuebles.inmuebles_api.exception.PropertyTypeNotFoundException;
import com.inmuebles.inmuebles_api.model.PropertyType;
import com.inmuebles.inmuebles_api.repository.PropertyTypeRepository;
import com.inmuebles.inmuebles_api.service.PropertyTypeService;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PropertyTypeServiceImpl implements PropertyTypeService {
    private final PropertyTypeRepository repository;

    @Override
    public List<PropertyTypeResponse> list() {
        return repository.findAll(Sort.by(Sort.Order.asc("description"))).stream()
                .map(this::toResponse).toList();
    }

    @Override
    @Transactional
    public PropertyTypeResponse create(PropertyTypeRequest request) {
        String description = request.description().trim();
        ensureUnique(description, null);
        return toResponse(repository.save(PropertyType.builder().description(description).build()));
    }

    @Override
    @Transactional
    public PropertyTypeResponse update(UUID id, PropertyTypeRequest request) {
        PropertyType type = find(id);
        String description = request.description().trim();
        ensureUnique(description, id);
        type.setDescription(description);
        return toResponse(repository.save(type));
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        PropertyType type = find(id);
        try {
            repository.delete(type);
            repository.flush();
        } catch (DataIntegrityViolationException exception) {
            throw new PropertyTypeInUseException();
        }
    }

    private PropertyType find(UUID id) {
        return repository.findById(id).orElseThrow(PropertyTypeNotFoundException::new);
    }

    private void ensureUnique(String description, UUID currentId) {
        repository.findByDescriptionIgnoreCase(description).ifPresent(existing -> {
            if (!existing.getId().equals(currentId)) {
                throw new IllegalArgumentException("Ya existe un tipo de inmueble con ese nombre");
            }
        });
    }

    private PropertyTypeResponse toResponse(PropertyType type) {
        return new PropertyTypeResponse(type.getId(), type.getDescription());
    }
}
