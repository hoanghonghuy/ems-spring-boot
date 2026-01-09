package com.globits.repository;

import com.globits.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long>, JpaSpecificationExecutor<Employee> {
    
    boolean existsByCode(String code);

    boolean existsByEmail(String email);

    boolean existsByCodeAndIdNot(String code, Long id);
    boolean existsByEmailAndIdNot(String email, Long id);
}
