package com.awscertmanager.studyplans.application.dto;

import com.awscertmanager.studyplans.domain.StudyPlanStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Getter
@Builder
public class StudyPlanResponse {

    private UUID id;
    private String title;
    private String description;
    private UUID employeeId;
    private UUID certificationId;
    private UUID mentorId;
    private LocalDate startDate;
    private LocalDate targetExamDate;
    private StudyPlanStatus status;
    private Integer progressPercentage;
    private List<StudyGoalResponse> goals;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
