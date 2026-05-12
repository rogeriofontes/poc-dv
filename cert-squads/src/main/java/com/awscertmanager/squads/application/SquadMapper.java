package com.awscertmanager.squads.application;

import com.awscertmanager.squads.application.dto.MembershipResponse;
import com.awscertmanager.squads.application.dto.SquadRequest;
import com.awscertmanager.squads.application.dto.SquadResponse;
import com.awscertmanager.squads.domain.Squad;
import com.awscertmanager.squads.domain.SquadMembership;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(componentModel = "spring")
public interface SquadMapper {

    @Mapping(target = "memberships", ignore = true)
    Squad toEntity(SquadRequest request);

    default SquadResponse toResponse(Squad squad) {
        List<SquadMembership> activeMembers = squad.getActiveMembers();
        return SquadResponse.builder()
                .id(squad.getId())
                .name(squad.getName())
                .description(squad.getDescription())
                .department(squad.getDepartment())
                .leaderId(squad.getLeaderId())
                .status(squad.getStatus())
                .activeMemberCount(activeMembers.size())
                .members(activeMembers.stream().map(this::toMembershipResponse).toList())
                .createdAt(squad.getCreatedAt())
                .updatedAt(squad.getUpdatedAt())
                .build();
    }

    MembershipResponse toMembershipResponse(SquadMembership membership);

    @Mapping(target = "memberships", ignore = true)
    void updateEntity(SquadRequest request, @MappingTarget Squad squad);
}
