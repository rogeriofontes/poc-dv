package com.awscertmanager.studyplans.application.dto;

import com.awscertmanager.studyplans.domain.GoalStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
public class StudyGoalResponse {

    private UUID id;
    private String title;
    private String description;
    private String resourceUrl;
    private String resourceType;
    private LocalDate dueDate;
    private GoalStatus status;
    private Integer progressPercentage;
    private Integer orderIndex;
    private LocalDateTime createdAt;
}
