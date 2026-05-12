package com.awscertmanager.certifications.application.dto;

import com.awscertmanager.certifications.domain.CertificationStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Getter
@Builder
public class EmployeeCertificationResponse {

    private UUID id;
    private UUID employeeId;
    private CertificationResponse certification;
    private LocalDate obtainedAt;
    private LocalDate expiresAt;
    private String credentialNumber;
    private Integer score;
    private CertificationStatus status;
    private List<EvidenceResponse> evidences;
    private LocalDateTime createdAt;
}
