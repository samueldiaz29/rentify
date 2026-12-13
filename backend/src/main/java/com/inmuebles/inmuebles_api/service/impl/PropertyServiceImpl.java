package com.inmuebles.inmuebles_api.service.impl;

import com.inmuebles.inmuebles_api.dto.*;
import com.inmuebles.inmuebles_api.exception.PropertyNotFoundException;
import com.inmuebles.inmuebles_api.exception.PropertyTypeNotFoundException;
import com.inmuebles.inmuebles_api.model.Property;
import com.inmuebles.inmuebles_api.model.PropertyType;
import com.inmuebles.inmuebles_api.repository.ContractRepository;
import com.inmuebles.inmuebles_api.repository.PropertyRepository;
import com.inmuebles.inmuebles_api.repository.PropertyTypeRepository;
import com.inmuebles.inmuebles_api.repository.UserRepository;
import com.inmuebles.inmuebles_api.service.PropertyService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PropertyServiceImpl implements PropertyService {
    private final PropertyRepository propertyRepository;
    private final PropertyTypeRepository propertyTypeRepository;
    private final ContractRepository contractRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public PropertyResponse create(UUID ownerId, PropertyCreateRequest request) {
        PropertyType type = findType(request.typeId());
        var owner = userRepository.getReferenceById(ownerId);
        Property property = Property.builder()
                .owner(owner)
                .name(request.name().trim())
                .type(type)
                .addressLine(request.addressLine().trim())
                .postalCode(clean(request.postalCode()))
                .city(clean(request.city()))
                .region(clean(request.region()))
                .areaM2(request.areaM2())
                .bedrooms(request.bedrooms())
                .bathrooms(request.bathrooms())
                .available(request.status() == PropertyStatus.AVAILABLE)
                .enabled(true)
                .build();
        return toResponse(propertyRepository.save(property), null);
    }

    @Override
    @Transactional
    public PropertyResponse update(UUID ownerId, UUID id, PropertyUpdateRequest request) {
        Property property = findOwnedEnabled(ownerId, id);
        property.setName(request.name().trim());
        property.setType(findType(request.typeId()));
        property.setAddressLine(request.addressLine().trim());
        property.setPostalCode(clean(request.postalCode()));
        property.setCity(clean(request.city()));
        property.setRegion(clean(request.region()));
        property.setAreaM2(request.areaM2());
        property.setBedrooms(request.bedrooms());
        property.setBathrooms(request.bathrooms());
        property.setAvailable(request.status() == PropertyStatus.AVAILABLE);
        return toResponse(propertyRepository.save(property), currentTenant(ownerId, id));
    }

    @Override
    public PropertyResponse get(UUID ownerId, UUID id) {
        return toResponse(findOwnedEnabled(ownerId, id), currentTenant(ownerId, id));
    }

    @Override
    public PropertyPageResponse list(UUID ownerId, int page, int size, String search, PropertyStatus status) {
        String normalizedSearch = clean(search);
        if (normalizedSearch == null) normalizedSearch = "";
        Boolean available = status == null ? null : status == PropertyStatus.AVAILABLE;
        PageRequest pageable = PageRequest.of(page, size, Sort.by(Sort.Order.asc("name"), Sort.Order.asc("id")));
        Page<Property> properties = available == null
                ? propertyRepository.searchEnabledByOwner(ownerId, normalizedSearch, pageable)
                : propertyRepository.searchEnabledByOwnerAndStatus(ownerId, normalizedSearch, available, pageable);

        List<UUID> ids = properties.getContent().stream().map(Property::getId).toList();
        Map<UUID, String> tenants = currentTenants(ownerId, ids);
        List<PropertyResponse> content = properties.getContent().stream()
                .map(property -> toResponse(property, tenants.get(property.getId())))
                .toList();

        long availableCount = 0;
        long occupiedCount = 0;
        for (Object[] count : propertyRepository.countByAvailabilityAndSearch(ownerId, normalizedSearch)) {
            if (Boolean.TRUE.equals(count[0])) availableCount = (Long) count[1];
            else if (Boolean.FALSE.equals(count[0])) occupiedCount = (Long) count[1];
        }
        return new PropertyPageResponse(content, properties.getNumber(), properties.getSize(),
                properties.getTotalElements(), properties.getTotalPages(), availableCount, occupiedCount);
    }

    @Override
    @Transactional
    public void delete(UUID ownerId, UUID id) {
        Property property = findOwnedEnabled(ownerId, id);
        property.setEnabled(false);
        propertyRepository.save(property);
    }

    @Override
    public PropertyOptionsResponse options() {
        List<SelectOptionResponse> statuses = Arrays.stream(PropertyStatus.values())
                .map(value -> new SelectOptionResponse(value.name(), value.getLabel())).toList();
        return new PropertyOptionsResponse(statuses);
    }

    private Property findOwnedEnabled(UUID ownerId, UUID id) {
        return propertyRepository.findByIdAndOwner_IdAndEnabledTrue(id, ownerId)
                .orElseThrow(PropertyNotFoundException::new);
    }

    private PropertyType findType(UUID typeId) {
        return propertyTypeRepository.findById(typeId).orElseThrow(PropertyTypeNotFoundException::new);
    }

    private Map<UUID, String> currentTenants(UUID ownerId, List<UUID> propertyIds) {
        if (propertyIds.isEmpty()) return Map.of();
        Map<UUID, String> result = new HashMap<>();
        contractRepository.findCurrentTenants(ownerId, propertyIds, LocalDate.now())
                .forEach(view -> result.putIfAbsent(view.getPropertyId(), view.getTenantName()));
        return result;
    }

    private String currentTenant(UUID ownerId, UUID propertyId) {
        return currentTenants(ownerId, List.of(propertyId)).get(propertyId);
    }

    private PropertyResponse toResponse(Property property, String tenantName) {
        return new PropertyResponse(
                property.getId(), property.getName(), property.getType().getId(), property.getType().getDescription(),
                property.getAddressLine(), property.getPostalCode(), property.getCity(), property.getRegion(),
                property.getAreaM2(), property.getBedrooms(), property.getBathrooms(),
                property.getAvailable() == null ? null
                        : property.getAvailable() ? PropertyStatus.AVAILABLE : PropertyStatus.OCCUPIED,
                tenantName
        );
    }

    private String clean(String value) {
        if (value == null || value.isBlank()) return null;
        return value.trim();
    }
}
