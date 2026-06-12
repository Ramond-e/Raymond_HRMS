package com.raymond.hrms.repository;

import com.raymond.hrms.entity.EmpProfileView;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EmpProfileViewRepository extends JpaRepository<EmpProfileView, Integer> {
    List<EmpProfileView> findByStatus(String status);
}
