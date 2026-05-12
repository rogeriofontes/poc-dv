package com.awscertmanager.vouchers.domain;

import com.awscertmanager.shared.domain.AuditableEntity;
import com.awscertmanager.shared.exception.BusinessException;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "vouchers", schema = "vouchers",
       uniqueConstraints = @UniqueConstraint(name = "uk_voucher_code", columnNames = "code"))
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class Voucher extends AuditableEntity {

    @Column(nullable = false, length = 100, unique = true)
    private String code;

    @Enumerated(EnumType.STRING)
    @Column(name = "voucher_type", nullable = false, length = 20)
    private VoucherType voucherType;

    @Column(name = "certification_id")
    private UUID certificationId;

    @Column(precision = 10, scale = 2)
    private BigDecimal value;

    @Column(name = "discount_percentage")
    private Integer discountPercentage;

    @Column(name = "expires_at", nullable = false)
    private LocalDate expiresAt;

    @Column(length = 200)
    private String source;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private VoucherStatus status = VoucherStatus.AVAILABLE;

    @Column(name = "assigned_to")
    private UUID assignedTo;

    @Column(name = "assigned_at")
    private LocalDateTime assignedAt;

    @Column(name = "used_at")
    private LocalDateTime usedAt;

    public void assign(UUID employeeId) {
        if (this.status != VoucherStatus.AVAILABLE) {
            throw new BusinessException("Voucher is not available for assignment. Current status: " + this.status);
        }
        if (this.expiresAt.isBefore(LocalDate.now())) {
            throw new BusinessException("Voucher has expired");
        }
        this.assignedTo = employeeId;
        this.assignedAt = LocalDateTime.now();
        this.status = VoucherStatus.RESERVED;
    }

    public void markUsed() {
        if (this.status != VoucherStatus.RESERVED) {
            throw new BusinessException("Only reserved vouchers can be marked as used");
        }
        this.usedAt = LocalDateTime.now();
        this.status = VoucherStatus.USED;
    }

    public void release() {
        if (this.status != VoucherStatus.RESERVED) {
            throw new BusinessException("Only reserved vouchers can be released");
        }
        this.assignedTo = null;
        this.assignedAt = null;
        this.status = VoucherStatus.AVAILABLE;
    }

    public void checkExpiration() {
        if (this.status != VoucherStatus.USED && this.expiresAt.isBefore(LocalDate.now())) {
            this.status = VoucherStatus.EXPIRED;
        }
    }
}
