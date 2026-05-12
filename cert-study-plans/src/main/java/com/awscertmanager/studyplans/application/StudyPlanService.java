package com.awscertmanager.studyplans.application;

import com.awscertmanager.employees.application.EmployeeService;
import com.awscertmanager.certifications.application.CertificationService;
import com.awscertmanager.shared.dto.PageResponse;
import com.awscertmanager.shared.exception.BusinessException;
import com.awscertmanager.shared.exception.ResourceNotFoundException;
import com.awscertmanager.studyplans.application.dto.*;
import com.awscertmanager.studyplans.domain.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StudyPlanService {

    private final StudyPlanRepository repository;
    private final StudyPlanMapper mapper;
    private final EmployeeService employeeService;
    private final CertificationService certificationService;

    public PageResponse<StudyPlanResponse> findAll(UUID employeeId, StudyPlanStatus status, Pageable pageable) {
        Page<StudyPlan> page = repository.findWithFilters(employeeId, status, pageable);
        return PageResponse.of(
                page.getContent().stream().map(mapper::toResponse).toList(),
                page.getNumber(), page.getSize(), page.getTotalElements(),
                page.getTotalPages(), page.isLast());
    }

    public StudyPlanResponse findById(UUID id) {
        return mapper.toResponse(findEntityById(id));
    }

    @Transactional
    public StudyPlanResponse create(StudyPlanRequest request) {
        employeeService.findEntityById(request.getEmployeeId());
        certificationService.findEntityById(request.getCertificationId());
        if (request.getMentorId() != null) {
            employeeService.findEntityById(request.getMentorId());
        }
        StudyPlan plan = mapper.toEntity(request);
        return mapper.toResponse(repository.save(plan));
    }

    @Transactional
    public StudyPlanResponse update(UUID id, StudyPlanRequest request) {
        StudyPlan plan = findEntityById(id);
        mapper.updateEntity(request, plan);
        return mapper.toResponse(repository.save(plan));
    }

    @Transactional
    public StudyPlanResponse addGoal(UUID planId, StudyGoalRequest request) {
        StudyPlan plan = findEntityById(planId);
        StudyGoal goal = mapper.toGoalEntity(request);
        plan.addGoal(goal);
        return mapper.toResponse(repository.save(plan));
    }

    @Transactional
    public StudyPlanResponse updateGoalProgress(UUID planId, UUID goalId, int progress) {
        StudyPlan plan = findEntityById(planId);
        StudyGoal goal = plan.getGoals().stream()
                .filter(g -> g.getId().equals(goalId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("StudyGoal", goalId));
        goal.updateProgress(progress);
        plan.recalculateProgress();
        return mapper.toResponse(repository.save(plan));
    }

    @Transactional
    public StudyPlanResponse start(UUID id) {
        StudyPlan plan = findEntityById(id);
        if (plan.getStatus() != StudyPlanStatus.DRAFT) {
            throw new BusinessException("Study plan can only be started from DRAFT status");
        }
        plan.start();
        return mapper.toResponse(repository.save(plan));
    }

    @Transactional
    public StudyPlanResponse complete(UUID id) {
        StudyPlan plan = findEntityById(id);
        plan.complete();
        return mapper.toResponse(repository.save(plan));
    }

    @Transactional
    public StudyPlanResponse cancel(UUID id) {
        StudyPlan plan = findEntityById(id);
        plan.cancel();
        return mapper.toResponse(repository.save(plan));
    }

    private StudyPlan findEntityById(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("StudyPlan", id));
    }
}
