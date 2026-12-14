package com.inmuebles.inmuebles_api.model;

import com.inmuebles.inmuebles_api.enums.PaymentStatus;
import jakarta.persistence.*;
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
@Table(name = "payments", uniqueConstraints = @UniqueConstraint(name = "uk_payment_contract_period", columnNames = {"contract_id", "period_start"}), indexes = {
        @Index(name = "idx_payment_owner_period", columnList = "owner_id, period_start"),
        @Index(name = "idx_payment_owner_status_due", columnList = "owner_id, status, due_date"),
        @Index(name = "idx_payment_owner_paid_at", columnList = "owner_id, paid_at"),
        @Index(name = "idx_payment_contract_due", columnList = "contract_id, due_date")
})
@org.hibernate.annotations.Check(constraints = "amount_due > 0 AND status IN ('PENDIENTE', 'PAGADO', 'ATRASADO', 'REVERSADO')")
public class Payment {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contract_id", nullable = false)
    private Contract contract;
    @Column(name = "period_start", nullable = false)
    private LocalDate periodStart;
    @Column(nullable = false, length = 160)
    private String concept;
    @Column(name = "amount_due", nullable = false, precision = 12, scale = 2)
    private BigDecimal amountDue;
    @Column(name = "due_date", nullable = false)
    private LocalDate dueDate;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PaymentStatus status;
    @Column(name = "paid_at")
    private LocalDate paidAt;
    @Column(name = "payment_method", length = 40)
    private String paymentMethod;
    @Column(name = "reversed_at")
    private LocalDateTime reversedAt;
    @Column(name = "reversal_reason", length = 500)
    private String reversalReason;
    private Boolean enabled;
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
