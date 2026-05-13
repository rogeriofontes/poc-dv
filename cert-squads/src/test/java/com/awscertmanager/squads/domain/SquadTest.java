package com.awscertmanager.squads.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Squad - Domain Unit Tests")
class SquadTest {

    private Squad buildSquad() {
        return Squad.builder()
                .name("Cloud Team Alpha")
                .description("Squad de infraestrutura cloud")
                .department("Engineering")
                .build();
    }

    @Nested
    @DisplayName("addMember")
    class AddMember {

        @Test
        @DisplayName("deve adicionar membro à squad")
        void shouldAddMember() {
            Squad squad = buildSquad();
            UUID employeeId = UUID.randomUUID();

            squad.addMember(employeeId, MemberRole.MEMBER);

            assertThat(squad.getMemberships()).hasSize(1);
            assertThat(squad.getMemberships().get(0).getEmployeeId()).isEqualTo(employeeId);
            assertThat(squad.getMemberships().get(0).getRole()).isEqualTo(MemberRole.MEMBER);
        }

        @Test
        @DisplayName("deve adicionar líder à squad")
        void shouldAddLeader() {
            Squad squad = buildSquad();
            UUID employeeId = UUID.randomUUID();

            squad.addMember(employeeId, MemberRole.LEADER);

            assertThat(squad.getMemberships()).hasSize(1);
            assertThat(squad.getMemberships().get(0).getRole()).isEqualTo(MemberRole.LEADER);
        }

        @Test
        @DisplayName("não deve duplicar membro ativo")
        void shouldNotDuplicateActiveMember() {
            Squad squad = buildSquad();
            UUID employeeId = UUID.randomUUID();

            squad.addMember(employeeId, MemberRole.MEMBER);
            squad.addMember(employeeId, MemberRole.LEADER);

            assertThat(squad.getMemberships()).hasSize(1);
            assertThat(squad.getMemberships().get(0).getRole()).isEqualTo(MemberRole.MEMBER);
        }

        @Test
        @DisplayName("deve permitir múltiplos membros diferentes")
        void shouldAllowMultipleMembers() {
            Squad squad = buildSquad();
            UUID emp1 = UUID.randomUUID();
            UUID emp2 = UUID.randomUUID();
            UUID emp3 = UUID.randomUUID();

            squad.addMember(emp1, MemberRole.LEADER);
            squad.addMember(emp2, MemberRole.MEMBER);
            squad.addMember(emp3, MemberRole.MEMBER);

            assertThat(squad.getMemberships()).hasSize(3);
        }

        @Test
        @DisplayName("deve re-adicionar membro que saiu da squad")
        void shouldReAddMemberWhoLeft() {
            Squad squad = buildSquad();
            UUID employeeId = UUID.randomUUID();

            squad.addMember(employeeId, MemberRole.MEMBER);
            squad.removeMember(employeeId);
            squad.addMember(employeeId, MemberRole.LEADER);

            long activeCount = squad.getMemberships().stream()
                    .filter(m -> m.getEmployeeId().equals(employeeId) && m.getLeftAt() == null)
                    .count();
            assertThat(activeCount).isEqualTo(1);
        }
    }

    @Nested
    @DisplayName("removeMember")
    class RemoveMember {

        @Test
        @DisplayName("deve marcar membro como saído (leftAt preenchido)")
        void shouldMarkMemberAsLeft() {
            Squad squad = buildSquad();
            UUID employeeId = UUID.randomUUID();
            squad.addMember(employeeId, MemberRole.MEMBER);

            squad.removeMember(employeeId);

            assertThat(squad.getMemberships().get(0).getLeftAt()).isNotNull();
        }

        @Test
        @DisplayName("deve ignorar remoção de membro inexistente")
        void shouldIgnoreNonExistentMember() {
            Squad squad = buildSquad();
            UUID employeeId = UUID.randomUUID();

            squad.removeMember(employeeId);

            assertThat(squad.getMemberships()).isEmpty();
        }

        @Test
        @DisplayName("não deve afetar outros membros ao remover um")
        void shouldNotAffectOtherMembers() {
            Squad squad = buildSquad();
            UUID emp1 = UUID.randomUUID();
            UUID emp2 = UUID.randomUUID();
            squad.addMember(emp1, MemberRole.LEADER);
            squad.addMember(emp2, MemberRole.MEMBER);

            squad.removeMember(emp1);

            assertThat(squad.getActiveMembers()).hasSize(1);
            assertThat(squad.getActiveMembers().get(0).getEmployeeId()).isEqualTo(emp2);
        }
    }

    @Nested
    @DisplayName("getActiveMembers")
    class GetActiveMembers {

        @Test
        @DisplayName("deve retornar apenas membros ativos (sem leftAt)")
        void shouldReturnOnlyActiveMembers() {
            Squad squad = buildSquad();
            UUID emp1 = UUID.randomUUID();
            UUID emp2 = UUID.randomUUID();
            UUID emp3 = UUID.randomUUID();
            squad.addMember(emp1, MemberRole.LEADER);
            squad.addMember(emp2, MemberRole.MEMBER);
            squad.addMember(emp3, MemberRole.MEMBER);

            squad.removeMember(emp2);

            assertThat(squad.getActiveMembers()).hasSize(2);
            assertThat(squad.getActiveMembers())
                    .extracting(SquadMembership::getEmployeeId)
                    .containsExactlyInAnyOrder(emp1, emp3);
        }

        @Test
        @DisplayName("deve retornar lista vazia quando todos saíram")
        void shouldReturnEmptyWhenAllLeft() {
            Squad squad = buildSquad();
            UUID emp1 = UUID.randomUUID();
            squad.addMember(emp1, MemberRole.MEMBER);
            squad.removeMember(emp1);

            assertThat(squad.getActiveMembers()).isEmpty();
        }

        @Test
        @DisplayName("deve retornar lista vazia para squad sem membros")
        void shouldReturnEmptyForNewSquad() {
            Squad squad = buildSquad();

            assertThat(squad.getActiveMembers()).isEmpty();
        }
    }

    @Nested
    @DisplayName("Status padrão")
    class DefaultStatus {

        @Test
        @DisplayName("squad deve ser criada com status ACTIVE por padrão")
        void shouldBeActiveByDefault() {
            Squad squad = buildSquad();

            assertThat(squad.getStatus()).isEqualTo(SquadStatus.ACTIVE);
        }
    }
}
