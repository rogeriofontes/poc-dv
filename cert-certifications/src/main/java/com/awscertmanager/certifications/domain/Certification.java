package com.awscertmanager.certifications.domain;

import com.awscertmanager.shared.domain.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "certifications", schema = "certifications",
       uniqueConstraints = @UniqueConstraint(name = "uk_certification_code", columnNames = "code"))
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class Certification extends BaseEntity {

    @Column(nullable = false, length = 200)
    private String name;

    @Column(nullable = false, length = 20, unique = true)
    private String code;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CertificationLevel level;

    @Column(length = 1000)
    private String description;

    @Column(name = "exam_cost", precision = 10, scale = 2)
    private BigDecimal examCost;

    @Column(name = "validity_years", nullable = false)
    @Builder.Default
    private Integer validityYears = 3;

    @Column(length = 500)
    private String prerequisites;

    @Column(nullable = false)
    @Builder.Default
    private Boolean active = true;
}
