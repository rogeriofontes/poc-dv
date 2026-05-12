package com.awscertmanager.studyplans.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;

@Getter
@Builder
@Schema(description = "Payload para criação de Study Goal (meta de estudo)")
public class StudyGoalRequest {

    @NotBlank(message = "Title is required")
    @Size(max = 200)
    @Schema(example = "Concluir curso AWS Certified Solutions Architect no Udemy")
    private String title;

    @Size(max = 1000)
    private String description;

    @Size(max = 500)
    @Schema(example = "https://www.udemy.com/course/aws-certified-solutions-architect-associate/")
    private String resourceUrl;

    @Size(max = 50)
    @Schema(example = "ONLINE_COURSE", description = "Tipo: ONLINE_COURSE, BOOK, LAB, PRACTICE_EXAM, DOCUMENTATION")
    private String resourceType;

    @Schema(example = "2024-08-30")
    private LocalDate dueDate;
}
