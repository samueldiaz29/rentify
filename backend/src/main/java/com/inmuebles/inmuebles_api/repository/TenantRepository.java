package com.inmuebles.inmuebles_api.repository;

import com.inmuebles.inmuebles_api.model.Tenant;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

public interface TenantRepository extends JpaRepository<Tenant, UUID> {
    Page<Tenant> findByOwner_IdAndEnabledTrue(UUID ownerId, Pageable pageable);
    @Query("""
            select distinct t from Tenant t
            where t.owner.id = :ownerId
              and (:search = '' or lower(t.fullName) like lower(concat('%', :search, '%'))
                   or lower(coalesce(t.email, '')) like lower(concat('%', :search, '%'))
                   or lower(coalesce(t.phone, '')) like lower(concat('%', :search, '%'))
                   or exists (select c.id from Contract c where c.tenant.id = t.id and c.owner.id = :ownerId
                       and c.status = com.inmuebles.inmuebles_api.dto.ContractStatus.ACTIVE
                       and c.enabled = true and c.terminatedAt is null
                       and (c.startDate is null or c.startDate <= :today)
                       and (c.endDate is null or c.endDate >= :today)
                       and lower(c.property.name) like lower(concat('%', :search, '%'))))
              and (:status = 'ALL'
                   or (:status = 'INACTIVE' and t.enabled = false)
                   or (:status = 'ACTIVE' and t.enabled = true and exists (select c.id from Contract c
                       where c.tenant.id = t.id and c.owner.id = :ownerId
                         and c.status = com.inmuebles.inmuebles_api.dto.ContractStatus.ACTIVE and c.enabled = true
                         and c.terminatedAt is null and (c.startDate is null or c.startDate <= :today)
                         and (c.endDate is null or c.endDate >= :today)))
                   or (:status = 'WITHOUT_CONTRACT' and t.enabled = true and not exists (select c.id from Contract c
                       where c.tenant.id = t.id and c.owner.id = :ownerId
                         and c.status = com.inmuebles.inmuebles_api.dto.ContractStatus.ACTIVE and c.enabled = true
                         and c.terminatedAt is null and (c.startDate is null or c.startDate <= :today)
                         and (c.endDate is null or c.endDate >= :today))))
            """)
    Page<Tenant> searchDirectory(
            @Param("ownerId") UUID ownerId,
            @Param("search") String search,
            @Param("status") String status,
            @Param("today") LocalDate today,
            Pageable pageable
    );

    Optional<Tenant> findByIdAndOwner_Id(UUID id, UUID ownerId);
    Optional<Tenant> findByIdAndOwner_IdAndEnabledTrue(UUID id, UUID ownerId);

    @Query("select count(t) from Tenant t where t.owner.id = :ownerId and t.enabled = true")
    long countEnabledByOwner(@Param("ownerId") UUID ownerId);

    @Query("""
            select count(t) from Tenant t where t.owner.id = :ownerId and t.enabled = true
              and exists (select c.id from Contract c where c.tenant.id = t.id and c.owner.id = :ownerId
                and c.status = com.inmuebles.inmuebles_api.dto.ContractStatus.ACTIVE
                and c.enabled = true and c.terminatedAt is null
                and (c.startDate is null or c.startDate <= :today)
                and (c.endDate is null or c.endDate >= :today))
            """)
    long countActiveByOwner(@Param("ownerId") UUID ownerId, @Param("today") LocalDate today);

    @Query("""
            select count(t) from Tenant t where t.owner.id = :ownerId and t.enabled = true
              and not exists (select c.id from Contract c where c.tenant.id = t.id and c.owner.id = :ownerId
                and c.status = com.inmuebles.inmuebles_api.dto.ContractStatus.ACTIVE
                and c.enabled = true and c.terminatedAt is null
                and (c.startDate is null or c.startDate <= :today)
                and (c.endDate is null or c.endDate >= :today))
            """)
    long countWithoutCurrentContractByOwner(@Param("ownerId") UUID ownerId, @Param("today") LocalDate today);
}
