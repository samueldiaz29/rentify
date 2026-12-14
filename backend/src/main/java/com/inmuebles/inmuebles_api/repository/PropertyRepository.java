package com.inmuebles.inmuebles_api.repository;

import com.inmuebles.inmuebles_api.model.Property;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Lock;
import jakarta.persistence.LockModeType;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PropertyRepository extends JpaRepository<Property, UUID> {
    @Query("select count(p) from Property p where p.owner.id = :ownerId and p.enabled = true")
    long countReportableByOwner(@Param("ownerId") UUID ownerId);

    @Query("select count(p), sum(case when p.available = true then 1 else 0 end) from Property p where p.owner.id = :ownerId and p.enabled = true")
    List<Object[]> dashboardCounts(@Param("ownerId") UUID ownerId);

    @EntityGraph(attributePaths = "type")
    @Query("""
            select p from Property p
            where p.owner.id = :ownerId and p.enabled = true
              and (:search = '' or lower(p.name) like lower(concat('%', :search, '%'))
                   or lower(p.addressLine) like lower(concat('%', :search, '%')))
            """)
    Page<Property> searchEnabledByOwner(
            @Param("ownerId") UUID ownerId,
            @Param("search") String search,
            Pageable pageable
    );

    @EntityGraph(attributePaths = "type")
    @Query("""
            select p from Property p
            where p.owner.id = :ownerId and p.enabled = true and p.available = :status
              and (:search = '' or lower(p.name) like lower(concat('%', :search, '%'))
                   or lower(p.addressLine) like lower(concat('%', :search, '%')))
            """)
    Page<Property> searchEnabledByOwnerAndStatus(
            @Param("ownerId") UUID ownerId,
            @Param("search") String search,
            @Param("status") Boolean status,
            Pageable pageable
    );

    @EntityGraph(attributePaths = "type")
    Optional<Property> findByIdAndOwner_IdAndEnabledTrue(UUID id, UUID ownerId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Property p where p.id = :id and p.owner.id = :ownerId and p.enabled = true")
    Optional<Property> findOwnedEnabledForUpdate(@Param("id") UUID id, @Param("ownerId") UUID ownerId);

    @Query("""
            select p.available, count(p) from Property p
            where p.owner.id = :ownerId and p.enabled = true
              and (:search = '' or lower(p.name) like lower(concat('%', :search, '%'))
                   or lower(p.addressLine) like lower(concat('%', :search, '%')))
            group by p.available
            """)
    List<Object[]> countByAvailabilityAndSearch(
            @Param("ownerId") UUID ownerId,
            @Param("search") String search
    );
}
