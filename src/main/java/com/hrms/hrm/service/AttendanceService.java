package com.hrms.hrm.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import com.hrms.hrm.entity.Attendance;
import com.hrms.hrm.enums.AttendanceStatus;
import com.hrms.hrm.exception.ResourceNotFoundException;
import com.hrms.hrm.repository.AttendanceRepository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AttendanceService {

    private final AttendanceRepository attendanceRepository;

    public List<Attendance> getAllAttendance() {
        return attendanceRepository.findAll();
    }

    public List<Attendance> getAttendanceByEmployee(Long employeeId) {
        return attendanceRepository.findByEmployeeId(employeeId);
    }

    public List<Attendance> getAttendanceByDateRange(Long employeeId, LocalDate startDate, LocalDate endDate) {
        return attendanceRepository.findByEmployeeIdAndDateBetween(employeeId, startDate, endDate);
    }

    public Attendance checkIn(Attendance attendance) {
        // Check if already checked in today
        LocalDate today = LocalDate.now();
        if (attendanceRepository.findByEmployeeIdAndDate(attendance.getEmployee().getId(), today).isPresent()) {
            throw new RuntimeException("Already checked in today");
        }

        attendance.setDate(today);
        attendance.setCheckInTime(LocalTime.now());
        attendance.setStatus(AttendanceStatus.PRESENT);
        return attendanceRepository.save(attendance);
    }

    public Attendance checkOut(Long attendanceId) {
        Attendance attendance = attendanceRepository.findById(attendanceId)
                .orElseThrow(() -> new ResourceNotFoundException("Attendance record not found"));

        attendance.setCheckOutTime(LocalTime.now());

        // Calculate overtime if applicable (assuming 8 hour workday)
        if (attendance.getCheckInTime() != null) {
            long minutesWorked = java.time.Duration.between(
                    attendance.getCheckInTime(),
                    attendance.getCheckOutTime()).toMinutes();

            if (minutesWorked > 480) { // More than 8 hours
                attendance.setOvertimeMinutes((int) (minutesWorked - 480));
            }
        }

        return attendanceRepository.save(attendance);
    }

    public Attendance markAttendance(Attendance attendance) {
        return attendanceRepository.save(attendance);
    }

    public List<Attendance> getCompanyAttendanceByDate(Long companyId, LocalDate date) {
        return attendanceRepository.findByCompanyIdAndDate(companyId, date);
    }
}
