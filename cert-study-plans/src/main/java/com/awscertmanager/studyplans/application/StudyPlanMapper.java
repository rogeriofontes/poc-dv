package com.awscertmanager.studyplans.application;

import com.awscertmanager.studyplans.application.dto.*;
import com.awscertmanager.studyplans.domain.StudyGoal;
import com.awscertmanager.studyplans.domain.StudyPlan;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface StudyPlanMapper {

    @Mapping(target = "goals", ignore = true)
    StudyPlan toEntity(StudyPlanRequest request);

    StudyPlanResponse toResponse(StudyPlan studyPlan);

    StudyGoalResponse toGoalResponse(StudyGoal goal);

    @Mapping(target = "studyPlan", ignore = true)
    @Mapping(target = "orderIndex", ignore = true)
    StudyGoal toGoalEntity(StudyGoalRequest request);

    @Mapping(target = "goals", ignore = true)
    void updateEntity(StudyPlanRequest request, @MappingTarget StudyPlan plan);
}
