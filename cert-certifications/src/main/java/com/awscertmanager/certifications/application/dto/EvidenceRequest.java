package com.awscertmanager.certifications.application.dto;

import com.awscertmanager.certifications.domain.EvidenceType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@Schema(description = "Payload para adicionar evidência de certificação")
public class EvidenceRequest {

    @NotNull(message = "Evidence type is required")
    private EvidenceType evidenceType;

    @Size(max = 500)
    @Schema(example = "https://storage.example.com/certs/certificate.pdf")
    private String fileUrl;

    @Size(max = 500)
    @Schema(example = "https://www.credly.com/badges/abc-123")
    private String externalUrl;

    @Size(max = 200)
    private String fileName;

    @Size(max = 500)
    private String description;
}
