package com.awscertmanager.employees.application.dto;

import com.awscertmanager.employees.domain.EmployeeStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
@Schema(description = "Resposta com dados do Employee")
public class EmployeeResponse {

    private UUID id;
    private String fullName;
    private String email;
    private String position;
    private String department;
    private String phone;
    private String awsAccountId;
    private EmployeeStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
