package com.awscertmanager.squads.domain;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface SquadRepository extends JpaRepository<Squad, UUID> {

    boolean existsByName(String name);

    @Query("SELECT s FROM Squad s WHERE " +
           "(:name IS NULL OR LOWER(CAST(s.name AS String)) LIKE LOWER(CONCAT('%', CAST(:name AS String), '%'))) AND " +
           "(:status IS NULL OR s.status = :status)")
    Page<Squad> findWithFilters(@Param("name") String name,
                                @Param("status") SquadStatus status,
                                Pageable pageable);

    @Query("SELECT s FROM Squad s JOIN s.memberships m WHERE m.employeeId = :employeeId AND m.leftAt IS NULL")
    List<Squad> findByEmployeeId(@Param("employeeId") UUID employeeId);
}
