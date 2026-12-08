package com.esd.placement.repository;

import com.esd.placement.entity.ApplicationStatus;
import com.esd.placement.entity.Student;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long> {
    Optional<Student> findByEmailIgnoreCase(String email);

    @Query(value = """
            SELECT DISTINCT s FROM Student s
            LEFT JOIN PlacementApplication a ON a.student.id = s.id AND a.offer.id = :offerId
            WHERE (:domainId IS NULL OR s.domain.id = :domainId)
              AND (:specialisationId IS NULL OR s.specialisation.id = :specialisationId)
              AND (:minimumCgpa IS NULL OR s.cgpa >= :minimumCgpa)
              AND (:search IS NULL OR LOWER(s.rollNumber) LIKE :search
                   OR LOWER(s.email) LIKE :search
                   OR LOWER(CONCAT(s.firstName, ' ', COALESCE(s.lastName, ''))) LIKE :search)
              AND (:onlyApplicants = false OR a.id IS NOT NULL)
              AND (:onlyNonApplicants = false OR a.id IS NULL)
              AND (:applicationStatus IS NULL OR a.status = :applicationStatus)
            """,
            countQuery = """
            SELECT COUNT(DISTINCT s.id) FROM Student s
            LEFT JOIN PlacementApplication a ON a.student.id = s.id AND a.offer.id = :offerId
            WHERE (:domainId IS NULL OR s.domain.id = :domainId)
              AND (:specialisationId IS NULL OR s.specialisation.id = :specialisationId)
              AND (:minimumCgpa IS NULL OR s.cgpa >= :minimumCgpa)
              AND (:search IS NULL OR LOWER(s.rollNumber) LIKE :search
                   OR LOWER(s.email) LIKE :search
                   OR LOWER(CONCAT(s.firstName, ' ', COALESCE(s.lastName, ''))) LIKE :search)
              AND (:onlyApplicants = false OR a.id IS NOT NULL)
              AND (:onlyNonApplicants = false OR a.id IS NULL)
              AND (:applicationStatus IS NULL OR a.status = :applicationStatus)
            """)
    Page<Student> findCandidates(@Param("offerId") Long offerId,
                                 @Param("domainId") Long domainId,
                                 @Param("specialisationId") Long specialisationId,
                                 @Param("minimumCgpa") BigDecimal minimumCgpa,
                                 @Param("search") String search,
                                 @Param("onlyApplicants") boolean onlyApplicants,
                                 @Param("onlyNonApplicants") boolean onlyNonApplicants,
                                 @Param("applicationStatus") ApplicationStatus applicationStatus,
                                 Pageable pageable);
}
