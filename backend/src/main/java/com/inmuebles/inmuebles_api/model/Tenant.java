package com.inmuebles.inmuebles_api.model;

import com.inmuebles.inmuebles_api.dto.TenantDocumentType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "tenants", uniqueConstraints = {
        @UniqueConstraint(name = "uk_tenants_owner_id", columnNames = {"owner_id", "id"})
}, indexes = {
        @Index(name = "idx_tenants_owner_name", columnList = "owner_id, full_name"),
        @Index(name = "idx_tenants_owner_email", columnList = "owner_id, email")
})
public class Tenant {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;
    @Column(name = "full_name", nullable = false, length = 160)
    private String fullName;
    @Column(length = 254)
    private String email;
    @Column(length = 32)
    private String phone;
    @Enumerated(EnumType.STRING)
    @Column(name = "document_type", length = 40)
    private TenantDocumentType documentType;
    @Column(name = "document_number", length = 30)
    private String documentNumber;
    @Column(name = "preferred_contact_channel", length = 20)
    private String preferredContactChannel;
    private Boolean enabled;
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
