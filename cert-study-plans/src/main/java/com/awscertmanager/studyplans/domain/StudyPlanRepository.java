package com.awscertmanager.studyplans.domain;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface StudyPlanRepository extends JpaRepository<StudyPlan, UUID> {

    List<StudyPlan> findByEmployeeId(UUID employeeId);

    @Query("SELECT sp FROM StudyPlan sp WHERE " +
           "(:employeeId IS NULL OR sp.employeeId = :employeeId) AND " +
           "(:status IS NULL OR sp.status = :status)")
    Page<StudyPlan> findWithFilters(@Param("employeeId") UUID employeeId,
                                    @Param("status") StudyPlanStatus status,
                                    Pageable pageable);
}
