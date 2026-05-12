package com.awscertmanager.employees.domain;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, UUID> {

    Optional<Employee> findByEmail(String email);

    boolean existsByEmail(String email);

    @Query("SELECT e FROM Employee e WHERE " +
           "(:name IS NULL OR LOWER(CAST(e.fullName AS String)) LIKE LOWER(CONCAT('%', CAST(:name AS String), '%'))) AND " +
           "(:department IS NULL OR CAST(e.department AS String) = CAST(:department AS String)) AND " +
           "(:status IS NULL OR e.status = :status)")
    Page<Employee> findWithFilters(@Param("name") String name,
                                   @Param("department") String department,
                                   @Param("status") EmployeeStatus status,
                                   Pageable pageable);
}
