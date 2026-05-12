package com.awscertmanager.vouchers.application.dto;

import com.awscertmanager.vouchers.domain.VoucherStatus;
import com.awscertmanager.vouchers.domain.VoucherType;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
public class VoucherResponse {

    private UUID id;
    private String code;
    private VoucherType voucherType;
    private UUID certificationId;
    private BigDecimal value;
    private Integer discountPercentage;
    private LocalDate expiresAt;
    private String source;
    private VoucherStatus status;
    private UUID assignedTo;
    private LocalDateTime assignedAt;
    private LocalDateTime usedAt;
    private LocalDateTime createdAt;
}
