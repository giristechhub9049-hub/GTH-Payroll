package com.payroll.attendance.service;

import com.payroll.attendance.dao.AttendanceDao;
import com.payroll.attendance.model.Attendance;
import com.payroll.common.enums.AttendanceStatus;
import com.payroll.common.exception.BadRequestException;
import com.payroll.common.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Service
@Transactional
public class AttendanceService {

    private final AttendanceDao attendanceDao;

    public AttendanceService(AttendanceDao attendanceDao) {
        this.attendanceDao = attendanceDao;
    }

    public Attendance clockIn(Long userId) {
        LocalDate today = LocalDate.now();
        
        // Check if already clocked in today
        if (attendanceDao.findByUserIdAndDate(userId, today).isPresent()) {
            throw new BadRequestException("Already clocked in for today");
        }

        Attendance attendance = new Attendance(userId, today);
        attendance.setClockIn(LocalTime.now());
        attendance.setStatus(AttendanceStatus.PRESENT);
        
        return attendanceDao.save(attendance);
    }

    public Attendance clockOut(Long userId) {
        LocalDate today = LocalDate.now();
        
        Attendance attendance = attendanceDao.findByUserIdAndDate(userId, today)
                .orElseThrow(() -> new BadRequestException("No clock-in record found for today"));
        
        if (attendance.getClockOut() != null) {
            throw new BadRequestException("Already clocked out for today");
        }

        attendance.setClockOut(LocalTime.now());
        
        // Calculate total hours
        if (attendance.getClockIn() != null) {
            Duration duration = Duration.between(attendance.getClockIn(), attendance.getClockOut());
            double hours = duration.toMinutes() / 60.0;
            attendance.setTotalHours(BigDecimal.valueOf(hours));
        }
        
        return attendanceDao.update(attendance);
    }

    public Attendance getAttendanceById(Long id) {
        return attendanceDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Attendance", "id", id));
    }

    public Attendance getAttendanceByUserIdAndDate(Long userId, LocalDate date) {
        return attendanceDao.findByUserIdAndDate(userId, date)
                .orElseThrow(() -> new ResourceNotFoundException("Attendance", "user_id and date", userId + ", " + date));
    }

    public List<Attendance> getAttendanceByUserId(Long userId) {
        return attendanceDao.findByUserId(userId);
    }

    public List<Attendance> getAttendanceByUserIdAndDateRange(Long userId, LocalDate startDate, LocalDate endDate) {
        return attendanceDao.findByUserIdAndDateRange(userId, startDate, endDate);
    }

    public List<Attendance> getAttendanceByDateRange(LocalDate startDate, LocalDate endDate) {
        return attendanceDao.findByDateRange(startDate, endDate);
    }

    public List<Attendance> getAllAttendance() {
        return attendanceDao.findAll();
    }

    public Attendance updateAttendance(Long id, AttendanceStatus status, String notes) {
        Attendance attendance = attendanceDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Attendance", "id", id));
        
        attendance.setStatus(status);
        attendance.setNotes(notes);
        
        return attendanceDao.update(attendance);
    }

    public void deleteAttendance(Long id) {
        if (!attendanceDao.findById(id).isPresent()) {
            throw new ResourceNotFoundException("Attendance", "id", id);
        }
        attendanceDao.deleteById(id);
    }

    public double getTotalHoursByUserIdAndDateRange(Long userId, LocalDate startDate, LocalDate endDate) {
        return attendanceDao.getTotalHoursByUserIdAndDateRange(userId, startDate, endDate);
    }

    public Attendance createManualAttendance(Long userId, LocalDate date, LocalTime clockIn, 
                                            LocalTime clockOut, AttendanceStatus status, String notes) {
        if (attendanceDao.findByUserIdAndDate(userId, date).isPresent()) {
            throw new BadRequestException("Attendance record already exists for this date");
        }

        Attendance attendance = new Attendance(userId, date);
        attendance.setClockIn(clockIn);
        attendance.setClockOut(clockOut);
        attendance.setStatus(status);
        attendance.setNotes(notes);
        
        // Calculate total hours if both times are provided
        if (clockIn != null && clockOut != null) {
            Duration duration = Duration.between(clockIn, clockOut);
            double hours = duration.toMinutes() / 60.0;
            attendance.setTotalHours(BigDecimal.valueOf(hours));
        }
        
        return attendanceDao.save(attendance);
    }
}
