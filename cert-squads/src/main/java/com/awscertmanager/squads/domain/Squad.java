package com.awscertmanager.squads.domain;

import com.awscertmanager.shared.domain.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "squads", schema = "squads",
       uniqueConstraints = @UniqueConstraint(name = "uk_squad_name", columnNames = "name"))
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class Squad extends AuditableEntity {

    @Column(nullable = false, length = 150)
    private String name;

    @Column(length = 500)
    private String description;

    @Column(length = 100)
    private String department;

    @Column(name = "leader_id")
    private UUID leaderId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private SquadStatus status = SquadStatus.ACTIVE;

    @OneToMany(mappedBy = "squad", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<SquadMembership> memberships = new ArrayList<>();

    public void addMember(UUID employeeId, MemberRole role) {
        boolean alreadyMember = memberships.stream()
                .anyMatch(m -> m.getEmployeeId().equals(employeeId) && m.getLeftAt() == null);
        if (alreadyMember) {
            return;
        }
        SquadMembership membership = SquadMembership.builder()
                .squad(this)
                .employeeId(employeeId)
                .role(role)
                .build();
        memberships.add(membership);
    }

    public void removeMember(UUID employeeId) {
        memberships.stream()
                .filter(m -> m.getEmployeeId().equals(employeeId) && m.getLeftAt() == null)
                .findFirst()
                .ifPresent(SquadMembership::leave);
    }

    public List<SquadMembership> getActiveMembers() {
        return memberships.stream()
                .filter(m -> m.getLeftAt() == null)
                .toList();
    }
}
