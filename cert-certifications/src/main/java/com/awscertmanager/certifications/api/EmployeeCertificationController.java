package com.awscertmanager.certifications.api;

import com.awscertmanager.certifications.application.EmployeeCertificationService;
import com.awscertmanager.certifications.application.dto.*;
import com.awscertmanager.certifications.domain.CertificationStatus;
import com.awscertmanager.shared.dto.PageResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/employee-certifications")
@RequiredArgsConstructor
@Tag(name = "Employee Certifications", description = "Certificações obtidas por colaboradores")
public class EmployeeCertificationController {

    private final EmployeeCertificationService service;

    @GetMapping
    @Operation(summary = "Listar certificações de colaboradores com filtros")
    public ResponseEntity<PageResponse<EmployeeCertificationResponse>> list(
            @RequestParam(required = false) UUID employeeId,
            @RequestParam(required = false) CertificationStatus status,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(service.findAll(employeeId, status, pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar certificação de colaborador por ID")
    public ResponseEntity<EmployeeCertificationResponse> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @GetMapping("/employee/{employeeId}")
    @Operation(summary = "Listar todas as certificações de um colaborador")
    public ResponseEntity<List<EmployeeCertificationResponse>> findByEmployee(@PathVariable UUID employeeId) {
        return ResponseEntity.ok(service.findByEmployee(employeeId));
    }

    @PostMapping
    @Operation(summary = "Registrar nova certificação para colaborador")
    public ResponseEntity<EmployeeCertificationResponse> register(
            @Valid @RequestBody EmployeeCertificationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.register(request));
    }

    @PostMapping("/{id}/evidences")
    @Operation(summary = "Adicionar evidência a uma certificação de colaborador")
    public ResponseEntity<EmployeeCertificationResponse> addEvidence(
            @PathVariable UUID id,
            @Valid @RequestBody EvidenceRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.addEvidence(id, request));
    }

    @GetMapping("/expiring")
    @Operation(summary = "Listar certificações expirando nos próximos N dias")
    public ResponseEntity<List<EmployeeCertificationResponse>> findExpiring(
            @RequestParam(defaultValue = "90") int days) {
        return ResponseEntity.ok(service.findExpiring(days));
    }
}
