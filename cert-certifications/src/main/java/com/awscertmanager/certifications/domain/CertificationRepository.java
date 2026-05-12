package com.awscertmanager.certifications.domain;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface CertificationRepository extends JpaRepository<Certification, UUID> {

    Optional<Certification> findByCode(String code);

    boolean existsByCode(String code);

    @Query("SELECT c FROM Certification c WHERE " +
           "(:name IS NULL OR LOWER(CAST(c.name AS String)) LIKE LOWER(CONCAT('%', CAST(:name AS String), '%'))) AND " +
           "(:level IS NULL OR c.level = :level) AND " +
           "c.active = true")
    Page<Certification> findActiveCertifications(@Param("name") String name,
                                                  @Param("level") CertificationLevel level,
                                                  Pageable pageable);
}
