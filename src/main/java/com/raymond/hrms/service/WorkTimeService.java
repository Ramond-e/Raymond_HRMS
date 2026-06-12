package com.raymond.hrms.service;

import com.raymond.hrms.entity.Attendance;
import com.raymond.hrms.entity.Employee;
import com.raymond.hrms.exception.HrmsBizException;
import com.raymond.hrms.repository.AttendanceRepository;
import com.raymond.hrms.repository.EmployeeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Service
public class WorkTimeService {

    private static final LocalTime WORK_START = LocalTime.of(9, 0);

    @Autowired
    private AttendanceRepository attendanceRepository;
    @Autowired
    private EmployeeRepository employeeRepository;

    public Attendance getToday(Integer empId) {
        return attendanceRepository.findByEmpIdAndAttendDate(empId, LocalDate.now()).orElse(null);
    }

    public List<Attendance> listByEmployee(Integer empId) {
        return attendanceRepository.findByEmpIdOrderByAttendDateDesc(empId);
    }

    public List<Attendance> listAll() {
        return attendanceRepository.findAllByOrderByAttendDateDesc();
    }

    @Transactional
    public Attendance checkIn(Integer empId) {
        Employee emp = employeeRepository.findById(empId)
                .orElseThrow(() -> new HrmsBizException("员工不存在"));
        if ("离职".equals(emp.getStatus())) {
            throw new HrmsBizException("离职员工不能签到");
        }
        LocalDate today = LocalDate.now();
        Attendance att = attendanceRepository.findByEmpIdAndAttendDate(empId, today)
                .orElseGet(() -> {
                    Attendance a = new Attendance();
                    a.setEmpId(empId);
                    a.setAttendDate(today);
                    a.setAttendType("正常");
                    a.setPenaltyAmount(BigDecimal.ZERO);
                    return a;
                });
        if (att.getSignInTime() != null) {
            throw new HrmsBizException("今日已签到");
        }
        LocalDateTime now = LocalDateTime.now();
        att.setSignInTime(now);
        applyLatePenalty(att, now);
        return attendanceRepository.save(att);
    }

    @Transactional
    public Attendance checkOut(Integer empId) {
        Attendance att = attendanceRepository.findByEmpIdAndAttendDate(empId, LocalDate.now())
                .orElseThrow(() -> new HrmsBizException("请先签到"));
        if (att.getSignOutTime() != null) {
            throw new HrmsBizException("今日已签离");
        }
        att.setSignOutTime(LocalDateTime.now());
        return attendanceRepository.save(att);
    }

    private void applyLatePenalty(Attendance att, LocalDateTime signIn) {
        if (signIn.toLocalTime().isAfter(WORK_START)) {
            long minutes = java.time.Duration.between(
                    LocalDateTime.of(signIn.toLocalDate(), WORK_START), signIn).toMinutes();
            if (minutes >= 120) {
                att.setAttendType("缺勤");
                att.setPenaltyAmount(new BigDecimal("200"));
            } else {
                att.setAttendType("迟到");
                att.setPenaltyAmount(new BigDecimal("50"));
            }
        }
    }
}
