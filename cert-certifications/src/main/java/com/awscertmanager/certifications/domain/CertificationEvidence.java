package com.awscertmanager.certifications.domain;

import com.awscertmanager.shared.domain.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "certification_evidences", schema = "certifications")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class CertificationEvidence extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_certification_id", nullable = false)
    private EmployeeCertification employeeCertification;

    @Enumerated(EnumType.STRING)
    @Column(name = "evidence_type", nullable = false, length = 30)
    private EvidenceType evidenceType;

    @Column(name = "file_url", length = 500)
    private String fileUrl;

    @Column(name = "external_url", length = 500)
    private String externalUrl;

    @Column(name = "file_name", length = 200)
    private String fileName;

    @Column(length = 500)
    private String description;
}
