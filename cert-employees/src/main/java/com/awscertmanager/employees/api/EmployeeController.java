package com.awscertmanager.employees.api;

import com.awscertmanager.employees.application.EmployeeService;
import com.awscertmanager.employees.application.dto.EmployeeRequest;
import com.awscertmanager.employees.application.dto.EmployeeResponse;
import com.awscertmanager.employees.domain.EmployeeStatus;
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
@RequestMapping("/api/v1/employees")
@RequiredArgsConstructor
@Tag(name = "Employees", description = "Gestão de colaboradores")
public class EmployeeController {

    private final EmployeeService service;

    @GetMapping
    @Operation(summary = "Listar colaboradores com filtros e paginação")
    public ResponseEntity<PageResponse<EmployeeResponse>> list(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String department,
            @RequestParam(required = false) EmployeeStatus status,
            @PageableDefault(size = 20, sort = "fullName", direction = Sort.Direction.ASC) Pageable pageable) {
        return ResponseEntity.ok(service.findAll(name, department, status, pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar colaborador por ID")
    public ResponseEntity<EmployeeResponse> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @PostMapping
    @Operation(summary = "Criar novo colaborador")
    public ResponseEntity<EmployeeResponse> create(@Valid @RequestBody EmployeeRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar colaborador")
    public ResponseEntity<EmployeeResponse> update(@PathVariable UUID id,
                                                    @Valid @RequestBody EmployeeRequest request) {
        return ResponseEntity.ok(service.update(id, request));
    }

    @PatchMapping("/{id}/deactivate")
    @Operation(summary = "Desativar colaborador (soft delete)")
    public ResponseEntity<Void> deactivate(@PathVariable UUID id) {
        service.deactivate(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/activate")
    @Operation(summary = "Reativar colaborador")
    public ResponseEntity<Void> activate(@PathVariable UUID id) {
        service.activate(id);
        return ResponseEntity.noContent().build();
    }
}
