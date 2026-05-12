package com.awscertmanager.certifications.application.dto;

import com.awscertmanager.certifications.domain.CertificationLevel;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
@Builder
@Schema(description = "Payload para criação/atualização de Certificação do catálogo AWS")
public class CertificationRequest {

    @NotBlank(message = "Certification name is required")
    @Size(max = 200)
    @Schema(example = "AWS Solutions Architect Associate")
    private String name;

    @NotBlank(message = "Certification code is required")
    @Size(max = 20)
    @Schema(example = "SAA-C03")
    private String code;

    @NotNull(message = "Certification level is required")
    private CertificationLevel level;

    @Size(max = 1000)
    private String description;

    @DecimalMin(value = "0.0")
    @Schema(example = "150.00")
    private BigDecimal examCost;

    @Min(1) @Max(10)
    @Schema(example = "3", defaultValue = "3")
    private Integer validityYears;

    @Size(max = 500)
    private String prerequisites;
}
