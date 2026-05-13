package com.awscertmanager.certifications.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("EmployeeCertification - Domain Unit Tests")
class EmployeeCertificationTest {

    private Certification buildCertification(int validityYears) {
        return Certification.builder()
                .name("AWS Solutions Architect Associate")
                .code("SAA-C03")
                .level(CertificationLevel.ASSOCIATE)
                .examCost(new BigDecimal("150.00"))
                .validityYears(validityYears)
                .active(true)
                .build();
    }

    private EmployeeCertification buildEC(LocalDate obtainedAt, Certification cert) {
        return EmployeeCertification.builder()
                .employeeId(UUID.randomUUID())
                .certification(cert)
                .obtainedAt(obtainedAt)
                .credentialNumber("AWS-SAA-2024-12345")
                .score(850)
                .build();
    }

    @Nested
    @DisplayName("calculateExpirationDate")
    class CalculateExpirationDate {

        @Test
        @DisplayName("deve calcular data de expiração com base nos anos de validade da certificação")
        void shouldCalculateExpirationDateBasedOnValidityYears() {
            Certification cert = buildCertification(3);
            LocalDate obtainedAt = LocalDate.of(2024, 6, 15);
            EmployeeCertification ec = buildEC(obtainedAt, cert);

            ec.calculateExpirationDate();

            assertThat(ec.getExpiresAt()).isEqualTo(LocalDate.of(2027, 6, 15));
        }

        @Test
        @DisplayName("deve lidar com certificação de 1 ano de validade")
        void shouldHandleOneYearValidity() {
            Certification cert = buildCertification(1);
            LocalDate obtainedAt = LocalDate.of(2024, 1, 1);
            EmployeeCertification ec = buildEC(obtainedAt, cert);

            ec.calculateExpirationDate();

            assertThat(ec.getExpiresAt()).isEqualTo(LocalDate.of(2025, 1, 1));
        }

        @Test
        @DisplayName("deve lidar com data obtida em 29 de fevereiro (ano bissexto)")
        void shouldHandleLeapYearDate() {
            Certification cert = buildCertification(3);
            LocalDate obtainedAt = LocalDate.of(2024, 2, 29);
            EmployeeCertification ec = buildEC(obtainedAt, cert);

            ec.calculateExpirationDate();

            assertThat(ec.getExpiresAt()).isEqualTo(LocalDate.of(2027, 2, 28));
        }

        @Test
        @DisplayName("não deve calcular se obtainedAt for null")
        void shouldNotCalculateIfObtainedAtIsNull() {
            Certification cert = buildCertification(3);
            EmployeeCertification ec = EmployeeCertification.builder()
                    .employeeId(UUID.randomUUID())
                    .certification(cert)
                    .build();

            ec.calculateExpirationDate();

            assertThat(ec.getExpiresAt()).isNull();
        }

        @Test
        @DisplayName("não deve calcular se certification for null")
        void shouldNotCalculateIfCertificationIsNull() {
            EmployeeCertification ec = EmployeeCertification.builder()
                    .employeeId(UUID.randomUUID())
                    .obtainedAt(LocalDate.now())
                    .build();

            ec.calculateExpirationDate();

            assertThat(ec.getExpiresAt()).isNull();
        }
    }

    @Nested
    @DisplayName("updateStatus")
    class UpdateStatus {

        @Test
        @DisplayName("deve marcar como ACTIVE quando faltam mais de 90 dias para expirar")
        void shouldBeActiveWhenMoreThan90DaysToExpire() {
            Certification cert = buildCertification(3);
            LocalDate obtainedAt = LocalDate.now().minusMonths(6);
            EmployeeCertification ec = buildEC(obtainedAt, cert);
            ec.calculateExpirationDate();

            ec.updateStatus();

            assertThat(ec.getStatus()).isEqualTo(CertificationStatus.ACTIVE);
        }

