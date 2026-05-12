package com.awscertmanager.employees.application.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@Schema(description = "Payload para criação/atualização de Employee")
public class EmployeeRequest {

    @NotBlank(message = "Full name is required")
    @Size(min = 2, max = 200, message = "Full name must be between 2 and 200 characters")
    @Schema(description = "Nome completo do colaborador", example = "Maria Silva")
    private String fullName;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    @Size(max = 150, message = "Email must be at most 150 characters")
    @Schema(description = "E-mail corporativo", example = "maria.silva@empresa.com")
    private String email;

    @Size(max = 100, message = "Position must be at most 100 characters")
    @Schema(description = "Cargo", example = "Senior DevOps Engineer")
    private String position;

    @Size(max = 100, message = "Department must be at most 100 characters")
    @Schema(description = "Departamento", example = "Engineering")
    private String department;

    @Size(max = 50, message = "Phone must be at most 50 characters")
    @Schema(description = "Telefone", example = "+55 11 99999-0000")
    private String phone;

    @Size(max = 100, message = "AWS Account ID must be at most 100 characters")
    @Schema(description = "ID da conta AWS Training", example = "aws-123456")
    private String awsAccountId;
}
