package com.payroll.user.dao;

import com.payroll.common.enums.Role;
import com.payroll.user.model.User;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

@Repository
public class UserDao {

    private final JdbcTemplate jdbcTemplate;

    public UserDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public User save(User user) {
        String sql = "INSERT INTO users (email, password, full_name, role, employee_id, department, join_date, basic_salary) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        
        jdbcTemplate.update(sql,
            user.getEmail(),
            user.getPassword(),
            user.getFullName(),
            user.role.name(),
            user.getEmployeeId(),
            user.getDepartment(),
            user.getJoinDate(),
            user.getBasicSalary()
        );
        
        return findByEmail(user.getEmail()).orElse(null);
    }

    public Optional<User> findById(Long id) {
        String sql = "SELECT * FROM users WHERE id = ?";
        List<User> users = jdbcTemplate.query(sql, new UserRowMapper(), id);
        return users.isEmpty() ? Optional.empty() : Optional.of(users.get(0));
    }

    public Optional<User> findByEmail(String email) {
        String sql = "SELECT * FROM users WHERE email = ?";
        List<User> users = jdbcTemplate.query(sql, new UserRowMapper(), email);
        return users.isEmpty() ? Optional.empty() : Optional.of(users.get(0));
    }

    public Optional<User> findByEmployeeId(String employeeId) {
        String sql = "SELECT * FROM users WHERE employee_id = ?";
        List<User> users = jdbcTemplate.query(sql, new UserRowMapper(), employeeId);
        return users.isEmpty() ? Optional.empty() : Optional.of(users.get(0));
    }

    public List<User> findAll() {
        String sql = "SELECT * FROM users ORDER BY full_name";
        return jdbcTemplate.query(sql, new UserRowMapper());
    }

    public List<User> findByRole(Role role) {
        String sql = "SELECT * FROM users WHERE role = ? ORDER BY full_name";
        return jdbcTemplate.query(sql, new UserRowMapper(), role.name());
    }

    public User update(User user) {
        String sql = "UPDATE users SET email = ?, full_name = ?, employee_id = ?, department = ?, " +
                     "join_date = ?, basic_salary = ? WHERE id = ?";
        
        jdbcTemplate.update(sql,
            user.getEmail(),
            user.getFullName(),
            user.getEmployeeId(),
            user.getDepartment(),
            user.getJoinDate(),
            user.getBasicSalary(),
            user.getId()
        );
        
        return findById(user.getId()).orElse(null);
    }

    public void deleteById(Long id) {
        String sql = "DELETE FROM users WHERE id = ?";
        jdbcTemplate.update(sql, id);
    }

    public boolean existsByEmail(String email) {
        String sql = "SELECT COUNT(*) FROM users WHERE email = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, email);
        return count != null && count > 0;
    }

    public boolean existsByEmployeeId(String employeeId) {
        String sql = "SELECT COUNT(*) FROM users WHERE employee_id = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, employeeId);
        return count != null && count > 0;
    }

    private static class UserRowMapper implements RowMapper<User> {
        @Override
        public User mapRow(ResultSet rs, int rowNum) throws SQLException {
            User user = new User();
            user.setId(rs.getLong("id"));
            user.setEmail(rs.getString("email"));
            user.setPassword(rs.getString("password"));
            user.setFullName(rs.getString("full_name"));
            user.setRole(Role.valueOf(rs.getString("role")));
            user.setEmployeeId(rs.getString("employee_id"));
            user.setDepartment(rs.getString("department"));
            user.setJoinDate(rs.getDate("join_date") != null ? rs.getDate("join_date").toLocalDate() : null);
            user.setBasicSalary(rs.getBigDecimal("basic_salary"));
            user.setCreatedAt(rs.getTimestamp("created_at") != null ? rs.getTimestamp("created_at").toLocalDateTime() : null);
            user.setUpdatedAt(rs.getTimestamp("updated_at") != null ? rs.getTimestamp("updated_at").toLocalDateTime() : null);
            return user;
        }
    }
}
