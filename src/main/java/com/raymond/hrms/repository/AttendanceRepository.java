package com.raymond.hrms.repository;

import com.raymond.hrms.entity.Attendance;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface AttendanceRepository extends JpaRepository<Attendance, Integer> {
    Optional<Attendance> findByEmpIdAndAttendDate(Integer empId, LocalDate attendDate);
    List<Attendance> findByEmpIdOrderByAttendDateDesc(Integer empId);
    List<Attendance> findAllByOrderByAttendDateDesc();
}
