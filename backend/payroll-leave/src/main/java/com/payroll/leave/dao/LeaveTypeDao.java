package com.payroll.leave.dao;

import com.payroll.leave.model.LeaveType;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class LeaveTypeDao {

    private final JdbcTemplate jdbcTemplate;

    public LeaveTypeDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public LeaveType save(LeaveType leaveType) {
        String sql = "INSERT INTO leave_types (name, description, days_allowed, is_paid) VALUES (?, ?, ?, ?)";
        
        jdbcTemplate.update(sql,
            leaveType.getName(),
            leaveType.getDescription(),
            leaveType.getDaysAllowed(),
            leaveType.getIsPaid()
        );
        
        return findByName(leaveType.getName()).orElse(null);
    }

    public Optional<LeaveType> findById(Long id) {
        String sql = "SELECT * FROM leave_types WHERE id = ?";
        List<LeaveType> leaveTypes = jdbcTemplate.query(sql, new LeaveTypeRowMapper(), id);
        return leaveTypes.isEmpty() ? Optional.empty() : Optional.of(leaveTypes.get(0));
    }

    public Optional<LeaveType> findByName(String name) {
        String sql = "SELECT * FROM leave_types WHERE name = ?";
        List<LeaveType> leaveTypes = jdbcTemplate.query(sql, new LeaveTypeRowMapper(), name);
        return leaveTypes.isEmpty() ? Optional.empty() : Optional.of(leaveTypes.get(0));
    }

    public List<LeaveType> findAll() {
        String sql = "SELECT * FROM leave_types ORDER BY name";
        return jdbcTemplate.query(sql, new LeaveTypeRowMapper());
    }

    public LeaveType update(LeaveType leaveType) {
        String sql = "UPDATE leave_types SET name = ?, description = ?, days_allowed = ?, is_paid = ? WHERE id = ?";
        
        jdbcTemplate.update(sql,
            leaveType.getName(),
            leaveType.getDescription(),
            leaveType.getDaysAllowed(),
            leaveType.getIsPaid(),
            leaveType.getId()
        );
        
        return findById(leaveType.getId()).orElse(null);
    }

    public void deleteById(Long id) {
        String sql = "DELETE FROM leave_types WHERE id = ?";
        jdbcTemplate.update(sql, id);
    }

    private static class LeaveTypeRowMapper implements RowMapper<LeaveType> {
        @Override
        public LeaveType mapRow(ResultSet rs, int rowNum) throws SQLException {
            LeaveType leaveType = new LeaveType();
            leaveType.setId(rs.getLong("id"));
            leaveType.setName(rs.getString("name"));
            leaveType.setDescription(rs.getString("description"));
            leaveType.setDaysAllowed(rs.getInt("days_allowed"));
            leaveType.setIsPaid(rs.getBoolean("is_paid"));
            leaveType.setCreatedAt(rs.getTimestamp("created_at") != null ? rs.getTimestamp("created_at").toLocalDateTime() : null);
            return leaveType;
        }
    }
}
