package com.awscertmanager.vouchers.api;

import com.awscertmanager.shared.dto.PageResponse;
import com.awscertmanager.vouchers.application.VoucherService;
import com.awscertmanager.vouchers.application.dto.VoucherRequest;
import com.awscertmanager.vouchers.application.dto.VoucherResponse;
import com.awscertmanager.vouchers.domain.VoucherStatus;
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
@RequestMapping("/api/v1/vouchers")
@RequiredArgsConstructor
@Tag(name = "Vouchers", description = "Gestão de vouchers de exame AWS")
public class VoucherController {

    private final VoucherService service;

    @GetMapping
    @Operation(summary = "Listar vouchers com filtros")
    public ResponseEntity<PageResponse<VoucherResponse>> list(
            @RequestParam(required = false) VoucherStatus status,
            @RequestParam(required = false) UUID certificationId,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(service.findAll(status, certificationId, pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar voucher por ID")
    public ResponseEntity<VoucherResponse> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @PostMapping
    @Operation(summary = "Criar novo voucher")
    public ResponseEntity<VoucherResponse> create(@Valid @RequestBody VoucherRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @PatchMapping("/{id}/assign/{employeeId}")
    @Operation(summary = "Atribuir voucher a um colaborador")
    public ResponseEntity<VoucherResponse> assign(@PathVariable UUID id,
                                                   @PathVariable UUID employeeId) {
        return ResponseEntity.ok(service.assign(id, employeeId));
    }

    @PatchMapping("/{id}/use")
    @Operation(summary = "Marcar voucher como utilizado")
    public ResponseEntity<VoucherResponse> markUsed(@PathVariable UUID id) {
        return ResponseEntity.ok(service.markUsed(id));
    }

    @PatchMapping("/{id}/release")
    @Operation(summary = "Liberar voucher reservado")
    public ResponseEntity<VoucherResponse> release(@PathVariable UUID id) {
        return ResponseEntity.ok(service.release(id));
    }

    @GetMapping("/expiring")
    @Operation(summary = "Listar vouchers expirando nos próximos N dias")
    public ResponseEntity<List<VoucherResponse>> findExpiring(
            @RequestParam(defaultValue = "30") int days) {
        return ResponseEntity.ok(service.findExpiring(days));
    }

    @GetMapping("/employee/{employeeId}")
    @Operation(summary = "Listar vouchers atribuídos a um colaborador")
    public ResponseEntity<List<VoucherResponse>> findByEmployee(@PathVariable UUID employeeId) {
        return ResponseEntity.ok(service.findByEmployee(employeeId));
    }
}
