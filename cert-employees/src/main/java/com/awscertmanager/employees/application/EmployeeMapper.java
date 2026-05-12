package com.awscertmanager.employees.application;

import com.awscertmanager.employees.application.dto.EmployeeRequest;
import com.awscertmanager.employees.application.dto.EmployeeResponse;
import com.awscertmanager.employees.domain.Employee;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface EmployeeMapper {

    Employee toEntity(EmployeeRequest request);

    EmployeeResponse toResponse(Employee employee);

    void updateEntity(EmployeeRequest request, @MappingTarget Employee employee);
}
