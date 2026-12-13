package com.inmuebles.inmuebles_api.repository;

import com.inmuebles.inmuebles_api.model.Contract;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface ContractRepository extends JpaRepository<Contract, UUID> {
    interface PropertyTenantView {
        UUID getPropertyId();
        String getTenantName();
    }

    @Query("""
            select c.property.id as propertyId, c.tenant.fullName as tenantName
            from Contract c
            where c.owner.id = :ownerId and c.property.id in :propertyIds
              and c.enabled = true and c.terminatedAt is null
              and (c.startDate is null or c.startDate <= :today)
              and (c.endDate is null or c.endDate >= :today)
            order by c.startDate desc
            """)
    List<PropertyTenantView> findCurrentTenants(
            @Param("ownerId") UUID ownerId,
            @Param("propertyIds") List<UUID> propertyIds,
            @Param("today") LocalDate today
    );
}
