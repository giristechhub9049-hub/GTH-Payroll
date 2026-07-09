package com.payroll.leave.service;

import com.payroll.common.enums.LeaveStatus;
import com.payroll.common.exception.BadRequestException;
import com.payroll.common.exception.ResourceNotFoundException;
import com.payroll.leave.dao.LeaveRequestDao;
import com.payroll.leave.dao.LeaveTypeDao;
import com.payroll.leave.model.LeaveRequest;
import com.payroll.leave.model.LeaveType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@Transactional
public class LeaveService {

    private final LeaveRequestDao leaveRequestDao;
    private final LeaveTypeDao leaveTypeDao;

    public LeaveService(LeaveRequestDao leaveRequestDao, LeaveTypeDao leaveTypeDao) {
        this.leaveRequestDao = leaveRequestDao;
        this.leaveTypeDao = leaveTypeDao;
    }

    // Leave Type operations
    public LeaveType createLeaveType(String name, String description, Integer daysAllowed, Boolean isPaid) {
        if (leaveTypeDao.findByName(name).isPresent()) {
            throw new BadRequestException("Leave type already exists: " + name);
        }

        LeaveType leaveType = new LeaveType(name, description, daysAllowed, isPaid);
        return leaveTypeDao.save(leaveType);
    }

    public LeaveType getLeaveTypeById(Long id) {
        return leaveTypeDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("LeaveType", "id", id));
    }

    public List<LeaveType> getAllLeaveTypes() {
        return leaveTypeDao.findAll();
    }

    public LeaveType updateLeaveType(Long id, String name, String description, Integer daysAllowed, Boolean isPaid) {
        LeaveType leaveType = leaveTypeDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("LeaveType", "id", id));

        leaveType.setName(name);
        leaveType.setDescription(description);
        leaveType.setDaysAllowed(daysAllowed);
        leaveType.setIsPaid(isPaid);

        return leaveTypeDao.update(leaveType);
    }

    public void deleteLeaveType(Long id) {
        if (!leaveTypeDao.findById(id).isPresent()) {
            throw new ResourceNotFoundException("LeaveType", "id", id);
        }
        leaveTypeDao.deleteById(id);
    }

    // Leave Request operations
    public LeaveRequest applyForLeave(Long userId, Long leaveTypeId, LocalDate startDate, LocalDate endDate, String reason) {
        if (startDate.isAfter(endDate)) {
            throw new BadRequestException("Start date cannot be after end date");
        }

        LeaveType leaveType = leaveTypeDao.findById(leaveTypeId)
                .orElseThrow(() -> new ResourceNotFoundException("LeaveType", "id", leaveTypeId));

        // Calculate total days
        long daysBetween = ChronoUnit.DAYS.between(startDate, endDate) + 1;
        BigDecimal totalDays = BigDecimal.valueOf(daysBetween);

        // Check if user has enough leave balance (simplified check)
        double usedDays = leaveRequestDao.getTotalLeaveDaysByUserIdAndYear(userId, startDate.getYear());
        if (usedDays + totalDays.doubleValue() > leaveType.getDaysAllowed()) {
            throw new BadRequestException("Insufficient leave balance. Available: " + 
                    (leaveType.getDaysAllowed() - usedDays) + ", Requested: " + totalDays);
        }

        LeaveRequest leaveRequest = new LeaveRequest(userId, leaveTypeId, startDate, endDate, totalDays, reason);
        return leaveRequestDao.save(leaveRequest);
    }

    public LeaveRequest getLeaveRequestById(Long id) {
        return leaveRequestDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("LeaveRequest", "id", id));
    }

    public List<LeaveRequest> getLeaveRequestsByUserId(Long userId) {
        return leaveRequestDao.findByUserId(userId);
    }

    public List<LeaveRequest> getLeaveRequestsByUserIdAndStatus(Long userId, LeaveStatus status) {
        return leaveRequestDao.findByUserIdAndStatus(userId, status);
    }

    public List<LeaveRequest> getLeaveRequestsByStatus(LeaveStatus status) {
        return leaveRequestDao.findByStatus(status);
    }

    public List<LeaveRequest> getAllLeaveRequests() {
        return leaveRequestDao.findAll();
    }

    public LeaveRequest approveLeaveRequest(Long id, Long approvedBy) {
        LeaveRequest leaveRequest = leaveRequestDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("LeaveRequest", "id", id));

        if (leaveRequest.getStatus() != LeaveStatus.PENDING) {
            throw new BadRequestException("Can only approve pending leave requests");
        }

        leaveRequest.setStatus(LeaveStatus.APPROVED);
        leaveRequest.setApprovedBy(approvedBy);
        leaveRequest.setApprovedAt(LocalDateTime.now());

        return leaveRequestDao.update(leaveRequest);
    }

    public LeaveRequest rejectLeaveRequest(Long id, Long approvedBy, String rejectionReason) {
        LeaveRequest leaveRequest = leaveRequestDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("LeaveRequest", "id", id));

        if (leaveRequest.getStatus() != LeaveStatus.PENDING) {
            throw new BadRequestException("Can only reject pending leave requests");
        }

        leaveRequest.setStatus(LeaveStatus.REJECTED);
        leaveRequest.setApprovedBy(approvedBy);
        leaveRequest.setApprovedAt(LocalDateTime.now());
        leaveRequest.setRejectionReason(rejectionReason);

        return leaveRequestDao.update(leaveRequest);
    }

    public LeaveRequest cancelLeaveRequest(Long id) {
        LeaveRequest leaveRequest = leaveRequestDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("LeaveRequest", "id", id));

        if (leaveRequest.getStatus() != LeaveStatus.PENDING) {
            throw new BadRequestException("Can only cancel pending leave requests");
        }

        leaveRequest.setStatus(LeaveStatus.CANCELLED);
        return leaveRequestDao.update(leaveRequest);
    }

    public void deleteLeaveRequest(Long id) {
        if (!leaveRequestDao.findById(id).isPresent()) {
            throw new ResourceNotFoundException("LeaveRequest", "id", id);
        }
        leaveRequestDao.deleteById(id);
    }

    public double getLeaveBalance(Long userId, int year) {
        // This is a simplified version - in production, you'd want to get the total allowed from leave types
        // and subtract the used days
        double usedDays = leaveRequestDao.getTotalLeaveDaysByUserIdAndYear(userId, year);
        // Assuming 20 days as default annual leave
        return 20.0 - usedDays;
    }
}
