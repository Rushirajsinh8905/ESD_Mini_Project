package com.esd.placement.repository;

import com.esd.placement.entity.OfferStatus;
import com.esd.placement.entity.PlacementOffer;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PlacementOfferRepository extends JpaRepository<PlacementOffer, Long> {
    @Query(value = """
            SELECT o FROM PlacementOffer o JOIN FETCH o.organisation org
            WHERE (:status IS NULL OR o.status = :status)
              AND (:organisationId IS NULL OR org.id = :organisationId)
              AND (:search IS NULL OR LOWER(o.profile) LIKE :search OR LOWER(org.name) LIKE :search)
            """,
            countQuery = """
            SELECT COUNT(o) FROM PlacementOffer o JOIN o.organisation org
            WHERE (:status IS NULL OR o.status = :status)
              AND (:organisationId IS NULL OR org.id = :organisationId)
              AND (:search IS NULL OR LOWER(o.profile) LIKE :search OR LOWER(org.name) LIKE :search)
            """)
    Page<PlacementOffer> search(@Param("status") OfferStatus status,
                                @Param("organisationId") Long organisationId,
                                @Param("search") String search,
                                Pageable pageable);

    @EntityGraph(attributePaths = "organisation")
    List<PlacementOffer> findAllByStatusOrderByDeadlineAsc(OfferStatus status);

    @EntityGraph(attributePaths = "organisation")
    List<PlacementOffer> findAllByOrderByDeadlineAsc();

    @EntityGraph(attributePaths = "organisation")
    Optional<PlacementOffer> findWithOrganisationById(Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT o FROM PlacementOffer o WHERE o.id = :id")
    Optional<PlacementOffer> findByIdForUpdate(@Param("id") Long id);
}
