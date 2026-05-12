package com.awscertmanager.studyplans.api;

import com.awscertmanager.shared.dto.PageResponse;
import com.awscertmanager.studyplans.application.StudyPlanService;
import com.awscertmanager.studyplans.application.dto.StudyGoalRequest;
import com.awscertmanager.studyplans.application.dto.StudyPlanRequest;
import com.awscertmanager.studyplans.application.dto.StudyPlanResponse;
import com.awscertmanager.studyplans.domain.StudyPlanStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/study-plans")
@RequiredArgsConstructor
@Tag(name = "Study Plans", description = "Planos de estudo para certificações")
public class StudyPlanController {

    private final StudyPlanService service;

    @GetMapping
    @Operation(summary = "Listar planos de estudo com filtros")
    public ResponseEntity<PageResponse<StudyPlanResponse>> list(
            @RequestParam(required = false) UUID employeeId,
            @RequestParam(required = false) StudyPlanStatus status,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(service.findAll(employeeId, status, pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar plano de estudo por ID")
    public ResponseEntity<StudyPlanResponse> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @PostMapping
    @Operation(summary = "Criar novo plano de estudo")
    public ResponseEntity<StudyPlanResponse> create(@Valid @RequestBody StudyPlanRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar plano de estudo")
    public ResponseEntity<StudyPlanResponse> update(@PathVariable UUID id,
                                                     @Valid @RequestBody StudyPlanRequest request) {
        return ResponseEntity.ok(service.update(id, request));
    }

    @PostMapping("/{id}/goals")
    @Operation(summary = "Adicionar meta de estudo ao plano")
    public ResponseEntity<StudyPlanResponse> addGoal(@PathVariable UUID id,
                                                      @Valid @RequestBody StudyGoalRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.addGoal(id, request));
    }

    @PatchMapping("/{id}/goals/{goalId}/progress")
    @Operation(summary = "Atualizar progresso de uma meta de estudo")
    public ResponseEntity<StudyPlanResponse> updateGoalProgress(
            @PathVariable UUID id,
            @PathVariable UUID goalId,
            @RequestParam int progress) {
        return ResponseEntity.ok(service.updateGoalProgress(id, goalId, progress));
    }

    @PatchMapping("/{id}/start")
    @Operation(summary = "Iniciar plano de estudo")
    public ResponseEntity<StudyPlanResponse> start(@PathVariable UUID id) {
        return ResponseEntity.ok(service.start(id));
    }

    @PatchMapping("/{id}/complete")
    @Operation(summary = "Marcar plano de estudo como concluído")
    public ResponseEntity<StudyPlanResponse> complete(@PathVariable UUID id) {
        return ResponseEntity.ok(service.complete(id));
    }

    @PatchMapping("/{id}/cancel")
    @Operation(summary = "Cancelar plano de estudo")
    public ResponseEntity<StudyPlanResponse> cancel(@PathVariable UUID id) {
        return ResponseEntity.ok(service.cancel(id));
    }
}
