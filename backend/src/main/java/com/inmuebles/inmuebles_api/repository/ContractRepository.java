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

    interface TenantCurrentContractView {
        UUID getTenantId();
        UUID getContractId();
        UUID getPropertyId();
        String getPropertyName();
        LocalDate getStartDate();
        LocalDate getEndDate();
    }

    interface TenantContractHistoryView {
        UUID getContractId();
        UUID getPropertyId();
        String getPropertyName();
        LocalDate getStartDate();
        LocalDate getEndDate();
        Boolean getEnabled();
        LocalDate getTerminatedAt();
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

    @Query("""
            select c.tenant.id as tenantId, c.id as contractId, c.property.id as propertyId,
                   c.property.name as propertyName, c.startDate as startDate, c.endDate as endDate
            from Contract c
            where c.owner.id = :ownerId and c.tenant.id in :tenantIds
              and c.enabled = true and c.terminatedAt is null
              and (c.startDate is null or c.startDate <= :today)
              and (c.endDate is null or c.endDate >= :today)
            order by c.startDate desc
            """)
    List<TenantCurrentContractView> findCurrentTenantContracts(
            @Param("ownerId") UUID ownerId,
            @Param("tenantIds") List<UUID> tenantIds,
            @Param("today") LocalDate today
    );

    @Query("""
            select c.id as contractId, c.property.id as propertyId, c.property.name as propertyName,
                   c.startDate as startDate, c.endDate as endDate, c.enabled as enabled, c.terminatedAt as terminatedAt
            from Contract c
            where c.owner.id = :ownerId and c.tenant.id = :tenantId
            order by c.startDate desc
            """)
    List<TenantContractHistoryView> findTenantContractHistory(
            @Param("ownerId") UUID ownerId,
            @Param("tenantId") UUID tenantId
    );

    @Query("""
            select count(c) from Contract c
            where c.owner.id = :ownerId and c.enabled = true and c.terminatedAt is null
              and c.endDate is not null and c.endDate >= :today and c.endDate <= :until
              and (c.startDate is null or c.startDate <= :today)
            """)
    long countExpiringByOwner(
            @Param("ownerId") UUID ownerId,
            @Param("today") LocalDate today,
            @Param("until") LocalDate until
    );
}
