package com.awscertmanager.studyplans.domain;

import com.awscertmanager.shared.domain.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "study_goals", schema = "study_plans")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class StudyGoal extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "study_plan_id", nullable = false)
    private StudyPlan studyPlan;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(length = 1000)
    private String description;

    @Column(name = "resource_url", length = 500)
    private String resourceUrl;

    @Column(name = "resource_type", length = 50)
    private String resourceType;

    @Column(name = "due_date")
    private LocalDate dueDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private GoalStatus status = GoalStatus.PENDING;

    @Column(name = "progress_percentage")
    @Builder.Default
    private Integer progressPercentage = 0;

    @Column(name = "order_index")
    @Builder.Default
    private Integer orderIndex = 0;

    public void updateProgress(int percentage) {
        this.progressPercentage = Math.min(100, Math.max(0, percentage));
        if (this.progressPercentage == 100) {
            this.status = GoalStatus.COMPLETED;
        } else if (this.progressPercentage > 0) {
            this.status = GoalStatus.IN_PROGRESS;
        }
    }
}
