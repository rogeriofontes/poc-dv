package com.awscertmanager.certifications.application;

import com.awscertmanager.certifications.application.dto.*;
import com.awscertmanager.certifications.domain.Certification;
import com.awscertmanager.certifications.domain.CertificationEvidence;
import com.awscertmanager.certifications.domain.EmployeeCertification;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface CertificationMapper {

    Certification toEntity(CertificationRequest request);

    CertificationResponse toResponse(Certification certification);

    void updateEntity(CertificationRequest request, @MappingTarget Certification certification);

    @Mapping(target = "certification", source = "employeeCertification.certification")
    EmployeeCertificationResponse toEmployeeCertResponse(EmployeeCertification employeeCertification);

    EvidenceResponse toEvidenceResponse(CertificationEvidence evidence);

    @Mapping(target = "employeeCertification", ignore = true)
    CertificationEvidence toEvidenceEntity(EvidenceRequest request);
}
