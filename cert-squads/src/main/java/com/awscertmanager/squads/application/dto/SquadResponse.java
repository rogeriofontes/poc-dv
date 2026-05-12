package com.awscertmanager.squads.application.dto;

import com.awscertmanager.squads.domain.SquadStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Getter
@Builder
@Schema(description = "Resposta com dados da Squad")
public class SquadResponse {

    private UUID id;
    private String name;
    private String description;
    private String department;
    private UUID leaderId;
    private SquadStatus status;
    private int activeMemberCount;
    private List<MembershipResponse> members;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
