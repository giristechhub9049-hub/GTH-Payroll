package com.payroll.attendance.dao;

import com.payroll.attendance.model.Attendance;
import com.payroll.common.enums.AttendanceStatus;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Repository
public class AttendanceDao {

    private final JdbcTemplate jdbcTemplate;

    public AttendanceDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Attendance save(Attendance attendance) {
        String sql = "INSERT INTO attendance (user_id, date, clock_in, clock_out, total_hours, status, notes) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        jdbcTemplate.update(sql,
            attendance.getUserId(),
            attendance.getDate(),
            attendance.getClockIn() != null ? Time.valueOf(attendance.getClockIn()) : null,
            attendance.getClockOut() != null ? Time.valueOf(attendance.getClockOut()) : null,
            attendance.getTotalHours(),
            attendance.status.name(),
            attendance.getNotes()
        );
        
        return findByUserIdAndDate(attendance.getUserId(), attendance.getDate()).orElse(null);
    }

    public Optional<Attendance> findById(Long id) {
        String sql = "SELECT * FROM attendance WHERE id = ?";
        List<Attendance> attendanceList = jdbcTemplate.query(sql, new AttendanceRowMapper(), id);
        return attendanceList.isEmpty() ? Optional.empty() : Optional.of(attendanceList.get(0));
    }

    public Optional<Attendance> findByUserIdAndDate(Long userId, LocalDate date) {
        String sql = "SELECT * FROM attendance WHERE user_id = ? AND date = ?";
        List<Attendance> attendanceList = jdbcTemplate.query(sql, new AttendanceRowMapper(), userId, date);
        return attendanceList.isEmpty() ? Optional.empty() : Optional.of(attendanceList.get(0));
    }

    public List<Attendance> findByUserId(Long userId) {
        String sql = "SELECT * FROM attendance WHERE user_id = ? ORDER BY date DESC";
        return jdbcTemplate.query(sql, new AttendanceRowMapper(), userId);
    }

    public List<Attendance> findByUserIdAndDateRange(Long userId, LocalDate startDate, LocalDate endDate) {
        String sql = "SELECT * FROM attendance WHERE user_id = ? AND date BETWEEN ? AND ? ORDER BY date DESC";
        return jdbcTemplate.query(sql, new AttendanceRowMapper(), userId, startDate, endDate);
    }

    public List<Attendance> findByDateRange(LocalDate startDate, LocalDate endDate) {
        String sql = "SELECT * FROM attendance WHERE date BETWEEN ? AND ? ORDER BY date DESC, user_id";
        return jdbcTemplate.query(sql, new AttendanceRowMapper(), startDate, endDate);
    }

    public List<Attendance> findAll() {
        String sql = "SELECT * FROM attendance ORDER BY date DESC, user_id";
        return jdbcTemplate.query(sql, new AttendanceRowMapper());
    }

    public Attendance update(Attendance attendance) {
        String sql = "UPDATE attendance SET clock_in = ?, clock_out = ?, total_hours = ?, status = ?, notes = ? " +
                     "WHERE id = ?";
        
        jdbcTemplate.update(sql,
            attendance.getClockIn() != null ? Time.valueOf(attendance.getClockIn()) : null,
            attendance.getClockOut() != null ? Time.valueOf(attendance.getClockOut()) : null,
            attendance.getTotalHours(),
            attendance.status.name(),
            attendance.getNotes(),
            attendance.getId()
        );
        
        return findById(attendance.getId()).orElse(null);
    }

    public void deleteById(Long id) {
        String sql = "DELETE FROM attendance WHERE id = ?";
        jdbcTemplate.update(sql, id);
    }

    public void deleteByUserIdAndDate(Long userId, LocalDate date) {
        String sql = "DELETE FROM attendance WHERE user_id = ? AND date = ?";
        jdbcTemplate.update(sql, userId, date);
    }

    public double getTotalHoursByUserIdAndDateRange(Long userId, LocalDate startDate, LocalDate endDate) {
        String sql = "SELECT COALESCE(SUM(total_hours), 0) FROM attendance " +
                     "WHERE user_id = ? AND date BETWEEN ? AND ? AND status = 'PRESENT'";
        Double total = jdbcTemplate.queryForObject(sql, Double.class, userId, startDate, endDate);
        return total != null ? total : 0.0;
    }

    private static class AttendanceRowMapper implements RowMapper<Attendance> {
        @Override
        public Attendance mapRow(ResultSet rs, int rowNum) throws SQLException {
            Attendance attendance = new Attendance();
            attendance.setId(rs.getLong("id"));
            attendance.setUserId(rs.getLong("user_id"));
            attendance.setDate(rs.getDate("date") != null ? rs.getDate("date").toLocalDate() : null);
            attendance.setClockIn(rs.getTime("clock_in") != null ? rs.getTime("clock_in").toLocalTime() : null);
            attendance.setClockOut(rs.getTime("clock_out") != null ? rs.getTime("clock_out").toLocalTime() : null);
            attendance.setTotalHours(rs.getBigDecimal("total_hours"));
            attendance.setStatus(AttendanceStatus.valueOf(rs.getString("status")));
            attendance.setNotes(rs.getString("notes"));
            attendance.setCreatedAt(rs.getTimestamp("created_at") != null ? rs.getTimestamp("created_at").toLocalDateTime() : null);
            attendance.setUpdatedAt(rs.getTimestamp("updated_at") != null ? rs.getTimestamp("updated_at").toLocalDateTime() : null);
            return attendance;
        }
    }
}
