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
    @Query("select p.periodStart from Payment p where p.contract.id = :contractId and p.owner.id = :ownerId")
    List<LocalDate> findPeriodStartsByContractAndOwner(@Param("contractId") UUID contractId,
                                                        @Param("ownerId") UUID ownerId);

    interface ReportReceivableView {
        UUID getPaymentId();
        String getConcept();
        String getPropertyName();
        java.math.BigDecimal getAmount();
        LocalDate getDueDate();
        PaymentStatus getStatus();
    }

    @Query("""
      select coalesce(sum(case when p.periodStart between :start and :end and p.status <> com.inmuebles.inmuebles_api.enums.PaymentStatus.REVERSADO then p.amountDue else 0 end), 0),
             coalesce(sum(case when p.status = com.inmuebles.inmuebles_api.enums.PaymentStatus.PAGADO and p.paidAt between :start and :cutoff then p.amountDue else 0 end), 0),
             coalesce(sum(case when p.periodStart between :start and :end and p.dueDate >= :cutoff and (p.status in (com.inmuebles.inmuebles_api.enums.PaymentStatus.PENDIENTE, com.inmuebles.inmuebles_api.enums.PaymentStatus.ATRASADO) or (p.status = com.inmuebles.inmuebles_api.enums.PaymentStatus.PAGADO and p.paidAt > :cutoff)) then p.amountDue else 0 end), 0),
             sum(case when p.periodStart between :start and :end and p.dueDate >= :cutoff and (p.status in (com.inmuebles.inmuebles_api.enums.PaymentStatus.PENDIENTE, com.inmuebles.inmuebles_api.enums.PaymentStatus.ATRASADO) or (p.status = com.inmuebles.inmuebles_api.enums.PaymentStatus.PAGADO and p.paidAt > :cutoff)) then 1 else 0 end),
             coalesce(sum(case when p.periodStart between :start and :end and p.dueDate < :cutoff and (p.status in (com.inmuebles.inmuebles_api.enums.PaymentStatus.PENDIENTE, com.inmuebles.inmuebles_api.enums.PaymentStatus.ATRASADO) or (p.status = com.inmuebles.inmuebles_api.enums.PaymentStatus.PAGADO and p.paidAt > :cutoff)) then p.amountDue else 0 end), 0),
             sum(case when p.periodStart between :start and :end and p.dueDate < :cutoff and (p.status in (com.inmuebles.inmuebles_api.enums.PaymentStatus.PENDIENTE, com.inmuebles.inmuebles_api.enums.PaymentStatus.ATRASADO) or (p.status = com.inmuebles.inmuebles_api.enums.PaymentStatus.PAGADO and p.paidAt > :cutoff)) then 1 else 0 end)
      from Payment p where p.owner.id = :ownerId
      """)
    List<Object[]> reportTotals(@Param("ownerId") UUID ownerId, @Param("start") LocalDate start,
                                @Param("end") LocalDate end, @Param("cutoff") LocalDate cutoff);

    @Query("""
      select p.id as paymentId, p.concept as concept, p.contract.property.name as propertyName,
             p.amountDue as amount, p.dueDate as dueDate, p.status as status
      from Payment p where p.owner.id = :ownerId and p.periodStart between :start and :end
        and p.dueDate >= :cutoff
        and (p.status in (com.inmuebles.inmuebles_api.enums.PaymentStatus.PENDIENTE, com.inmuebles.inmuebles_api.enums.PaymentStatus.ATRASADO)
             or (p.status = com.inmuebles.inmuebles_api.enums.PaymentStatus.PAGADO and p.paidAt > :cutoff))
      order by p.dueDate asc
      """)
    List<ReportReceivableView> findReportPending(@Param("ownerId") UUID ownerId, @Param("start") LocalDate start,
                                                 @Param("end") LocalDate end, @Param("cutoff") LocalDate cutoff,
                                                 org.springframework.data.domain.Pageable pageable);

    @Query("""
      select p.id as paymentId, p.concept as concept, p.contract.property.name as propertyName,
             p.amountDue as amount, p.dueDate as dueDate, p.status as status
      from Payment p where p.owner.id = :ownerId and p.periodStart between :start and :end
        and p.dueDate < :cutoff
        and (p.status in (com.inmuebles.inmuebles_api.enums.PaymentStatus.PENDIENTE, com.inmuebles.inmuebles_api.enums.PaymentStatus.ATRASADO)
             or (p.status = com.inmuebles.inmuebles_api.enums.PaymentStatus.PAGADO and p.paidAt > :cutoff))
      order by p.dueDate asc
      """)
    List<ReportReceivableView> findReportOverdue(@Param("ownerId") UUID ownerId, @Param("start") LocalDate start,
                                                 @Param("end") LocalDate end, @Param("cutoff") LocalDate cutoff,
                                                 org.springframework.data.domain.Pageable pageable);

    @EntityGraph(attributePaths={"contract", "contract.property", "contract.tenant"})
    @Query("""
      select p from Payment p where p.owner.id=:ownerId and p.periodStart=:period
      and (:search='' or lower(p.concept) like lower(concat('%',:search,'%')) or lower(p.contract.reference) like lower(concat('%',:search,'%')) or lower(p.contract.property.name) like lower(concat('%',:search,'%')) or lower(p.contract.tenant.fullName) like lower(concat('%',:search,'%')))
      order by p.dueDate desc, p.createdAt desc
      """)
    Page<Payment> searchForPeriod(@Param("ownerId") UUID ownerId, @Param("period") LocalDate period,
                                  @Param("search") String search, Pageable pageable);

    @EntityGraph(attributePaths={"contract", "contract.property", "contract.tenant"})
    @Query("""
      select p from Payment p where p.owner.id=:ownerId and p.periodStart=:period
      and (:search='' or lower(p.concept) like lower(concat('%',:search,'%')) or lower(p.contract.reference) like lower(concat('%',:search,'%')) or lower(p.contract.property.name) like lower(concat('%',:search,'%')) or lower(p.contract.tenant.fullName) like lower(concat('%',:search,'%')))
      """)
    List<Payment> findFilteredForPeriod(@Param("ownerId") UUID ownerId, @Param("period") LocalDate period,
                                         @Param("search") String search);

    @EntityGraph(attributePaths={"contract", "contract.property", "contract.tenant"})
    @Query("""
      select p from Payment p where p.owner.id=:ownerId and p.periodStart=:period
        and (p.status=:status or (:status=com.inmuebles.inmuebles_api.enums.PaymentStatus.ATRASADO and p.status=com.inmuebles.inmuebles_api.enums.PaymentStatus.PENDIENTE and p.dueDate<:today))
        and (:search='' or lower(p.concept) like lower(concat('%',:search,'%')) or lower(p.contract.reference) like lower(concat('%',:search,'%')) or lower(p.contract.property.name) like lower(concat('%',:search,'%')) or lower(p.contract.tenant.fullName) like lower(concat('%',:search,'%')))
      order by p.dueDate desc, p.createdAt desc
      """)
    Page<Payment> searchForPeriodAndStatus(@Param("ownerId") UUID ownerId, @Param("period") LocalDate period,
                                           @Param("status") PaymentStatus status, @Param("today") LocalDate today,
                                           @Param("search") String search, Pageable pageable);

    @EntityGraph(attributePaths={"contract", "contract.property", "contract.tenant"})
    @Query("""
      select p from Payment p where p.owner.id=:ownerId and p.periodStart=:period
        and (p.status=:status or (:status=com.inmuebles.inmuebles_api.enums.PaymentStatus.ATRASADO and p.status=com.inmuebles.inmuebles_api.enums.PaymentStatus.PENDIENTE and p.dueDate<:today))
        and (:search='' or lower(p.concept) like lower(concat('%',:search,'%')) or lower(p.contract.reference) like lower(concat('%',:search,'%')) or lower(p.contract.property.name) like lower(concat('%',:search,'%')) or lower(p.contract.tenant.fullName) like lower(concat('%',:search,'%')))
      """)
    List<Payment> findFilteredForPeriodAndStatus(@Param("ownerId") UUID ownerId, @Param("period") LocalDate period,
                                                  @Param("status") PaymentStatus status, @Param("today") LocalDate today,
                                                  @Param("search") String search);

    @Query("""
      select coalesce(sum(case when p.status = com.inmuebles.inmuebles_api.enums.PaymentStatus.PAGADO and p.paidAt between :start and :end then p.amountDue else 0 end), 0),
             coalesce(sum(case when p.periodStart between :start and :end and p.status <> com.inmuebles.inmuebles_api.enums.PaymentStatus.REVERSADO then p.amountDue else 0 end), 0),
             coalesce(sum(case when p.periodStart between :start and :end and p.status in (com.inmuebles.inmuebles_api.enums.PaymentStatus.PENDIENTE, com.inmuebles.inmuebles_api.enums.PaymentStatus.ATRASADO) and p.dueDate >= :today then p.amountDue else 0 end), 0),
             sum(case when p.periodStart between :start and :end and p.status in (com.inmuebles.inmuebles_api.enums.PaymentStatus.PENDIENTE, com.inmuebles.inmuebles_api.enums.PaymentStatus.ATRASADO) and p.dueDate >= :today then 1 else 0 end),
             coalesce(sum(case when p.periodStart between :start and :end and (p.status = com.inmuebles.inmuebles_api.enums.PaymentStatus.ATRASADO or (p.status = com.inmuebles.inmuebles_api.enums.PaymentStatus.PENDIENTE and p.dueDate < :today)) then p.amountDue else 0 end), 0),
             sum(case when p.periodStart between :start and :end and (p.status = com.inmuebles.inmuebles_api.enums.PaymentStatus.ATRASADO or (p.status = com.inmuebles.inmuebles_api.enums.PaymentStatus.PENDIENTE and p.dueDate < :today)) then 1 else 0 end)
      from Payment p where p.owner.id = :ownerId
      """)
    List<Object[]> dashboardTotals(@Param("ownerId") UUID ownerId, @Param("start") LocalDate start,
                                   @Param("end") LocalDate end, @Param("today") LocalDate today);

    @Query(value = "select to_char(date_trunc('month', paid_at), 'YYYY-MM') as period, sum(amount_due) as amount " +
            "from payments where owner_id = :ownerId and status = 'PAGADO' and paid_at >= :start and paid_at <= :end " +
            "group by date_trunc('month', paid_at) order by date_trunc('month', paid_at)", nativeQuery = true)
    List<Object[]> dashboardMonthlyIncome(@Param("ownerId") UUID ownerId, @Param("start") LocalDate start,
                                          @Param("end") LocalDate end);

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
