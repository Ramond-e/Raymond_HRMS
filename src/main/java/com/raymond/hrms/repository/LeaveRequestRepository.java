package com.raymond.hrms.repository;

import com.raymond.hrms.entity.LeaveRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LeaveRequestRepository extends JpaRepository<LeaveRequest, Integer> {
    List<LeaveRequest> findByEmpIdOrderByStartTimeDesc(Integer empId);
    List<LeaveRequest> findByStatusOrderByStartTimeDesc(String status);
    List<LeaveRequest> findByApproverIdAndStatus(Integer approverId, String status);
}
