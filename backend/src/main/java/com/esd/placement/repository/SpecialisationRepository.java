package com.esd.placement.repository;

import com.esd.placement.entity.Specialisation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SpecialisationRepository extends JpaRepository<Specialisation, Long> {
    List<Specialisation> findAllByOrderByNameAsc();
    List<Specialisation> findAllByDomain_IdOrderByNameAsc(Long domainId);
}
