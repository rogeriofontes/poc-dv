package com.awscertmanager.vouchers.domain;

import com.awscertmanager.shared.exception.BusinessException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;

@DisplayName("Voucher - Domain Unit Tests")
class VoucherTest {

    private Voucher buildAvailableVoucher(BigDecimal value, LocalDate expiresAt) {
        return Voucher.builder()
                .code("AWS-VCH-" + UUID.randomUUID().toString().substring(0, 8))
                .voucherType(VoucherType.FULL_DISCOUNT)
                .value(value)
                .expiresAt(expiresAt)
                .source("AWS Partner Program")
                .build();
    }

    @Nested
    @DisplayName("assign")
    class Assign {

        @Test
        @DisplayName("deve atribuir voucher disponível a um colaborador")
        void shouldAssignAvailableVoucher() {
            Voucher voucher = buildAvailableVoucher(new BigDecimal("300.00"), LocalDate.now().plusDays(30));
            UUID employeeId = UUID.randomUUID();

            voucher.assign(employeeId);

            assertThat(voucher.getStatus()).isEqualTo(VoucherStatus.RESERVED);
            assertThat(voucher.getAssignedTo()).isEqualTo(employeeId);
            assertThat(voucher.getAssignedAt()).isNotNull();
        }

        @Test
        @DisplayName("deve lançar exceção ao atribuir voucher já reservado")
        void shouldThrowWhenAssigningReservedVoucher() {
            Voucher voucher = buildAvailableVoucher(new BigDecimal("300.00"), LocalDate.now().plusDays(30));
            voucher.assign(UUID.randomUUID());

            assertThatThrownBy(() -> voucher.assign(UUID.randomUUID()))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("not available");
        }

        @Test
        @DisplayName("deve lançar exceção ao atribuir voucher expirado")
        void shouldThrowWhenAssigningExpiredVoucher() {
            Voucher voucher = buildAvailableVoucher(new BigDecimal("300.00"), LocalDate.now().minusDays(1));

            assertThatThrownBy(() -> voucher.assign(UUID.randomUUID()))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("expired");
        }

        @Test
        @DisplayName("deve lançar exceção ao atribuir voucher já utilizado")
        void shouldThrowWhenAssigningUsedVoucher() {
            Voucher voucher = buildAvailableVoucher(new BigDecimal("300.00"), LocalDate.now().plusDays(30));
            voucher.assign(UUID.randomUUID());
            voucher.markUsed();

            assertThatThrownBy(() -> voucher.assign(UUID.randomUUID()))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("not available");
        }
    }

    @Nested
    @DisplayName("markUsed")
    class MarkUsed {

        @Test
        @DisplayName("deve marcar voucher reservado como utilizado")
        void shouldMarkReservedVoucherAsUsed() {
            Voucher voucher = buildAvailableVoucher(new BigDecimal("300.00"), LocalDate.now().plusDays(30));
            voucher.assign(UUID.randomUUID());

            voucher.markUsed();

            assertThat(voucher.getStatus()).isEqualTo(VoucherStatus.USED);
            assertThat(voucher.getUsedAt()).isNotNull();
        }

        @Test
        @DisplayName("deve lançar exceção ao marcar voucher disponível como utilizado")
        void shouldThrowWhenMarkingAvailableAsUsed() {
            Voucher voucher = buildAvailableVoucher(new BigDecimal("300.00"), LocalDate.now().plusDays(30));

            assertThatThrownBy(voucher::markUsed)
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("Only reserved");
        }
    }

    @Nested
    @DisplayName("release")
    class Release {

        @Test
        @DisplayName("deve liberar voucher reservado de volta para disponível")
        void shouldReleaseReservedVoucher() {
            Voucher voucher = buildAvailableVoucher(new BigDecimal("300.00"), LocalDate.now().plusDays(30));
            voucher.assign(UUID.randomUUID());

            voucher.release();

            assertThat(voucher.getStatus()).isEqualTo(VoucherStatus.AVAILABLE);
            assertThat(voucher.getAssignedTo()).isNull();
            assertThat(voucher.getAssignedAt()).isNull();
        }

        @Test
        @DisplayName("deve lançar exceção ao liberar voucher disponível")
        void shouldThrowWhenReleasingAvailableVoucher() {
            Voucher voucher = buildAvailableVoucher(new BigDecimal("300.00"), LocalDate.now().plusDays(30));

            assertThatThrownBy(voucher::release)
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("Only reserved");
        }
    }

