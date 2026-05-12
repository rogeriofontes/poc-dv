package com.awscertmanager.certifications.application;

import com.awscertmanager.certifications.application.dto.*;
import com.awscertmanager.certifications.domain.*;
import com.awscertmanager.employees.application.EmployeeService;
import com.awscertmanager.shared.dto.PageResponse;
import com.awscertmanager.shared.exception.BusinessException;
import com.awscertmanager.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EmployeeCertificationService {

    private final EmployeeCertificationRepository repository;
    private final CertificationService certificationService;
    private final EmployeeService employeeService;
    private final CertificationMapper mapper;

    public PageResponse<EmployeeCertificationResponse> findAll(UUID employeeId,
                                                                CertificationStatus status,
                                                                Pageable pageable) {
        Page<EmployeeCertification> page = repository.findWithFilters(employeeId, status, pageable);
        return PageResponse.of(
                page.getContent().stream().map(mapper::toEmployeeCertResponse).toList(),
                page.getNumber(), page.getSize(), page.getTotalElements(),
                page.getTotalPages(), page.isLast());
    }

    public EmployeeCertificationResponse findById(UUID id) {
        return mapper.toEmployeeCertResponse(findEntityById(id));
    }

    public List<EmployeeCertificationResponse> findByEmployee(UUID employeeId) {
        return repository.findByEmployeeId(employeeId).stream()
                .map(mapper::toEmployeeCertResponse)
                .toList();
    }

    @Transactional
    public EmployeeCertificationResponse register(EmployeeCertificationRequest request) {
        employeeService.findEntityById(request.getEmployeeId());
        Certification cert = certificationService.findEntityById(request.getCertificationId());

        List<EmployeeCertification> existing = repository
                .findActiveByEmployeeAndCertification(request.getEmployeeId(), request.getCertificationId());
        if (!existing.isEmpty()) {
            throw new BusinessException("Employee already has an active certification of type: " + cert.getCode());
        }

        EmployeeCertification ec = EmployeeCertification.builder()
                .employeeId(request.getEmployeeId())
                .certification(cert)
                .obtainedAt(request.getObtainedAt())
                .credentialNumber(request.getCredentialNumber())
                .score(request.getScore())
                .build();
        ec.calculateExpirationDate();
        ec.updateStatus();

        return mapper.toEmployeeCertResponse(repository.save(ec));
    }

    @Transactional
    public EmployeeCertificationResponse addEvidence(UUID employeeCertId, EvidenceRequest request) {
        EmployeeCertification ec = findEntityById(employeeCertId);
        CertificationEvidence evidence = mapper.toEvidenceEntity(request);
        ec.addEvidence(evidence);
        return mapper.toEmployeeCertResponse(repository.save(ec));
    }

    public List<EmployeeCertificationResponse> findExpiring(int days) {
        LocalDate now = LocalDate.now();
        return repository.findExpiring(now, now.plusDays(days)).stream()
                .map(mapper::toEmployeeCertResponse)
                .toList();
    }

    private EmployeeCertification findEntityById(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("EmployeeCertification", id));
    }
}
