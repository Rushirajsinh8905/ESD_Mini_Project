package com.esd.placement.repository;

import com.esd.placement.entity.AcademicDomain;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DomainRepository extends JpaRepository<AcademicDomain, Long> {
    List<AcademicDomain> findAllByOrderByNameAsc();
}
