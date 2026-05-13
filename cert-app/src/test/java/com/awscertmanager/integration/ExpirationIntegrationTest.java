package com.awscertmanager.integration;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@DisplayName("Expiração de Certificações - Integration Tests")
@Transactional
class ExpirationIntegrationTest extends BaseIntegrationTest {

    @Test
    @DisplayName("deve retornar certificações expirando nos próximos 90 dias")
    void shouldFindCertificationsExpiringIn90Days() throws Exception {
        String employeeId = createEmployee("Pedro Lima", "pedro@empresa.com");
        String certId = findSeedCertificationId("SAA-C03");

        LocalDate obtainedExpiringIn60Days = LocalDate.now().minusYears(3).plusDays(60);
        registerCertification(employeeId, certId, obtainedExpiringIn60Days.toString());

        mockMvc.perform(get("/api/v1/employee-certifications/expiring")
                        .param("days", "90"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].certification.code").value("SAA-C03"))
                .andExpect(jsonPath("$[0].status").value("EXPIRING_SOON"));
    }

    @Test
    @DisplayName("não deve retornar certificações que não estão no período de expiração")
    void shouldNotReturnNonExpiringCertifications() throws Exception {
        String employeeId = createEmployee("Lucia Ferreira", "lucia@empresa.com");
        String certId = findSeedCertificationId("CLF-C02");

        LocalDate obtainedRecently = LocalDate.now().minusMonths(6);
        registerCertification(employeeId, certId, obtainedRecently.toString());

        mockMvc.perform(get("/api/v1/employee-certifications/expiring")
                        .param("days", "90"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    @DisplayName("deve retornar certificações expirando em 30 dias (filtro curto)")
    void shouldFindCertificationsExpiringIn30Days() throws Exception {
        String employeeId = createEmployee("Roberto Alves", "roberto@empresa.com");
        String certId = findSeedCertificationId("DVA-C02");

        LocalDate obtainedExpiringIn20Days = LocalDate.now().minusYears(3).plusDays(20);
        registerCertification(employeeId, certId, obtainedExpiringIn20Days.toString());

        mockMvc.perform(get("/api/v1/employee-certifications/expiring")
                        .param("days", "30"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    @DisplayName("deve usar default de 90 dias quando parâmetro não informado")
    void shouldUseDefaultOf90Days() throws Exception {
        String employeeId = createEmployee("Fernanda Costa", "fernanda@empresa.com");
        String certId = findSeedCertificationId("SOA-C02");

        LocalDate obtainedExpiringIn60Days = LocalDate.now().minusYears(3).plusDays(60);
        registerCertification(employeeId, certId, obtainedExpiringIn60Days.toString());

        mockMvc.perform(get("/api/v1/employee-certifications/expiring"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    @DisplayName("deve retornar múltiplas certificações expirando no mesmo período")
    void shouldReturnMultipleExpiringCertifications() throws Exception {
        String emp1 = createEmployee("André Souza", "andre@empresa.com");
        String emp2 = createEmployee("Beatriz Lima", "beatriz@empresa.com");
        String cert1 = findSeedCertificationId("SAP-C02");
        String cert2 = findSeedCertificationId("ANS-C01");

        LocalDate expiring = LocalDate.now().minusYears(3).plusDays(45);
        registerCertification(emp1, cert1, expiring.toString());
        registerCertification(emp2, cert2, expiring.toString());

        mockMvc.perform(get("/api/v1/employee-certifications/expiring")
                        .param("days", "90"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    @DisplayName("não deve retornar certificações já expiradas na consulta de expiring")
    void shouldNotReturnAlreadyExpiredCertifications() throws Exception {
        String employeeId = createEmployee("Carlos Ribeiro", "carlos.r@empresa.com");
        String certId = findSeedCertificationId("DOP-C02");

        LocalDate expired = LocalDate.now().minusYears(4);
        registerCertification(employeeId, certId, expired.toString());

        mockMvc.perform(get("/api/v1/employee-certifications/expiring")
                        .param("days", "365"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    @DisplayName("deve filtrar certificações por status na listagem paginada")
    void shouldFilterByStatusInPaginatedList() throws Exception {
        String employeeId = createEmployee("Diana Santos", "diana@empresa.com");
        String certId = findSeedCertificationId("MLA-C01");

        LocalDate recentObtained = LocalDate.now().minusMonths(1);
        registerCertification(employeeId, certId, recentObtained.toString());

        mockMvc.perform(get("/api/v1/employee-certifications")
                        .param("status", "ACTIVE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].status").value("ACTIVE"));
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

    private void registerCertification(String employeeId, String certId, String obtainedAt) throws Exception {
        mockMvc.perform(post("/api/v1/employee-certifications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "employeeId": "%s",
                                  "certificationId": "%s",
                                  "obtainedAt": "%s",
                                  "score": 800
                                }
                                """.formatted(employeeId, certId, obtainedAt)))
                .andExpect(status().isCreated());
    }
}
