package com.inmuebles.inmuebles_api.repository;

import com.inmuebles.inmuebles_api.model.Contract;
import com.inmuebles.inmuebles_api.dto.ContractStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ContractRepository extends JpaRepository<Contract, UUID> {
    @Query("""
            select count(c) from Contract c where c.owner.id = :ownerId and c.property.id = :propertyId
              and c.id <> :excludeId and c.status = com.inmuebles.inmuebles_api.dto.ContractStatus.ACTIVE
              and c.enabled = true and c.terminatedAt is null
            """)
    long countOtherActiveContractsForProperty(@Param("ownerId") UUID ownerId,
                                               @Param("propertyId") UUID propertyId,
                                               @Param("excludeId") UUID excludeId);

    @Query("""
            select count(distinct c.property.id) from Contract c
            where c.owner.id = :ownerId
              and ((c.status = com.inmuebles.inmuebles_api.dto.ContractStatus.ACTIVE and c.enabled = true and c.terminatedAt is null)
                   or (c.status = com.inmuebles.inmuebles_api.dto.ContractStatus.TERMINATED and c.terminatedAt > :asOfDate))
              and c.property.enabled = true
              and c.startDate <= :asOfDate and c.endDate >= :asOfDate
            """)
    long countOccupiedPropertiesAt(@Param("ownerId") UUID ownerId, @Param("asOfDate") LocalDate asOfDate);

    interface DashboardExpiringView {
        UUID getId();
        String getPropertyName();
        String getTenantName();
        LocalDate getEndDate();
    }

    @Query("""
            select c.id as id, c.property.name as propertyName, c.tenant.fullName as tenantName, c.endDate as endDate
            from Contract c
            where c.owner.id = :ownerId and c.status = com.inmuebles.inmuebles_api.dto.ContractStatus.ACTIVE
              and c.enabled = true and c.terminatedAt is null
              and c.startDate <= :today and c.endDate >= :today and c.endDate <= :until
            order by c.endDate asc
            """)
    List<DashboardExpiringView> findDashboardExpiring(@Param("ownerId") UUID ownerId,
                                                       @Param("today") LocalDate today,
                                                       @Param("until") LocalDate until);

    @EntityGraph(attributePaths = {"property", "tenant"})
    @Query("""
            select c from Contract c where c.owner.id = :ownerId
              and (:search = '' or lower(c.reference) like lower(concat('%', :search, '%'))
                or lower(c.property.name) like lower(concat('%', :search, '%'))
                or lower(c.tenant.fullName) like lower(concat('%', :search, '%'))
                or lower(coalesce(c.tenant.email, '')) like lower(concat('%', :search, '%')))
            """)
    Page<Contract> searchByOwner(@Param("ownerId") UUID ownerId, @Param("search") String search, Pageable pageable);

    @EntityGraph(attributePaths = {"property", "tenant"})
    @Query("""
            select c from Contract c where c.owner.id = :ownerId and c.status = :status
              and (:search = '' or lower(c.reference) like lower(concat('%', :search, '%'))
                or lower(c.property.name) like lower(concat('%', :search, '%'))
                or lower(c.tenant.fullName) like lower(concat('%', :search, '%'))
                or lower(coalesce(c.tenant.email, '')) like lower(concat('%', :search, '%')))
            """)
    Page<Contract> searchByOwnerAndStatus(@Param("ownerId") UUID ownerId, @Param("search") String search,
                                          @Param("status") ContractStatus status, Pageable pageable);

    @EntityGraph(attributePaths = {"property", "tenant"})
    @Query("""
            select c from Contract c where c.owner.id = :ownerId
              and (:search = '' or lower(c.reference) like lower(concat('%', :search, '%'))
                or lower(c.property.name) like lower(concat('%', :search, '%'))
                or lower(c.tenant.fullName) like lower(concat('%', :search, '%'))
                or lower(coalesce(c.tenant.email, '')) like lower(concat('%', :search, '%')))
              and ((:status = com.inmuebles.inmuebles_api.dto.ContractEffectiveStatus.DRAFT and c.status = com.inmuebles.inmuebles_api.dto.ContractStatus.DRAFT)
                or (:status = com.inmuebles.inmuebles_api.dto.ContractEffectiveStatus.TERMINATED and c.status = com.inmuebles.inmuebles_api.dto.ContractStatus.TERMINATED)
                or (:status = com.inmuebles.inmuebles_api.dto.ContractEffectiveStatus.CANCELLED and c.status = com.inmuebles.inmuebles_api.dto.ContractStatus.CANCELLED)
                or (:status = com.inmuebles.inmuebles_api.dto.ContractEffectiveStatus.SCHEDULED and c.status = com.inmuebles.inmuebles_api.dto.ContractStatus.ACTIVE and c.startDate > :today)
                or (:status = com.inmuebles.inmuebles_api.dto.ContractEffectiveStatus.EXPIRED and c.status = com.inmuebles.inmuebles_api.dto.ContractStatus.ACTIVE and c.endDate < :today)
                or (:status = com.inmuebles.inmuebles_api.dto.ContractEffectiveStatus.EXPIRING and c.status = com.inmuebles.inmuebles_api.dto.ContractStatus.ACTIVE and c.startDate <= :today and c.endDate >= :today and c.endDate <= :until)
                or (:status = com.inmuebles.inmuebles_api.dto.ContractEffectiveStatus.ACTIVE and c.status = com.inmuebles.inmuebles_api.dto.ContractStatus.ACTIVE and c.startDate <= :today and c.endDate > :until))
            """)
    Page<Contract> searchByEffectiveStatus(@Param("ownerId") UUID ownerId, @Param("search") String search,
                                           @Param("status") com.inmuebles.inmuebles_api.dto.ContractEffectiveStatus status,
                                           @Param("today") LocalDate today, @Param("until") LocalDate until,
                                           Pageable pageable);

    @EntityGraph(attributePaths = {"property", "tenant"})
    Optional<Contract> findByIdAndOwner_Id(UUID id, UUID ownerId);

    @EntityGraph(attributePaths = {"property", "tenant"})
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from Contract c where c.id = :id and c.owner.id = :ownerId")
    Optional<Contract> findByIdAndOwner_IdForUpdate(@Param("id") UUID id, @Param("ownerId") UUID ownerId);

    boolean existsByOwner_IdAndReferenceIgnoreCase(UUID ownerId, String reference);

    @Query("select count(c) from Contract c where c.owner.id = :ownerId and c.property.id = :propertyId " +
            "and c.status = :blockingStatus and c.startDate <= :endDate and c.endDate >= :startDate")
    long countOverlappingActive(
            @Param("ownerId") UUID ownerId, @Param("propertyId") UUID propertyId,
            @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate,
            @Param("blockingStatus") ContractStatus blockingStatus
    );

    @Query("select count(c) from Contract c where c.owner.id = :ownerId and c.property.id = :propertyId " +
            "and c.id <> :excludeId and c.status = :blockingStatus " +
            "and c.startDate <= :endDate and c.endDate >= :startDate")
    long countOverlappingActiveExcluding(
            @Param("ownerId") UUID ownerId, @Param("propertyId") UUID propertyId,
            @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate,
            @Param("blockingStatus") ContractStatus blockingStatus, @Param("excludeId") UUID excludeId
    );

    @Query("select count(c) from Contract c where c.owner.id = :ownerId and c.status = :status " +
            "and c.startDate <= :today and c.endDate >= :today")
    long countActiveByOwner(@Param("ownerId") UUID ownerId, @Param("status") ContractStatus status,
                            @Param("today") LocalDate today);

    @Query("select count(c) from Contract c where c.owner.id = :ownerId and c.status = :status " +
            "and c.startDate <= :today and c.endDate >= :today and c.endDate <= :until")
    long countExpiringByOwner(@Param("ownerId") UUID ownerId, @Param("status") ContractStatus status,
                              @Param("today") LocalDate today, @Param("until") LocalDate until);

    @Query("select sum(c.monthlyRent) from Contract c where c.owner.id = :ownerId " +
            "and c.status = :status and c.startDate <= :today and c.endDate >= :today")
    java.math.BigDecimal sumActiveRentByOwner(@Param("ownerId") UUID ownerId,
                                              @Param("status") ContractStatus status,
                                              @Param("today") LocalDate today);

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
        ContractStatus getStatus();
    }

    @Query("""
            select c.property.id as propertyId, c.tenant.fullName as tenantName
            from Contract c
            where c.owner.id = :ownerId and c.property.id in :propertyIds
              and c.status = com.inmuebles.inmuebles_api.dto.ContractStatus.ACTIVE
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
              and c.status = com.inmuebles.inmuebles_api.dto.ContractStatus.ACTIVE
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
                   c.startDate as startDate, c.endDate as endDate, c.enabled as enabled, c.terminatedAt as terminatedAt,
                   c.status as status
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
            where c.owner.id = :ownerId and c.status = com.inmuebles.inmuebles_api.dto.ContractStatus.ACTIVE
              and c.enabled = true and c.terminatedAt is null
              and c.endDate is not null and c.endDate >= :today and c.endDate <= :until
              and (c.startDate is null or c.startDate <= :today)
            """)
    long countExpiringByOwner(
            @Param("ownerId") UUID ownerId,
            @Param("today") LocalDate today,
            @Param("until") LocalDate until
    );
}
