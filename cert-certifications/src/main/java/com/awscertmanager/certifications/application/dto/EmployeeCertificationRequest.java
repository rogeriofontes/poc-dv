package com.awscertmanager.certifications.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@Builder
@Schema(description = "Payload para registrar certificação de um colaborador")
public class EmployeeCertificationRequest {

    @NotNull(message = "Employee ID is required")
    private UUID employeeId;

    @NotNull(message = "Certification ID is required")
    private UUID certificationId;

    @NotNull(message = "Obtained date is required")
    @Schema(example = "2024-06-15")
    private LocalDate obtainedAt;

    @Size(max = 100)
    @Schema(example = "AWS-SAA-2024-12345")
    private String credentialNumber;

    @Schema(example = "850")
    private Integer score;
}
