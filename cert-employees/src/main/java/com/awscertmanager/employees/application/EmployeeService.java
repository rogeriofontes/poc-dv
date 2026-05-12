package com.awscertmanager.employees.application;

import com.awscertmanager.employees.application.dto.EmployeeRequest;
import com.awscertmanager.employees.application.dto.EmployeeResponse;
import com.awscertmanager.employees.domain.Employee;
import com.awscertmanager.employees.domain.EmployeeRepository;
import com.awscertmanager.employees.domain.EmployeeStatus;
import com.awscertmanager.shared.dto.PageResponse;
import com.awscertmanager.shared.exception.DuplicateResourceException;
import com.awscertmanager.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EmployeeService {

    private final EmployeeRepository repository;
    private final EmployeeMapper mapper;

    public PageResponse<EmployeeResponse> findAll(String name, String department,
                                                   EmployeeStatus status, Pageable pageable) {
        Page<Employee> page = repository.findWithFilters(name, department, status, pageable);
        return PageResponse.of(
                page.getContent().stream().map(mapper::toResponse).toList(),
                page.getNumber(), page.getSize(), page.getTotalElements(),
                page.getTotalPages(), page.isLast());
    }

    public EmployeeResponse findById(UUID id) {
        return mapper.toResponse(findEntityById(id));
    }

    @Transactional
    public EmployeeResponse create(EmployeeRequest request) {
        if (repository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Employee", "email", request.getEmail());
        }
        Employee employee = mapper.toEntity(request);
        return mapper.toResponse(repository.save(employee));
    }

    @Transactional
    public EmployeeResponse update(UUID id, EmployeeRequest request) {
        Employee employee = findEntityById(id);
        repository.findByEmail(request.getEmail())
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new DuplicateResourceException("Employee", "email", request.getEmail());
                });
        mapper.updateEntity(request, employee);
        return mapper.toResponse(repository.save(employee));
    }

    @Transactional
    public void deactivate(UUID id) {
        Employee employee = findEntityById(id);
        employee.deactivate();
        repository.save(employee);
    }

    @Transactional
    public void activate(UUID id) {
        Employee employee = findEntityById(id);
        employee.activate();
        repository.save(employee);
    }

    public Employee findEntityById(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee", id));
    }
}