    @Nested
    @DisplayName("checkExpiration")
    class CheckExpiration {

        @Test
        @DisplayName("deve marcar como EXPIRED quando data de expiração já passou e não foi utilizado")
        void shouldExpireWhenPastDate() {
            Voucher voucher = buildAvailableVoucher(new BigDecimal("300.00"), LocalDate.now().minusDays(1));

            voucher.checkExpiration();

            assertThat(voucher.getStatus()).isEqualTo(VoucherStatus.EXPIRED);
        }

        @Test
        @DisplayName("não deve expirar voucher já utilizado")
        void shouldNotExpireUsedVoucher() {
            Voucher voucher = buildAvailableVoucher(new BigDecimal("300.00"), LocalDate.now().plusDays(30));
            voucher.assign(UUID.randomUUID());
            voucher.markUsed();

            voucher.checkExpiration();

            assertThat(voucher.getStatus()).isEqualTo(VoucherStatus.USED);
        }

        @Test
        @DisplayName("não deve expirar voucher com data futura")
        void shouldNotExpireVoucherWithFutureDate() {
            Voucher voucher = buildAvailableVoucher(new BigDecimal("300.00"), LocalDate.now().plusDays(30));

            voucher.checkExpiration();

            assertThat(voucher.getStatus()).isEqualTo(VoucherStatus.AVAILABLE);
        }
    }

    @Nested
    @DisplayName("Custo e Valor")
    class CostAndValue {

        @Test
        @DisplayName("voucher FULL_DISCOUNT deve ter valor total")
        void fullDiscountShouldHaveFullValue() {
            Voucher voucher = Voucher.builder()
                    .code("AWS-VCH-FULL-001")
                    .voucherType(VoucherType.FULL_DISCOUNT)
                    .value(new BigDecimal("300.00"))
                    .expiresAt(LocalDate.now().plusDays(90))
                    .build();

            assertThat(voucher.getValue()).isEqualByComparingTo(new BigDecimal("300.00"));
            assertThat(voucher.getVoucherType()).isEqualTo(VoucherType.FULL_DISCOUNT);
        }

        @Test
        @DisplayName("voucher PARTIAL_DISCOUNT deve ter percentual de desconto")
        void partialDiscountShouldHavePercentage() {
            Voucher voucher = Voucher.builder()
                    .code("AWS-VCH-PART-001")
                    .voucherType(VoucherType.PARTIAL_DISCOUNT)
                    .value(new BigDecimal("150.00"))
                    .discountPercentage(50)
                    .expiresAt(LocalDate.now().plusDays(90))
                    .build();

            assertThat(voucher.getDiscountPercentage()).isEqualTo(50);
            assertThat(voucher.getValue()).isEqualByComparingTo(new BigDecimal("150.00"));
        }

        @Test
        @DisplayName("voucher FREE_RETAKE não precisa de valor monetário")
        void freeRetakeShouldWork() {
            Voucher voucher = Voucher.builder()
                    .code("AWS-VCH-RETAKE-001")
                    .voucherType(VoucherType.FREE_RETAKE)
                    .expiresAt(LocalDate.now().plusDays(90))
                    .build();

            assertThat(voucher.getVoucherType()).isEqualTo(VoucherType.FREE_RETAKE);
            assertThat(voucher.getValue()).isNull();
        }

        @Test
        @DisplayName("fluxo completo: criar, atribuir, usar voucher de alto valor")
        void fullLifecycleWithCost() {
            Voucher voucher = Voucher.builder()
                    .code("AWS-VCH-PREMIUM-001")
                    .voucherType(VoucherType.FULL_DISCOUNT)
                    .value(new BigDecimal("500.00"))
                    .expiresAt(LocalDate.now().plusDays(180))
                    .source("AWS Enterprise Support")
                    .build();

            assertThat(voucher.getStatus()).isEqualTo(VoucherStatus.AVAILABLE);

            UUID employeeId = UUID.randomUUID();
            voucher.assign(employeeId);
            assertThat(voucher.getStatus()).isEqualTo(VoucherStatus.RESERVED);
            assertThat(voucher.getValue()).isEqualByComparingTo(new BigDecimal("500.00"));

            voucher.markUsed();
            assertThat(voucher.getStatus()).isEqualTo(VoucherStatus.USED);
            assertThat(voucher.getValue()).isEqualByComparingTo(new BigDecimal("500.00"));
        }
    }
}
