package com.awscertmanager.squads.application.dto;

import com.awscertmanager.squads.domain.MemberRole;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
public class MembershipResponse {

    private UUID id;
    private UUID employeeId;
    private MemberRole role;
    private LocalDateTime joinedAt;
}
