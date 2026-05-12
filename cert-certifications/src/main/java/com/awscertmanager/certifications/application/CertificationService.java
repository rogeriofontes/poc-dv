package com.awscertmanager.certifications.application;

import com.awscertmanager.certifications.application.dto.CertificationRequest;
import com.awscertmanager.certifications.application.dto.CertificationResponse;
import com.awscertmanager.certifications.domain.Certification;
import com.awscertmanager.certifications.domain.CertificationLevel;
import com.awscertmanager.certifications.domain.CertificationRepository;
import com.awscertmanager.shared.dto.PageResponse;
import com.awscertmanager.shared.exception.DuplicateResourceException;
import com.awscertmanager.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CertificationService {

    private final CertificationRepository repository;
    private final CertificationMapper mapper;

    public PageResponse<CertificationResponse> findAll(String name, CertificationLevel level, Pageable pageable) {
        Page<Certification> page = repository.findActiveCertifications(name, level, pageable);
        return PageResponse.of(
                page.getContent().stream().map(mapper::toResponse).toList(),
                page.getNumber(), page.getSize(), page.getTotalElements(),
                page.getTotalPages(), page.isLast());
    }

    public CertificationResponse findById(UUID id) {
        return mapper.toResponse(findEntityById(id));
    }

    @Transactional
    public CertificationResponse create(CertificationRequest request) {
        if (repository.existsByCode(request.getCode())) {
            throw new DuplicateResourceException("Certification", "code", request.getCode());
        }
        Certification cert = mapper.toEntity(request);
        if (cert.getValidityYears() == null) cert.setValidityYears(3);
        return mapper.toResponse(repository.save(cert));
    }

    @Transactional
    public CertificationResponse update(UUID id, CertificationRequest request) {
        Certification cert = findEntityById(id);
        repository.findByCode(request.getCode())
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new DuplicateResourceException("Certification", "code", request.getCode());
                });
        mapper.updateEntity(request, cert);
        return mapper.toResponse(repository.save(cert));
    }

    public Certification findEntityById(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Certification", id));
    }
}
