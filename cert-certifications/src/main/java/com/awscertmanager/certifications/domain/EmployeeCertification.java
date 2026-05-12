package com.awscertmanager.certifications.domain;

import com.awscertmanager.shared.domain.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "employee_certifications", schema = "certifications",
       uniqueConstraints = @UniqueConstraint(
           name = "uk_employee_cert_active",
           columnNames = {"employee_id", "certification_id", "status"}))
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class EmployeeCertification extends AuditableEntity {

    @Column(name = "employee_id", nullable = false)
    private UUID employeeId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "certification_id", nullable = false)
    private Certification certification;

    @Column(name = "obtained_at", nullable = false)
    private LocalDate obtainedAt;

    @Column(name = "expires_at", nullable = false)
    private LocalDate expiresAt;

    @Column(name = "credential_number", length = 100)
    private String credentialNumber;

    @Column(precision = 5, scale = 2)
    private Integer score;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private CertificationStatus status = CertificationStatus.ACTIVE;

    @OneToMany(mappedBy = "employeeCertification", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<CertificationEvidence> evidences = new ArrayList<>();

    public void calculateExpirationDate() {
        if (this.obtainedAt != null && this.certification != null) {
            this.expiresAt = this.obtainedAt.plusYears(this.certification.getValidityYears());
        }
    }

    public void updateStatus() {
        if (this.expiresAt == null) return;
        LocalDate now = LocalDate.now();
        if (now.isAfter(this.expiresAt)) {
            this.status = CertificationStatus.EXPIRED;
        } else if (now.isAfter(this.expiresAt.minusDays(90))) {
            this.status = CertificationStatus.EXPIRING_SOON;
        } else {
            this.status = CertificationStatus.ACTIVE;
        }
    }

    public void addEvidence(CertificationEvidence evidence) {
        evidence.setEmployeeCertification(this);
        this.evidences.add(evidence);
    }
}
