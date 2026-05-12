package com.awscertmanager.employees.domain;

import com.awscertmanager.shared.domain.AuditableEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "employees", schema = "employees",
       uniqueConstraints = @UniqueConstraint(name = "uk_employee_email", columnNames = "email"))
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class Employee extends AuditableEntity {

    @Column(nullable = false, length = 200)
    private String fullName;

    @Column(nullable = false, length = 150)
    private String email;

    @Column(length = 100)
    private String position;

    @Column(length = 100)
    private String department;

    @Column(length = 50)
    private String phone;

    @Column(length = 100)
    private String awsAccountId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private EmployeeStatus status = EmployeeStatus.ACTIVE;

    public void deactivate() {
        this.status = EmployeeStatus.INACTIVE;
    }

    public void activate() {
        this.status = EmployeeStatus.ACTIVE;
    }

    public boolean isActive() {
        return this.status == EmployeeStatus.ACTIVE;
    }
}
