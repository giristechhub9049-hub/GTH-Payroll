package com.payroll.leave.controller;

import com.payroll.common.dto.ApiResponse;
import com.payroll.common.enums.LeaveStatus;
import com.payroll.leave.model.LeaveRequest;
import com.payroll.leave.model.LeaveType;
import com.payroll.leave.service.LeaveService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/leave")
public class LeaveController {

    private final LeaveService leaveService;

    public LeaveController(LeaveService leaveService) {
        this.leaveService = leaveService;
    }

    // Leave Type endpoints
    @PostMapping("/types")
    public ResponseEntity<ApiResponse<LeaveType>> createLeaveType(
            @RequestParam String name,
            @RequestParam String description,
            @RequestParam Integer daysAllowed,
            @RequestParam Boolean isPaid) {
        LeaveType leaveType = leaveService.createLeaveType(name, description, daysAllowed, isPaid);
        return ResponseEntity.ok(ApiResponse.success("Leave type created successfully", leaveType));
    }

    @GetMapping("/types/{id}")
    public ResponseEntity<ApiResponse<LeaveType>> getLeaveTypeById(@PathVariable Long id) {
        LeaveType leaveType = leaveService.getLeaveTypeById(id);
        return ResponseEntity.ok(ApiResponse.success("Leave type retrieved successfully", leaveType));
    }

    @GetMapping("/types")
    public ResponseEntity<ApiResponse<List<LeaveType>>> getAllLeaveTypes() {
        List<LeaveType> leaveTypes = leaveService.getAllLeaveTypes();
        return ResponseEntity.ok(ApiResponse.success("Leave types retrieved successfully", leaveTypes));
    }

    @PutMapping("/types/{id}")
    public ResponseEntity<ApiResponse<LeaveType>> updateLeaveType(
            @PathVariable Long id,
            @RequestParam String name,
            @RequestParam String description,
            @RequestParam Integer daysAllowed,
            @RequestParam Boolean isPaid) {
        LeaveType leaveType = leaveService.updateLeaveType(id, name, description, daysAllowed, isPaid);
        return ResponseEntity.ok(ApiResponse.success("Leave type updated successfully", leaveType));
    }

    @DeleteMapping("/types/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteLeaveType(@PathVariable Long id) {
        leaveService.deleteLeaveType(id);
        return ResponseEntity.ok(ApiResponse.success("Leave type deleted successfully", null));
    }

    // Leave Request endpoints
    @PostMapping("/requests")
    public ResponseEntity<ApiResponse<LeaveRequest>> applyForLeave(
            @RequestParam Long userId,
            @RequestParam Long leaveTypeId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam String reason) {
        LeaveRequest leaveRequest = leaveService.applyForLeave(userId, leaveTypeId, startDate, endDate, reason);
        return ResponseEntity.ok(ApiResponse.success("Leave request submitted successfully", leaveRequest));
    }

    @GetMapping("/requests/{id}")
    public ResponseEntity<ApiResponse<LeaveRequest>> getLeaveRequestById(@PathVariable Long id) {
        LeaveRequest leaveRequest = leaveService.getLeaveRequestById(id);
        return ResponseEntity.ok(ApiResponse.success("Leave request retrieved successfully", leaveRequest));
    }

    @GetMapping("/requests/user/{userId}")
    public ResponseEntity<ApiResponse<List<LeaveRequest>>> getLeaveRequestsByUserId(@PathVariable Long userId) {
        List<LeaveRequest> leaveRequests = leaveService.getLeaveRequestsByUserId(userId);
        return ResponseEntity.ok(ApiResponse.success("Leave requests retrieved successfully", leaveRequests));
    }

    @GetMapping("/requests/user/{userId}/status/{status}")
    public ResponseEntity<ApiResponse<List<LeaveRequest>>> getLeaveRequestsByUserIdAndStatus(
            @PathVariable Long userId,
            @PathVariable LeaveStatus status) {
        List<LeaveRequest> leaveRequests = leaveService.getLeaveRequestsByUserIdAndStatus(userId, status);
        return ResponseEntity.ok(ApiResponse.success("Leave requests retrieved successfully", leaveRequests));
    }

    @GetMapping("/requests/status/{status}")
    public ResponseEntity<ApiResponse<List<LeaveRequest>>> getLeaveRequestsByStatus(@PathVariable LeaveStatus status) {
        List<LeaveRequest> leaveRequests = leaveService.getLeaveRequestsByStatus(status);
        return ResponseEntity.ok(ApiResponse.success("Leave requests retrieved successfully", leaveRequests));
    }

    @GetMapping("/requests")
    public ResponseEntity<ApiResponse<List<LeaveRequest>>> getAllLeaveRequests() {
        List<LeaveRequest> leaveRequests = leaveService.getAllLeaveRequests();
        return ResponseEntity.ok(ApiResponse.success("All leave requests retrieved successfully", leaveRequests));
    }

    @PostMapping("/requests/{id}/approve")
    public ResponseEntity<ApiResponse<LeaveRequest>> approveLeaveRequest(
            @PathVariable Long id,
            @RequestParam Long approvedBy) {
        LeaveRequest leaveRequest = leaveService.approveLeaveRequest(id, approvedBy);
        return ResponseEntity.ok(ApiResponse.success("Leave request approved successfully", leaveRequest));
    }

    @PostMapping("/requests/{id}/reject")
    public ResponseEntity<ApiResponse<LeaveRequest>> rejectLeaveRequest(
            @PathVariable Long id,
            @RequestParam Long approvedBy,
            @RequestParam String rejectionReason) {
        LeaveRequest leaveRequest = leaveService.rejectLeaveRequest(id, approvedBy, rejectionReason);
        return ResponseEntity.ok(ApiResponse.success("Leave request rejected successfully", leaveRequest));
    }

    @PostMapping("/requests/{id}/cancel")
    public ResponseEntity<ApiResponse<LeaveRequest>> cancelLeaveRequest(@PathVariable Long id) {
        LeaveRequest leaveRequest = leaveService.cancelLeaveRequest(id);
        return ResponseEntity.ok(ApiResponse.success("Leave request cancelled successfully", leaveRequest));
    }

    @DeleteMapping("/requests/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteLeaveRequest(@PathVariable Long id) {
        leaveService.deleteLeaveRequest(id);
        return ResponseEntity.ok(ApiResponse.success("Leave request deleted successfully", null));
    }

    @GetMapping("/balance/{userId}")
    public ResponseEntity<ApiResponse<Double>> getLeaveBalance(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "#{T(java.time.LocalDate).now().year()}") int year) {
        double balance = leaveService.getLeaveBalance(userId, year);
        return ResponseEntity.ok(ApiResponse.success("Leave balance retrieved successfully", balance));
    }
}
