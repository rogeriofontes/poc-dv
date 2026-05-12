package com.awscertmanager.studyplans.domain;

import com.awscertmanager.shared.domain.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "study_plans", schema = "study_plans")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class StudyPlan extends AuditableEntity {

    @Column(nullable = false, length = 200)
    private String title;

    @Column(length = 1000)
    private String description;

    @Column(name = "employee_id", nullable = false)
    private UUID employeeId;

    @Column(name = "certification_id", nullable = false)
    private UUID certificationId;

    @Column(name = "mentor_id")
    private UUID mentorId;

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "target_exam_date")
    private LocalDate targetExamDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private StudyPlanStatus status = StudyPlanStatus.DRAFT;

    @Column(name = "progress_percentage")
    @Builder.Default
    private Integer progressPercentage = 0;

    @OneToMany(mappedBy = "studyPlan", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("orderIndex ASC")
    @Builder.Default
    private List<StudyGoal> goals = new ArrayList<>();

    public void addGoal(StudyGoal goal) {
        goal.setStudyPlan(this);
        goal.setOrderIndex(this.goals.size());
        this.goals.add(goal);
    }

    public void recalculateProgress() {
        if (goals.isEmpty()) {
            this.progressPercentage = 0;
            return;
        }
        int totalProgress = goals.stream()
                .mapToInt(StudyGoal::getProgressPercentage)
                .sum();
        this.progressPercentage = totalProgress / goals.size();
    }

    public void start() {
        this.status = StudyPlanStatus.IN_PROGRESS;
        if (this.startDate == null) {
            this.startDate = LocalDate.now();
        }
    }

    public void complete() {
        this.status = StudyPlanStatus.COMPLETED;
        this.progressPercentage = 100;
    }

    public void cancel() {
        this.status = StudyPlanStatus.CANCELLED;
    }
}
