package com.awscertmanager.vouchers.application;

import com.awscertmanager.employees.application.EmployeeService;
import com.awscertmanager.shared.dto.PageResponse;
import com.awscertmanager.shared.exception.DuplicateResourceException;
import com.awscertmanager.shared.exception.ResourceNotFoundException;
import com.awscertmanager.vouchers.application.dto.VoucherRequest;
import com.awscertmanager.vouchers.application.dto.VoucherResponse;
import com.awscertmanager.vouchers.domain.Voucher;
import com.awscertmanager.vouchers.domain.VoucherRepository;
import com.awscertmanager.vouchers.domain.VoucherStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class VoucherService {

    private final VoucherRepository repository;
    private final VoucherMapper mapper;
    private final EmployeeService employeeService;

    public PageResponse<VoucherResponse> findAll(VoucherStatus status, UUID certificationId, Pageable pageable) {
        Page<Voucher> page = repository.findWithFilters(status, certificationId, pageable);
        return PageResponse.of(
                page.getContent().stream().map(mapper::toResponse).toList(),
                page.getNumber(), page.getSize(), page.getTotalElements(),
                page.getTotalPages(), page.isLast());
    }

    public VoucherResponse findById(UUID id) {
        return mapper.toResponse(findEntityById(id));
    }

    @Transactional
    public VoucherResponse create(VoucherRequest request) {
        if (repository.existsByCode(request.getCode())) {
            throw new DuplicateResourceException("Voucher", "code", request.getCode());
        }
        Voucher voucher = mapper.toEntity(request);
        return mapper.toResponse(repository.save(voucher));
    }

    @Transactional
    public VoucherResponse assign(UUID voucherId, UUID employeeId) {
        Voucher voucher = findEntityById(voucherId);
        employeeService.findEntityById(employeeId);
        voucher.assign(employeeId);
        return mapper.toResponse(repository.save(voucher));
    }

    @Transactional
    public VoucherResponse markUsed(UUID voucherId) {
        Voucher voucher = findEntityById(voucherId);
        voucher.markUsed();
        return mapper.toResponse(repository.save(voucher));
    }

    @Transactional
    public VoucherResponse release(UUID voucherId) {
        Voucher voucher = findEntityById(voucherId);
        voucher.release();
        return mapper.toResponse(repository.save(voucher));
    }

    public List<VoucherResponse> findExpiring(int days) {
        LocalDate now = LocalDate.now();
        return repository.findExpiringAvailable(now, now.plusDays(days)).stream()
                .map(mapper::toResponse)
                .toList();
    }

    public List<VoucherResponse> findByEmployee(UUID employeeId) {
        return repository.findByAssignedTo(employeeId).stream()
                .map(mapper::toResponse)
                .toList();
    }

    private Voucher findEntityById(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Voucher", id));
    }
}
