package com.payroll.leave.dao;

import com.payroll.leave.model.LeaveRequest;
import com.payroll.common.enums.LeaveStatus;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class LeaveRequestDao {

    private final JdbcTemplate jdbcTemplate;

    public LeaveRequestDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public LeaveRequest save(LeaveRequest leaveRequest) {
        String sql = "INSERT INTO leave_requests (user_id, leave_type_id, start_date, end_date, total_days, reason, status) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        jdbcTemplate.update(sql,
            leaveRequest.getUserId(),
            leaveRequest.getLeaveTypeId(),
            leaveRequest.getStartDate(),
            leaveRequest.getEndDate(),
            leaveRequest.getTotalDays(),
            leaveRequest.getReason(),
            leaveRequest.status.name()
        );
        
        return findByUserIdAndDateRange(leaveRequest.getUserId(), leaveRequest.getStartDate(), leaveRequest.getEndDate())
                .stream()
                .findFirst()
                .orElse(null);
    }

    public Optional<LeaveRequest> findById(Long id) {
        String sql = "SELECT * FROM leave_requests WHERE id = ?";
        List<LeaveRequest> leaveRequests = jdbcTemplate.query(sql, new LeaveRequestRowMapper(), id);
        return leaveRequests.isEmpty() ? Optional.empty() : Optional.of(leaveRequests.get(0));
    }

    public List<LeaveRequest> findByUserId(Long userId) {
        String sql = "SELECT * FROM leave_requests WHERE user_id = ? ORDER BY created_at DESC";
        return jdbcTemplate.query(sql, new LeaveRequestRowMapper(), userId);
    }

    public List<LeaveRequest> findByUserIdAndStatus(Long userId, LeaveStatus status) {
        String sql = "SELECT * FROM leave_requests WHERE user_id = ? AND status = ? ORDER BY created_at DESC";
        return jdbcTemplate.query(sql, new LeaveRequestRowMapper(), userId, status.name());
    }

    public List<LeaveRequest> findByUserIdAndDateRange(Long userId, LocalDate startDate, LocalDate endDate) {
        String sql = "SELECT * FROM leave_requests WHERE user_id = ? AND start_date >= ? AND end_date <= ? ORDER BY created_at DESC";
        return jdbcTemplate.query(sql, new LeaveRequestRowMapper(), userId, startDate, endDate);
    }

    public List<LeaveRequest> findByStatus(LeaveStatus status) {
        String sql = "SELECT * FROM leave_requests WHERE status = ? ORDER BY created_at DESC";
        return jdbcTemplate.query(sql, new LeaveRequestRowMapper(), status.name());
    }

    public List<LeaveRequest> findByDateRange(LocalDate startDate, LocalDate endDate) {
        String sql = "SELECT * FROM leave_requests WHERE start_date >= ? AND end_date <= ? ORDER BY created_at DESC";
        return jdbcTemplate.query(sql, new LeaveRequestRowMapper(), startDate, endDate);
    }

    public List<LeaveRequest> findAll() {
        String sql = "SELECT * FROM leave_requests ORDER BY created_at DESC";
        return jdbcTemplate.query(sql, new LeaveRequestRowMapper());
    }

    public LeaveRequest update(LeaveRequest leaveRequest) {
        String sql = "UPDATE leave_requests SET status = ?, approved_by = ?, approved_at = ?, rejection_reason = ? " +
                     "WHERE id = ?";
        
        jdbcTemplate.update(sql,
            leaveRequest.status.name(),
            leaveRequest.getApprovedBy(),
            leaveRequest.getApprovedAt(),
            leaveRequest.getRejectionReason(),
            leaveRequest.getId()
        );
        
        return findById(leaveRequest.getId()).orElse(null);
    }

    public void deleteById(Long id) {
        String sql = "DELETE FROM leave_requests WHERE id = ?";
        jdbcTemplate.update(sql, id);
    }

    public double getTotalLeaveDaysByUserIdAndYear(Long userId, int year) {
        String sql = "SELECT COALESCE(SUM(total_days), 0) FROM leave_requests " +
                     "WHERE user_id = ? AND status = 'APPROVED' AND YEAR(start_date) = ?";
        Double total = jdbcTemplate.queryForObject(sql, Double.class, userId, year);
        return total != null ? total : 0.0;
    }

    private static class LeaveRequestRowMapper implements RowMapper<LeaveRequest> {
        @Override
        public LeaveRequest mapRow(ResultSet rs, int rowNum) throws SQLException {
            LeaveRequest leaveRequest = new LeaveRequest();
            leaveRequest.setId(rs.getLong("id"));
            leaveRequest.setUserId(rs.getLong("user_id"));
            leaveRequest.setLeaveTypeId(rs.getLong("leave_type_id"));
            leaveRequest.setStartDate(rs.getDate("start_date") != null ? rs.getDate("start_date").toLocalDate() : null);
            leaveRequest.setEndDate(rs.getDate("end_date") != null ? rs.getDate("end_date").toLocalDate() : null);
            leaveRequest.setTotalDays(rs.getBigDecimal("total_days"));
            leaveRequest.setReason(rs.getString("reason"));
            leaveRequest.setStatus(LeaveStatus.valueOf(rs.getString("status")));
            leaveRequest.setApprovedBy((Long) rs.getObject("approved_by"));
            leaveRequest.setApprovedAt(rs.getTimestamp("approved_at") != null ? rs.getTimestamp("approved_at").toLocalDateTime() : null);
            leaveRequest.setRejectionReason(rs.getString("rejection_reason"));
            leaveRequest.setCreatedAt(rs.getTimestamp("created_at") != null ? rs.getTimestamp("created_at").toLocalDateTime() : null);
            leaveRequest.setUpdatedAt(rs.getTimestamp("updated_at") != null ? rs.getTimestamp("updated_at").toLocalDateTime() : null);
            return leaveRequest;
        }
    }
}
