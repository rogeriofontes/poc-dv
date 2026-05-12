package com.awscertmanager.certifications.domain;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public interface EmployeeCertificationRepository extends JpaRepository<EmployeeCertification, UUID> {

    List<EmployeeCertification> findByEmployeeId(UUID employeeId);

    @Query("SELECT ec FROM EmployeeCertification ec WHERE " +
           "ec.employeeId = :employeeId AND " +
           "ec.certification.id = :certId AND " +
           "ec.status = 'ACTIVE'")
    List<EmployeeCertification> findActiveByEmployeeAndCertification(
            @Param("employeeId") UUID employeeId,
            @Param("certId") UUID certificationId);

    @Query("SELECT ec FROM EmployeeCertification ec WHERE " +
           "ec.expiresAt BETWEEN :startDate AND :endDate AND " +
           "ec.status <> com.awscertmanager.certifications.domain.CertificationStatus.EXPIRED")
    List<EmployeeCertification> findExpiring(@Param("startDate") LocalDate startDate,
                                              @Param("endDate") LocalDate endDate);

    @Query("SELECT ec FROM EmployeeCertification ec JOIN FETCH ec.certification WHERE " +
           "(:employeeId IS NULL OR ec.employeeId = :employeeId) AND " +
           "(:status IS NULL OR ec.status = :status)")
    Page<EmployeeCertification> findWithFilters(@Param("employeeId") UUID employeeId,
                                                 @Param("status") CertificationStatus status,
                                                 Pageable pageable);
}
