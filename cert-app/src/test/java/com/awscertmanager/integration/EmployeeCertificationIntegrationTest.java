package com.awscertmanager.integration;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@DisplayName("Cadastro de Certificação - Integration Tests")
@Transactional
class EmployeeCertificationIntegrationTest extends BaseIntegrationTest {

    @Test
    @DisplayName("deve registrar certificação para colaborador e retornar 201")
    void shouldRegisterCertificationForEmployee() throws Exception {
        String employeeId = createEmployee("João Silva", "joao@empresa.com");
        String certificationId = findSeedCertificationId("SAA-C03");

        String request = """
                {
                  "employeeId": "%s",
                  "certificationId": "%s",
                  "obtainedAt": "2024-06-15",
                  "credentialNumber": "AWS-SAA-2024-12345",
                  "score": 850
                }
                """.formatted(employeeId, certificationId);

        mockMvc.perform(post("/api/v1/employee-certifications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.employeeId").value(employeeId))
                .andExpect(jsonPath("$.certification.code").value("SAA-C03"))
                .andExpect(jsonPath("$.obtainedAt").value("2024-06-15"))
                .andExpect(jsonPath("$.expiresAt").value("2027-06-15"))
                .andExpect(jsonPath("$.score").value(850))
                .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    @DisplayName("deve rejeitar certificação duplicada para mesmo colaborador")
    void shouldRejectDuplicateCertification() throws Exception {
        String employeeId = createEmployee("Maria Santos", "maria@empresa.com");
        String certificationId = findSeedCertificationId("DVA-C02");

        String request = """
                {
                  "employeeId": "%s",
                  "certificationId": "%s",
                  "obtainedAt": "2024-01-10",
                  "credentialNumber": "AWS-DVA-2024-001",
                  "score": 800
                }
                """.formatted(employeeId, certificationId);

        mockMvc.perform(post("/api/v1/employee-certifications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/employee-certifications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    @DisplayName("deve listar certificações de um colaborador específico")
    void shouldListCertificationsByEmployee() throws Exception {
        String employeeId = createEmployee("Carlos Oliveira", "carlos@empresa.com");
        String cert1 = findSeedCertificationId("CLF-C02");
        String cert2 = findSeedCertificationId("SOA-C02");

        registerCertification(employeeId, cert1, "2024-03-01");
        registerCertification(employeeId, cert2, "2024-05-15");

        mockMvc.perform(get("/api/v1/employee-certifications/employee/" + employeeId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    @DisplayName("deve validar campos obrigatórios ao registrar certificação")
    void shouldValidateRequiredFields() throws Exception {
        mockMvc.perform(post("/api/v1/employee-certifications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("deve buscar certificação registrada por ID")
    void shouldFindCertificationById() throws Exception {
        String employeeId = createEmployee("Ana Costa", "ana@empresa.com");
        String certificationId = findSeedCertificationId("SAP-C02");

        String responseBody = mockMvc.perform(post("/api/v1/employee-certifications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "employeeId": "%s",
                                  "certificationId": "%s",
                                  "obtainedAt": "2024-08-01",
                                  "credentialNumber": "AWS-SAP-2024-999",
                                  "score": 900
                                }
                                """.formatted(employeeId, certificationId)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        String ecId = objectMapper.readTree(responseBody).get("id").asText();

        mockMvc.perform(get("/api/v1/employee-certifications/" + ecId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.credentialNumber").value("AWS-SAP-2024-999"))
                .andExpect(jsonPath("$.score").value(900));
    }

    private String createEmployee(String name, String email) throws Exception {
        String response = mockMvc.perform(post("/api/v1/employees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "fullName": "%s",
                                  "email": "%s",
                                  "position": "Cloud Engineer",
                                  "department": "Engineering"
                                }
                                """.formatted(name, email)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(response).get("id").asText();
    }

    private String findSeedCertificationId(String code) throws Exception {
        String response = mockMvc.perform(get("/api/v1/certifications")
                        .param("size", "100"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        var content = objectMapper.readTree(response).get("content");
        for (var cert : content) {
            if (code.equals(cert.get("code").asText())) {
                return cert.get("id").asText();
            }
        }
        throw new AssertionError("Seed certification not found: " + code);
    }

    private void registerCertification(String employeeId, String certificationId, String obtainedAt) throws Exception {
        mockMvc.perform(post("/api/v1/employee-certifications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "employeeId": "%s",
                                  "certificationId": "%s",
                                  "obtainedAt": "%s",
                                  "score": 800
                                }
                                """.formatted(employeeId, certificationId, obtainedAt)))
                .andExpect(status().isCreated());
    }
}