        @Test
        @DisplayName("deve marcar como EXPIRING_SOON quando faltam 90 dias ou menos")
        void shouldBeExpiringSoonWhenLessThan90Days() {
            Certification cert = buildCertification(3);
            LocalDate obtainedAt = LocalDate.now().minusYears(3).plusDays(60);
            EmployeeCertification ec = buildEC(obtainedAt, cert);
            ec.calculateExpirationDate();

            ec.updateStatus();

            assertThat(ec.getStatus()).isEqualTo(CertificationStatus.EXPIRING_SOON);
        }

        @Test
        @DisplayName("deve marcar como EXPIRED quando a data de expiração já passou")
        void shouldBeExpiredWhenPastExpirationDate() {
            Certification cert = buildCertification(3);
            LocalDate obtainedAt = LocalDate.now().minusYears(4);
            EmployeeCertification ec = buildEC(obtainedAt, cert);
            ec.calculateExpirationDate();

            ec.updateStatus();

            assertThat(ec.getStatus()).isEqualTo(CertificationStatus.EXPIRED);
        }

        @Test
        @DisplayName("deve marcar como EXPIRED exatamente no dia seguinte à expiração")
        void shouldBeExpiredOneDayAfterExpiration() {
            Certification cert = buildCertification(3);
            LocalDate obtainedAt = LocalDate.now().minusYears(3).minusDays(1);
            EmployeeCertification ec = buildEC(obtainedAt, cert);
            ec.calculateExpirationDate();

            ec.updateStatus();

            assertThat(ec.getStatus()).isEqualTo(CertificationStatus.EXPIRED);
        }

        @Test
        @DisplayName("não deve alterar status se expiresAt for null")
        void shouldNotChangeStatusIfExpiresAtIsNull() {
            EmployeeCertification ec = EmployeeCertification.builder()
                    .employeeId(UUID.randomUUID())
                    .status(CertificationStatus.ACTIVE)
                    .build();

            ec.updateStatus();

            assertThat(ec.getStatus()).isEqualTo(CertificationStatus.ACTIVE);
        }

        @Test
        @DisplayName("deve ser ACTIVE no limite exato de 90 dias (boundary exclusivo)")
        void shouldBeActiveAtExactly90Days() {
            Certification cert = buildCertification(3);
            LocalDate obtainedAt = LocalDate.now().minusYears(3).plusDays(90);
            EmployeeCertification ec = buildEC(obtainedAt, cert);
            ec.calculateExpirationDate();

            ec.updateStatus();

            assertThat(ec.getStatus()).isEqualTo(CertificationStatus.ACTIVE);
        }

        @Test
        @DisplayName("deve marcar EXPIRING_SOON a 89 dias da expiração")
        void shouldBeExpiringSoonAt89Days() {
            Certification cert = buildCertification(3);
            LocalDate obtainedAt = LocalDate.now().minusYears(3).plusDays(89);
            EmployeeCertification ec = buildEC(obtainedAt, cert);
            ec.calculateExpirationDate();

            ec.updateStatus();

            assertThat(ec.getStatus()).isEqualTo(CertificationStatus.EXPIRING_SOON);
        }
    }

    @Nested
    @DisplayName("addEvidence")
    class AddEvidence {

        @Test
        @DisplayName("deve adicionar evidência e vincular à certificação do colaborador")
        void shouldAddEvidenceAndLink() {
            Certification cert = buildCertification(3);
            EmployeeCertification ec = buildEC(LocalDate.now(), cert);

            CertificationEvidence evidence = CertificationEvidence.builder()
                    .evidenceType(EvidenceType.PDF_CERTIFICATE)
                    .fileName("cert.pdf")
                    .fileUrl("https://s3.example.com/cert.pdf")
                    .build();

            ec.addEvidence(evidence);

            assertThat(ec.getEvidences()).hasSize(1);
            assertThat(ec.getEvidences().get(0).getEmployeeCertification()).isEqualTo(ec);
        }
    }
}
