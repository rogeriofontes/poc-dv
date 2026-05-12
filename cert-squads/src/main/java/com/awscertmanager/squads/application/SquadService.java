package com.awscertmanager.squads.application;

import com.awscertmanager.employees.application.EmployeeService;
import com.awscertmanager.shared.dto.PageResponse;
import com.awscertmanager.shared.exception.DuplicateResourceException;
import com.awscertmanager.shared.exception.ResourceNotFoundException;
import com.awscertmanager.squads.application.dto.AddMemberRequest;
import com.awscertmanager.squads.application.dto.SquadRequest;
import com.awscertmanager.squads.application.dto.SquadResponse;
import com.awscertmanager.squads.domain.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SquadService {

    private final SquadRepository repository;
    private final SquadMapper mapper;
    private final EmployeeService employeeService;

    public PageResponse<SquadResponse> findAll(String name, SquadStatus status, Pageable pageable) {
        Page<Squad> page = repository.findWithFilters(name, status, pageable);
        return PageResponse.of(
                page.getContent().stream().map(mapper::toResponse).toList(),
                page.getNumber(), page.getSize(), page.getTotalElements(),
                page.getTotalPages(), page.isLast());
    }

    public SquadResponse findById(UUID id) {
        return mapper.toResponse(findEntityById(id));
    }

    @Transactional
    public SquadResponse create(SquadRequest request) {
        if (repository.existsByName(request.getName())) {
            throw new DuplicateResourceException("Squad", "name", request.getName());
        }
        if (request.getLeaderId() != null) {
            employeeService.findEntityById(request.getLeaderId());
        }
        Squad squad = mapper.toEntity(request);
        return mapper.toResponse(repository.save(squad));
    }

    @Transactional
    public SquadResponse update(UUID id, SquadRequest request) {
        Squad squad = findEntityById(id);
        mapper.updateEntity(request, squad);
        return mapper.toResponse(repository.save(squad));
    }

    @Transactional
    public SquadResponse addMember(UUID squadId, AddMemberRequest request) {
        Squad squad = findEntityById(squadId);
        employeeService.findEntityById(request.getEmployeeId());
        MemberRole role = request.getRole() != null ? request.getRole() : MemberRole.MEMBER;
        squad.addMember(request.getEmployeeId(), role);
        return mapper.toResponse(repository.save(squad));
    }

    @Transactional
    public SquadResponse removeMember(UUID squadId, UUID employeeId) {
        Squad squad = findEntityById(squadId);
        squad.removeMember(employeeId);
        return mapper.toResponse(repository.save(squad));
    }

    private Squad findEntityById(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Squad", id));
    }
}
