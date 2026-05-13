package com.awscertmanager.integration;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@DisplayName("Vouchers e Custo - Integration Tests")
@Transactional
class VoucherIntegrationTest extends BaseIntegrationTest {

    @Test
    @DisplayName("deve criar voucher FULL_DISCOUNT com valor e retornar 201")
    void shouldCreateFullDiscountVoucher() throws Exception {
        mockMvc.perform(post("/api/v1/vouchers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "code": "AWS-VCH-2024-FULL-001",
                                  "voucherType": "FULL_DISCOUNT",
                                  "value": 300.00,
                                  "expiresAt": "%s",
                                  "source": "AWS Partner Program"
                                }
                                """.formatted(LocalDate.now().plusDays(90))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value("AWS-VCH-2024-FULL-001"))
                .andExpect(jsonPath("$.voucherType").value("FULL_DISCOUNT"))
                .andExpect(jsonPath("$.value").value(300.00))
                .andExpect(jsonPath("$.status").value("AVAILABLE"))
                .andExpect(jsonPath("$.source").value("AWS Partner Program"));
    }

    @Test
    @DisplayName("deve criar voucher PARTIAL_DISCOUNT com percentual")
    void shouldCreatePartialDiscountVoucher() throws Exception {
        mockMvc.perform(post("/api/v1/vouchers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "code": "AWS-VCH-2024-PART-001",
                                  "voucherType": "PARTIAL_DISCOUNT",
                                  "value": 150.00,
                                  "discountPercentage": 50,
                                  "expiresAt": "%s",
                                  "source": "AWS Summit"
                                }
                                """.formatted(LocalDate.now().plusDays(60))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.voucherType").value("PARTIAL_DISCOUNT"))
                .andExpect(jsonPath("$.discountPercentage").value(50))
                .andExpect(jsonPath("$.value").value(150.00));
    }

    @Test
    @DisplayName("deve criar voucher FREE_RETAKE")
    void shouldCreateFreeRetakeVoucher() throws Exception {
        mockMvc.perform(post("/api/v1/vouchers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "code": "AWS-VCH-2024-RETAKE-001",
                                  "voucherType": "FREE_RETAKE",
                                  "expiresAt": "%s"
                                }
                                """.formatted(LocalDate.now().plusDays(180))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.voucherType").value("FREE_RETAKE"));
    }

    @Test
    @DisplayName("deve rejeitar voucher com código duplicado")
    void shouldRejectDuplicateVoucherCode() throws Exception {
        String body = """
                {
                  "code": "AWS-VCH-DUP-001",
                  "voucherType": "FULL_DISCOUNT",
                  "value": 300.00,
                  "expiresAt": "%s"
                }
                """.formatted(LocalDate.now().plusDays(30));

        mockMvc.perform(post("/api/v1/vouchers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/v1/vouchers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("deve atribuir voucher a colaborador e alterar status para RESERVED")
    void shouldAssignVoucherToEmployee() throws Exception {
        String voucherId = createVoucher("AWS-VCH-ASSIGN-001", "FULL_DISCOUNT", "300.00");
        String employeeId = createEmployee("Marcos Assign", "marcos.assign@empresa.com");

        mockMvc.perform(patch("/api/v1/vouchers/" + voucherId + "/assign/" + employeeId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("RESERVED"))
                .andExpect(jsonPath("$.assignedTo").value(employeeId))
                .andExpect(jsonPath("$.value").value(300.00));
    }

    @Test
    @DisplayName("deve marcar voucher reservado como utilizado")
    void shouldMarkVoucherAsUsed() throws Exception {
        String voucherId = createVoucher("AWS-VCH-USE-001", "FULL_DISCOUNT", "300.00");
        String employeeId = createEmployee("Ana Used", "ana.used@empresa.com");

        mockMvc.perform(patch("/api/v1/vouchers/" + voucherId + "/assign/" + employeeId))
                .andExpect(status().isOk());

        mockMvc.perform(patch("/api/v1/vouchers/" + voucherId + "/use"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("USED"))
                .andExpect(jsonPath("$.value").value(300.00));
    }

    @Test
    @DisplayName("deve liberar voucher reservado de volta para disponível")
    void shouldReleaseReservedVoucher() throws Exception {
        String voucherId = createVoucher("AWS-VCH-RELEASE-001", "FULL_DISCOUNT", "300.00");
        String employeeId = createEmployee("Carlos Release", "carlos.release@empresa.com");

        mockMvc.perform(patch("/api/v1/vouchers/" + voucherId + "/assign/" + employeeId))
                .andExpect(status().isOk());

        mockMvc.perform(patch("/api/v1/vouchers/" + voucherId + "/release"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("AVAILABLE"))
                .andExpect(jsonPath("$.assignedTo").doesNotExist());
    }

    @Test
    @DisplayName("deve falhar ao marcar voucher disponível como utilizado")
    void shouldFailToMarkAvailableAsUsed() throws Exception {
        String voucherId = createVoucher("AWS-VCH-FAIL-001", "FULL_DISCOUNT", "300.00");

        mockMvc.perform(patch("/api/v1/vouchers/" + voucherId + "/use"))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    @DisplayName("deve listar vouchers expirando em N dias")
    void shouldListExpiringVouchers() throws Exception {
        createVoucherWithExpiration("AWS-VCH-EXP-001", LocalDate.now().plusDays(15));
        createVoucherWithExpiration("AWS-VCH-EXP-002", LocalDate.now().plusDays(200));

        mockMvc.perform(get("/api/v1/vouchers/expiring")
                        .param("days", "30"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].code").value("AWS-VCH-EXP-001"));
    }

    @Test
    @DisplayName("deve listar vouchers de um colaborador")
    void shouldListVouchersByEmployee() throws Exception {
        String voucherId = createVoucher("AWS-VCH-EMP-001", "FULL_DISCOUNT", "300.00");
        String employeeId = createEmployee("Diana Voucher", "diana.voucher@empresa.com");

        mockMvc.perform(patch("/api/v1/vouchers/" + voucherId + "/assign/" + employeeId))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/vouchers/employee/" + employeeId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].value").value(300.00));
    }

    @Test
    @DisplayName("deve filtrar vouchers por status na listagem paginada")
    void shouldFilterVouchersByStatus() throws Exception {
        createVoucher("AWS-VCH-FILTER-001", "FULL_DISCOUNT", "300.00");
        String voucherId2 = createVoucher("AWS-VCH-FILTER-002", "FULL_DISCOUNT", "150.00");
        String emp = createEmployee("Filter Test", "filter@empresa.com");
        mockMvc.perform(patch("/api/v1/vouchers/" + voucherId2 + "/assign/" + emp))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/vouchers")
                        .param("status", "AVAILABLE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].code").value("AWS-VCH-FILTER-001"));
    }

    @Test
    @DisplayName("fluxo completo de custo: criar voucher alto valor, atribuir, usar")
    void shouldTrackVoucherCostThroughLifecycle() throws Exception {
        String voucherId = createVoucher("AWS-VCH-COST-TRACK", "FULL_DISCOUNT", "500.00");
        String employeeId = createEmployee("Premium User", "premium@empresa.com");

        mockMvc.perform(get("/api/v1/vouchers/" + voucherId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.value").value(500.00));

        mockMvc.perform(patch("/api/v1/vouchers/" + voucherId + "/assign/" + employeeId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.value").value(500.00))
                .andExpect(jsonPath("$.status").value("RESERVED"));

        mockMvc.perform(patch("/api/v1/vouchers/" + voucherId + "/use"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.value").value(500.00))
                .andExpect(jsonPath("$.status").value("USED"));
    }

    private String createVoucher(String code, String type, String value) throws Exception {
        String response = mockMvc.perform(post("/api/v1/vouchers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "code": "%s",
                                  "voucherType": "%s",
                                  "value": %s,
                                  "expiresAt": "%s",
                                  "source": "Test"
                                }
                                """.formatted(code, type, value, LocalDate.now().plusDays(90))))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(response).get("id").asText();
    }

    private void createVoucherWithExpiration(String code, LocalDate expiresAt) throws Exception {
        mockMvc.perform(post("/api/v1/vouchers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "code": "%s",
                                  "voucherType": "FULL_DISCOUNT",
                                  "value": 300.00,
                                  "expiresAt": "%s"
                                }
                                """.formatted(code, expiresAt)))
                .andExpect(status().isCreated());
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
}
