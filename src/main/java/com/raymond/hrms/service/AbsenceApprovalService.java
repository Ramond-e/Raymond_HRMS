package com.raymond.hrms.service;

import com.raymond.hrms.entity.Employee;
import com.raymond.hrms.entity.LeaveRequest;
import com.raymond.hrms.exception.HrmsBizException;
import com.raymond.hrms.repository.EmployeeRepository;
import com.raymond.hrms.repository.LeaveRequestRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AbsenceApprovalService {

    @Autowired
    private LeaveRequestRepository leaveRequestRepository;
    @Autowired
    private EmployeeRepository employeeRepository;

    public List<LeaveRequest> listByEmployee(Integer empId) {
        return leaveRequestRepository.findByEmpIdOrderByStartTimeDesc(empId);
    }

    public List<LeaveRequest> listPending() {
        return leaveRequestRepository.findByStatusOrderByStartTimeDesc("待审批");
    }

    @Transactional
    public LeaveRequest submit(Integer empId, String leaveType, LocalDateTime start, LocalDateTime end, String reason) {
        Employee emp = employeeRepository.findById(empId)
                .orElseThrow(() -> new HrmsBizException("员工不存在"));
        if (emp.getDepId() == null) {
            throw new HrmsBizException("员工未分配部门，无法提交请假");
        }
        LeaveRequest req = new LeaveRequest();
        req.setEmpId(empId);
        req.setLeaveType(leaveType);
        req.setStartTime(start);
        req.setEndTime(end);
        req.setReason(reason);
        req.setStatus("待审批");
        return leaveRequestRepository.save(req);
    }

    @Transactional
    public LeaveRequest approve(Integer id, Integer approverId, boolean approved) {
        LeaveRequest req = leaveRequestRepository.findById(id)
                .orElseThrow(() -> new HrmsBizException("申请不存在"));
        if (!"待审批".equals(req.getStatus())) {
            throw new HrmsBizException("该申请已处理");
        }
        if (req.getEmpId().equals(approverId)) {
            throw new HrmsBizException("不能审批自己的请假申请");
        }
        req.setStatus(approved ? "已通过" : "已驳回");
        req.setApproveTime(LocalDateTime.now());
        req.setApproverId(approverId);
        return leaveRequestRepository.save(req);
    }
}
