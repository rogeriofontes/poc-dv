package com.awscertmanager.certifications.application.dto;

import com.awscertmanager.certifications.domain.CertificationLevel;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
public class CertificationResponse {

    private UUID id;
    private String name;
    private String code;
    private CertificationLevel level;
    private String description;
    private BigDecimal examCost;
    private Integer validityYears;
    private String prerequisites;
    private Boolean active;
    private LocalDateTime createdAt;
}
