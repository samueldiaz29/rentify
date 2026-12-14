package com.inmuebles.inmuebles_api.model;

import com.inmuebles.inmuebles_api.dto.ContractStatus;
import jakarta.persistence.*;
import org.hibernate.annotations.Check;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "contracts", uniqueConstraints = {
        @UniqueConstraint(name = "uk_contracts_owner_reference", columnNames = {"owner_id", "reference"})
}, indexes = {
        @Index(name = "idx_contracts_owner_end_date", columnList = "owner_id, end_date"),
        @Index(name = "idx_contracts_owner_tenant_start", columnList = "owner_id, tenant_id, start_date"),
        @Index(name = "idx_contracts_owner_status_end", columnList = "owner_id, status, end_date"),
        @Index(name = "idx_contract_owner_enabled_dates", columnList = "owner_id, status, enabled, start_date, end_date"),
        @Index(name = "idx_contracts_owner_property_dates", columnList = "owner_id, property_id, start_date, end_date")
})
@Check(constraints = "end_date >= start_date AND monthly_rent > 0 AND deposit_amount >= 0 AND (payment_day IS NULL OR payment_day BETWEEN 1 AND 31) AND status IN ('DRAFT', 'ACTIVE', 'TERMINATED', 'CANCELLED')")
public class Contract {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 32)
    private String reference;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumns({
            @JoinColumn(name = "owner_id", referencedColumnName = "owner_id", insertable = false, updatable = false, nullable = false),
            @JoinColumn(name = "property_id", referencedColumnName = "id", insertable = false, updatable = false, nullable = false)
    })
    private Property property;

    @Column(name = "property_id", nullable = false)
    private UUID propertyId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumns({
            @JoinColumn(name = "owner_id", referencedColumnName = "owner_id", insertable = false, updatable = false, nullable = false),
            @JoinColumn(name = "tenant_id", referencedColumnName = "id", insertable = false, updatable = false, nullable = false)
    })
    private Tenant tenant;

    @Column(name = "tenant_id", nullable = false)
    private UUID tenantId;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Column(name = "monthly_rent", nullable = false, precision = 12, scale = 2)
    private java.math.BigDecimal monthlyRent;

    @Column(name = "deposit_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal depositAmount;

    @Column(name = "payment_day")
    private Integer paymentDay;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ContractStatus status;

    private Boolean enabled;

    @Column(name = "terminated_at")
    private LocalDate terminatedAt;

    @Column(name = "created_at", nullable = false)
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
