package com.awscertmanager.vouchers.application.dto;

import com.awscertmanager.vouchers.domain.VoucherType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Getter
@Builder
@Schema(description = "Payload para criação de Voucher")
public class VoucherRequest {

    @NotBlank(message = "Voucher code is required")
    @Size(max = 100)
    @Schema(example = "AWS-VCH-2024-ABCDEF")
    private String code;

    @NotNull(message = "Voucher type is required")
    private VoucherType voucherType;

    @Schema(description = "ID da certificação aplicável (opcional)")
    private UUID certificationId;

    @Schema(example = "300.00")
    private BigDecimal value;

    @Schema(example = "50", description = "Percentual de desconto (para PARTIAL_DISCOUNT)")
    private Integer discountPercentage;

    @NotNull(message = "Expiration date is required")
    @Schema(example = "2025-12-31")
    private LocalDate expiresAt;

    @Size(max = 200)
    @Schema(example = "AWS Partner Program")
    private String source;
}
