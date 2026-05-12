package com.awscertmanager.squads.api;

import com.awscertmanager.shared.dto.PageResponse;
import com.awscertmanager.squads.application.SquadService;
import com.awscertmanager.squads.application.dto.AddMemberRequest;
import com.awscertmanager.squads.application.dto.SquadRequest;
import com.awscertmanager.squads.application.dto.SquadResponse;
import com.awscertmanager.squads.domain.SquadStatus;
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
@RequestMapping("/api/v1/squads")
@RequiredArgsConstructor
@Tag(name = "Squads", description = "Gestão de squads e membros")
public class SquadController {

    private final SquadService service;

    @GetMapping
    @Operation(summary = "Listar squads com filtros e paginação")
    public ResponseEntity<PageResponse<SquadResponse>> list(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) SquadStatus status,
            @PageableDefault(size = 20, sort = "name", direction = Sort.Direction.ASC) Pageable pageable) {
        return ResponseEntity.ok(service.findAll(name, status, pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar squad por ID")
    public ResponseEntity<SquadResponse> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @PostMapping
    @Operation(summary = "Criar nova squad")
    public ResponseEntity<SquadResponse> create(@Valid @RequestBody SquadRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar squad")
    public ResponseEntity<SquadResponse> update(@PathVariable UUID id,
                                                 @Valid @RequestBody SquadRequest request) {
        return ResponseEntity.ok(service.update(id, request));
    }

    @PostMapping("/{id}/members")
    @Operation(summary = "Adicionar membro à squad")
    public ResponseEntity<SquadResponse> addMember(@PathVariable UUID id,
                                                    @Valid @RequestBody AddMemberRequest request) {
        return ResponseEntity.ok(service.addMember(id, request));
    }

    @DeleteMapping("/{id}/members/{employeeId}")
    @Operation(summary = "Remover membro da squad")
    public ResponseEntity<SquadResponse> removeMember(@PathVariable UUID id,
                                                       @PathVariable UUID employeeId) {
        return ResponseEntity.ok(service.removeMember(id, employeeId));
    }
}
