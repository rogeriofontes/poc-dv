package com.awscertmanager.studyplans.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@Builder
@Schema(description = "Payload para criação/atualização de Plano de Estudo")
public class StudyPlanRequest {

    @NotBlank(message = "Title is required")
    @Size(max = 200)
    @Schema(example = "Preparação AWS Solutions Architect Associate")
    private String title;

    @Size(max = 1000)
    private String description;

    @NotNull(message = "Employee ID is required")
    private UUID employeeId;

    @NotNull(message = "Certification ID is required")
    private UUID certificationId;

    private UUID mentorId;

    @Schema(example = "2024-07-01")
    private LocalDate startDate;

    @Schema(example = "2024-10-15")
    private LocalDate targetExamDate;
}
