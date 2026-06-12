package com.raymond.hrms.repository;

import com.raymond.hrms.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, Integer> {
    Optional<Employee> findByEmail(String email);
    List<Employee> findByStatusIn(List<String> statuses);
    List<Employee> findByDepId(Integer depId);

    @Query("SELECT e FROM Employee e WHERE e.name LIKE CONCAT('%', :keyword, '%') OR e.email LIKE CONCAT('%', :keyword, '%')")
    List<Employee> search(@Param("keyword") String keyword);
}
