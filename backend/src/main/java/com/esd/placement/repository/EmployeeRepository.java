package com.esd.placement.repository;

import com.esd.placement.entity.Employee;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {
    @EntityGraph(attributePaths = "department")
    Optional<Employee> findByEmailIgnoreCase(String email);
}
