package com.awscertmanager.certifications.application.dto;

import com.awscertmanager.certifications.domain.EvidenceType;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
public class EvidenceResponse {

    private UUID id;
    private EvidenceType evidenceType;
    private String fileUrl;
    private String externalUrl;
    private String fileName;
    private String description;
    private LocalDateTime createdAt;
}
