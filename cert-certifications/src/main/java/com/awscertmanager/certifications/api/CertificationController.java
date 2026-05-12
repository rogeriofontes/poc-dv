package com.awscertmanager.certifications.api;

import com.awscertmanager.certifications.application.CertificationService;
import com.awscertmanager.certifications.application.dto.CertificationRequest;
import com.awscertmanager.certifications.application.dto.CertificationResponse;
import com.awscertmanager.certifications.domain.CertificationLevel;
import com.awscertmanager.shared.dto.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/certifications")
@RequiredArgsConstructor
@Tag(name = "Certifications", description = "Catálogo de certificações AWS")
public class CertificationController {

    private final CertificationService service;

    @GetMapping
    @Operation(summary = "Listar certificações do catálogo")
    public ResponseEntity<PageResponse<CertificationResponse>> list(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) CertificationLevel level,
            @PageableDefault(size = 20, sort = "name", direction = Sort.Direction.ASC) Pageable pageable) {
        return ResponseEntity.ok(service.findAll(name, level, pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar certificação por ID")
    public ResponseEntity<CertificationResponse> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @PostMapping
    @Operation(summary = "Criar nova certificação no catálogo")
    public ResponseEntity<CertificationResponse> create(@Valid @RequestBody CertificationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar certificação do catálogo")
    public ResponseEntity<CertificationResponse> update(@PathVariable UUID id,
                                                         @Valid @RequestBody CertificationRequest request) {
        return ResponseEntity.ok(service.update(id, request));
    }
}
