package com.esd.placement.repository;

import com.esd.placement.entity.ApplicationStatus;
import com.esd.placement.entity.PlacementApplication;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface PlacementApplicationRepository extends JpaRepository<PlacementApplication, Long> {
    Optional<PlacementApplication> findByOffer_IdAndStudent_Id(Long offerId, Long studentId);
    Optional<PlacementApplication> findByIdAndOffer_Id(Long id, Long offerId);
    List<PlacementApplication> findByOffer_IdAndStudent_IdIn(Long offerId, Collection<Long> studentIds);
    long countByOffer_IdAndStatus(Long offerId, ApplicationStatus status);
}
