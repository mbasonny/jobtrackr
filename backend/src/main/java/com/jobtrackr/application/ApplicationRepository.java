package com.jobtrackr.application;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ApplicationRepository extends JpaRepository<JobApplicationEntity, UUID> {

    List<JobApplicationEntity> findByUserIdOrderByAppliedDateDesc(UUID userId);

    List<JobApplicationEntity> findByUserIdAndStatusOrderByAppliedDateDesc(UUID userId, Status status);

    /** Recherche plein texte simple (entreprise ou poste), insensible à la casse. */
    @Query("""
            select a from JobApplicationEntity a
            where a.userId = :userId
              and (lower(a.company) like :pattern or lower(a.position) like :pattern)
            order by a.appliedDate desc
            """)
    List<JobApplicationEntity> search(@Param("userId") UUID userId, @Param("pattern") String pattern);

    @Query("""
            select a from JobApplicationEntity a
            where a.userId = :userId and a.status = :status
              and (lower(a.company) like :pattern or lower(a.position) like :pattern)
            order by a.appliedDate desc
            """)
    List<JobApplicationEntity> searchByStatus(@Param("userId") UUID userId,
                                              @Param("status") Status status,
                                              @Param("pattern") String pattern);

    Optional<JobApplicationEntity> findByIdAndUserId(UUID id, UUID userId);

    long countByUserIdAndStatus(UUID userId, Status status);

    boolean existsByUserId(UUID userId);
}
