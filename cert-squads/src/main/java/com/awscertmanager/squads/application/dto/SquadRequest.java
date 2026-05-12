package com.awscertmanager.squads.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Getter;

import java.util.UUID;

@Getter
@Builder
@Schema(description = "Payload para criação/atualização de Squad")
public class SquadRequest {

    @NotBlank(message = "Squad name is required")
    @Size(min = 2, max = 150, message = "Name must be between 2 and 150 characters")
    @Schema(description = "Nome da squad", example = "Cloud Platform")
    private String name;

    @Size(max = 500, message = "Description must be at most 500 characters")
    @Schema(description = "Descrição da squad", example = "Equipe responsável pela infraestrutura cloud AWS")
    private String description;

    @Size(max = 100, message = "Department must be at most 100 characters")
    @Schema(description = "Departamento", example = "Engineering")
    private String department;

    @Schema(description = "ID do líder da squad")
    private UUID leaderId;
}
