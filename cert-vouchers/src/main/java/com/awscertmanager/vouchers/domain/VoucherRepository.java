package com.awscertmanager.vouchers.domain;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public interface VoucherRepository extends JpaRepository<Voucher, UUID> {

    boolean existsByCode(String code);

    @Query("SELECT v FROM Voucher v WHERE " +
           "(:status IS NULL OR v.status = :status) AND " +
           "(:certificationId IS NULL OR v.certificationId = :certificationId)")
    Page<Voucher> findWithFilters(@Param("status") VoucherStatus status,
                                   @Param("certificationId") UUID certificationId,
                                   Pageable pageable);

    List<Voucher> findByAssignedTo(UUID employeeId);

    @Query("SELECT v FROM Voucher v WHERE v.expiresAt BETWEEN :startDate AND :endDate AND v.status = 'AVAILABLE'")
    List<Voucher> findExpiringAvailable(@Param("startDate") LocalDate startDate,
                                        @Param("endDate") LocalDate endDate);

    @Query("SELECT COUNT(v) FROM Voucher v WHERE v.status = :status")
    long countByStatus(@Param("status") VoucherStatus status);
}
