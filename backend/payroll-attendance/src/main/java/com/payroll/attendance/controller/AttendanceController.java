package com.payroll.attendance.controller;

import com.payroll.attendance.model.Attendance;
import com.payroll.attendance.service.AttendanceService;
import com.payroll.common.dto.ApiResponse;
import com.payroll.common.enums.AttendanceStatus;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@RestController
@RequestMapping("/api/attendance")
public class AttendanceController {

    private final AttendanceService attendanceService;

    public AttendanceController(AttendanceService attendanceService) {
        this.attendanceService = attendanceService;
    }

    @PostMapping("/clock-in")
    public ResponseEntity<ApiResponse<Attendance>> clockIn(@RequestParam Long userId) {
        Attendance attendance = attendanceService.clockIn(userId);
        return ResponseEntity.ok(ApiResponse.success("Clocked in successfully", attendance));
    }

    @PostMapping("/clock-out")
    public ResponseEntity<ApiResponse<Attendance>> clockOut(@RequestParam Long userId) {
        Attendance attendance = attendanceService.clockOut(userId);
        return ResponseEntity.ok(ApiResponse.success("Clocked out successfully", attendance));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Attendance>> getAttendanceById(@PathVariable Long id) {
        Attendance attendance = attendanceService.getAttendanceById(id);
        return ResponseEntity.ok(ApiResponse.success("Attendance retrieved successfully", attendance));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<List<Attendance>>> getAttendanceByUserId(@PathVariable Long userId) {
        List<Attendance> attendanceList = attendanceService.getAttendanceByUserId(userId);
        return ResponseEntity.ok(ApiResponse.success("Attendance retrieved successfully", attendanceList));
    }

    @GetMapping("/user/{userId}/date/{date}")
    public ResponseEntity<ApiResponse<Attendance>> getAttendanceByUserIdAndDate(
            @PathVariable Long userId,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        Attendance attendance = attendanceService.getAttendanceByUserIdAndDate(userId, date);
        return ResponseEntity.ok(ApiResponse.success("Attendance retrieved successfully", attendance));
    }

    @GetMapping("/user/{userId}/range")
    public ResponseEntity<ApiResponse<List<Attendance>>> getAttendanceByUserIdAndDateRange(
            @PathVariable Long userId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        List<Attendance> attendanceList = attendanceService.getAttendanceByUserIdAndDateRange(userId, startDate, endDate);
        return ResponseEntity.ok(ApiResponse.success("Attendance retrieved successfully", attendanceList));
    }

    @GetMapping("/range")
    public ResponseEntity<ApiResponse<List<Attendance>>> getAttendanceByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        List<Attendance> attendanceList = attendanceService.getAttendanceByDateRange(startDate, endDate);
        return ResponseEntity.ok(ApiResponse.success("Attendance retrieved successfully", attendanceList));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Attendance>>> getAllAttendance() {
        List<Attendance> attendanceList = attendanceService.getAllAttendance();
        return ResponseEntity.ok(ApiResponse.success("All attendance retrieved successfully", attendanceList));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Attendance>> updateAttendance(
            @PathVariable Long id,
            @RequestParam AttendanceStatus status,
            @RequestParam(required = false) String notes) {
        Attendance attendance = attendanceService.updateAttendance(id, status, notes);
        return ResponseEntity.ok(ApiResponse.success("Attendance updated successfully", attendance));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteAttendance(@PathVariable Long id) {
        attendanceService.deleteAttendance(id);
        return ResponseEntity.ok(ApiResponse.success("Attendance deleted successfully", null));
    }

    @PostMapping("/manual")
    public ResponseEntity<ApiResponse<Attendance>> createManualAttendance(
            @RequestParam Long userId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime clockIn,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime clockOut,
            @RequestParam(defaultValue = "PRESENT") AttendanceStatus status,
            @RequestParam(required = false) String notes) {
        Attendance attendance = attendanceService.createManualAttendance(userId, date, clockIn, clockOut, status, notes);
        return ResponseEntity.ok(ApiResponse.success("Manual attendance created successfully", attendance));
    }

    @GetMapping("/user/{userId}/total-hours")
    public ResponseEntity<ApiResponse<Double>> getTotalHoursByUserIdAndDateRange(
            @PathVariable Long userId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        double totalHours = attendanceService.getTotalHoursByUserIdAndDateRange(userId, startDate, endDate);
        return ResponseEntity.ok(ApiResponse.success("Total hours calculated successfully", totalHours));
    }
}
