package com.awscertmanager.integration;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@DisplayName("Squad com Membros - Integration Tests")
@Transactional
class SquadIntegrationTest extends BaseIntegrationTest {

    @Test
    @DisplayName("deve criar squad e retornar 201")
    void shouldCreateSquad() throws Exception {
        mockMvc.perform(post("/api/v1/squads")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Cloud Platform",
                                  "description": "Equipe de plataforma cloud",
                                  "department": "Engineering"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Cloud Platform"))
                .andExpect(jsonPath("$.department").value("Engineering"))
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.activeMemberCount").value(0));
    }

    @Test
    @DisplayName("deve rejeitar squad com nome duplicado")
    void shouldRejectDuplicateSquadName() throws Exception {
        String body = """
                {
                  "name": "DevOps Team",
                  "department": "Infrastructure"
                }
                """;

        mockMvc.perform(post("/api/v1/squads")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/squads")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("deve adicionar membro à squad")
    void shouldAddMemberToSquad() throws Exception {
        String squadId = createSquad("Security Team");
        String employeeId = createEmployee("Paulo Mendes", "paulo@empresa.com");

        mockMvc.perform(post("/api/v1/squads/" + squadId + "/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "employeeId": "%s",
                                  "role": "LEADER"
                                }
                                """.formatted(employeeId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activeMemberCount").value(1))
                .andExpect(jsonPath("$.members[0].employeeId").value(employeeId))
                .andExpect(jsonPath("$.members[0].role").value("LEADER"));
    }

    @Test
    @DisplayName("deve adicionar múltiplos membros à squad")
    void shouldAddMultipleMembersToSquad() throws Exception {
        String squadId = createSquad("Data Engineering");
        String emp1 = createEmployee("Renata Oliveira", "renata@empresa.com");
        String emp2 = createEmployee("Gabriel Torres", "gabriel@empresa.com");
        String emp3 = createEmployee("Juliana Moura", "juliana@empresa.com");

        addMember(squadId, emp1, "LEADER");
        addMember(squadId, emp2, "MEMBER");
        addMember(squadId, emp3, "MEMBER");

        mockMvc.perform(get("/api/v1/squads/" + squadId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activeMemberCount").value(3))
                .andExpect(jsonPath("$.members", hasSize(3)));
    }

    @Test
    @DisplayName("deve remover membro da squad")
    void shouldRemoveMemberFromSquad() throws Exception {
        String squadId = createSquad("QA Team");
        String emp1 = createEmployee("Marcos Silva", "marcos@empresa.com");
        String emp2 = createEmployee("Camila Rocha", "camila@empresa.com");

        addMember(squadId, emp1, "LEADER");
        addMember(squadId, emp2, "MEMBER");

        mockMvc.perform(delete("/api/v1/squads/" + squadId + "/members/" + emp2))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activeMemberCount").value(1));
    }

    @Test
    @DisplayName("deve listar squads com paginação")
    void shouldListSquadsWithPagination() throws Exception {
        createSquad("Alpha Team");
        createSquad("Beta Team");
        createSquad("Gamma Team");

        mockMvc.perform(get("/api/v1/squads")
                        .param("size", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)))
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.totalPages").value(2));
    }

    @Test
    @DisplayName("deve buscar squad por ID com membros")
    void shouldFindSquadByIdWithMembers() throws Exception {
        String squadId = createSquad("SRE Team");
        String emp = createEmployee("Thiago Nunes", "thiago@empresa.com");
        addMember(squadId, emp, "MEMBER");

        mockMvc.perform(get("/api/v1/squads/" + squadId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("SRE Team"))
                .andExpect(jsonPath("$.members", hasSize(1)))
                .andExpect(jsonPath("$.members[0].role").value("MEMBER"));
    }

    @Test
    @DisplayName("deve atualizar dados da squad")
    void shouldUpdateSquad() throws Exception {
        String squadId = createSquad("Old Name");

        mockMvc.perform(put("/api/v1/squads/" + squadId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "New Name",
                                  "description": "Updated description",
                                  "department": "Product"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("New Name"))
                .andExpect(jsonPath("$.department").value("Product"));
    }

    private String createSquad(String name) throws Exception {
        String response = mockMvc.perform(post("/api/v1/squads")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "%s",
                                  "department": "Engineering"
                                }
                                """.formatted(name)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(response).get("id").asText();
    }

    private String createEmployee(String name, String email) throws Exception {
        String response = mockMvc.perform(post("/api/v1/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "fullName": "%s",
                                  "email": "%s",
                                  "position": "Engineer",
                                  "department": "Engineering"
                                }
                                """.formatted(name, email)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(response).get("id").asText();
    }

    private void addMember(String squadId, String employeeId, String role) throws Exception {
        mockMvc.perform(post("/api/v1/squads/" + squadId + "/members")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "employeeId": "%s",
                                  "role": "%s"
                                }
                                """.formatted(employeeId, role)))
                .andExpect(status().isOk());
    }
}
