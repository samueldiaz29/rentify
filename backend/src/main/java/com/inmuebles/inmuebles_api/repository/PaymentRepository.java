package com.inmuebles.inmuebles_api.repository;

import com.inmuebles.inmuebles_api.enums.PaymentStatus;
import com.inmuebles.inmuebles_api.model.Payment;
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

public interface PaymentRepository extends JpaRepository<Payment, UUID> {
    boolean existsByContract_IdAndPeriodStart(UUID contractId, LocalDate periodStart);
    @EntityGraph(attributePaths={"contract", "contract.property", "contract.tenant"})
    Optional<Payment> findByIdAndOwner_Id(UUID id, UUID ownerId);
    @EntityGraph(attributePaths={"contract", "contract.property", "contract.tenant"})
    @Query("""
      select p from Payment p where p.owner.id=:ownerId
      and (:period is null or p.periodStart=:period)
      and (:status is null or (p.status=:status) or (:status=com.inmuebles.inmuebles_api.enums.PaymentStatus.ATRASADO and p.status=com.inmuebles.inmuebles_api.enums.PaymentStatus.PENDIENTE and p.dueDate<:today))
      and (:search='' or lower(p.concept) like lower(concat('%',:search,'%')) or lower(p.contract.reference) like lower(concat('%',:search,'%')) or lower(p.contract.property.name) like lower(concat('%',:search,'%')) or lower(p.contract.tenant.fullName) like lower(concat('%',:search,'%')))
      order by p.dueDate desc, p.createdAt desc""")
    Page<Payment> search(@Param("ownerId") UUID ownerId, @Param("period") LocalDate period,
      @Param("status") PaymentStatus status, @Param("today") LocalDate today, @Param("search") String search, Pageable pageable);
    @EntityGraph(attributePaths={"contract", "contract.property", "contract.tenant"})
    @Query("""
      select p from Payment p where p.owner.id=:ownerId
      and (:period is null or p.periodStart=:period)
      and (:status is null or p.status=:status or (:status=com.inmuebles.inmuebles_api.enums.PaymentStatus.ATRASADO and p.status=com.inmuebles.inmuebles_api.enums.PaymentStatus.PENDIENTE and p.dueDate<:today))
      and (:search='' or lower(p.concept) like lower(concat('%',:search,'%')) or lower(p.contract.reference) like lower(concat('%',:search,'%')) or lower(p.contract.property.name) like lower(concat('%',:search,'%')) or lower(p.contract.tenant.fullName) like lower(concat('%',:search,'%')))""")
    List<Payment> findFiltered(@Param("ownerId") UUID ownerId, @Param("period") LocalDate period,
      @Param("status") PaymentStatus status, @Param("today") LocalDate today, @Param("search") String search);
    @Query("select distinct p.periodStart from Payment p where p.owner.id=:ownerId order by p.periodStart desc")
    List<LocalDate> findPeriods(@Param("ownerId") UUID ownerId);
}
