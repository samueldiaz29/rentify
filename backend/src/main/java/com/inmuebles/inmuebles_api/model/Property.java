package com.inmuebles.inmuebles_api.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.DialectOverride;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "properties", uniqueConstraints = {
        @UniqueConstraint(name = "uk_properties_owner_id", columnNames = {"owner_id", "id"})
}, indexes = {@Index(name = "idx_properties_owner_enabled_available", columnList = "owner_id, enabled, available")})
public class Property {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;
    @Column(nullable = false)
    private String name;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "type_id", nullable = false)
    private PropertyType type;
    @Column(nullable = false)
    private String addressLine;
    private String postalCode;
    private String city;
    private String region;
    private Double areaM2;
    private Integer bedrooms;
    private Integer bathrooms;
    private Boolean enabled;
    private Boolean available;
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    void prePersist() {
        createdAt = LocalDateTime.now();
    }

    @PreUpdate
    void preUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
