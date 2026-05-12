package com.awscertmanager.squads.application.dto;

import com.awscertmanager.squads.domain.MemberRole;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Getter;

import java.util.UUID;

@Getter
@Builder
@Schema(description = "Payload para adicionar membro à squad")
public class AddMemberRequest {

    @NotNull(message = "Employee ID is required")
    private UUID employeeId;

    @Schema(description = "Papel do membro na squad", defaultValue = "MEMBER")
    private MemberRole role;
}
