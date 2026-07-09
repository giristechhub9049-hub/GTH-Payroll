package com.payroll.user.service;

import com.payroll.common.dto.UserDto;
import com.payroll.common.enums.Role;
import com.payroll.common.exception.BadRequestException;
import com.payroll.common.exception.ResourceNotFoundException;
import com.payroll.user.dao.UserDao;
import com.payroll.user.model.User;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class UserService {

    private final UserDao userDao;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserDao userDao, PasswordEncoder passwordEncoder) {
        this.userDao = userDao;
        this.passwordEncoder = passwordEncoder;
    }

    public UserDto registerUser(String email, String password, String fullName, Role role, 
                                 String employeeId, String department, LocalDate joinDate, BigDecimal basicSalary) {
        if (userDao.existsByEmail(email)) {
            throw new BadRequestException("Email already registered: " + email);
        }
        
        if (employeeId != null && userDao.existsByEmployeeId(employeeId)) {
            throw new BadRequestException("Employee ID already exists: " + employeeId);
        }

        User user = new User();
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setFullName(fullName);
        user.setRole(role);
        user.setEmployeeId(employeeId);
        user.setDepartment(department);
        user.setJoinDate(joinDate);
        user.setBasicSalary(basicSalary);

        User savedUser = userDao.save(user);
        return convertToDto(savedUser);
    }

    public UserDto getUserById(Long id) {
        User user = userDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));
        return convertToDto(user);
    }

    public UserDto getUserByEmail(String email) {
        User user = userDao.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", "email", email));
        return convertToDto(user);
    }

    public List<UserDto> getAllUsers() {
        return userDao.findAll().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public List<UserDto> getUsersByRole(Role role) {
        return userDao.findByRole(role).stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public UserDto updateUser(Long id, String fullName, String employeeId, String department, 
                             LocalDate joinDate, BigDecimal basicSalary) {
        User user = userDao.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));

        if (employeeId != null && !employeeId.equals(user.getEmployeeId()) && userDao.existsByEmployeeId(employeeId)) {
            throw new BadRequestException("Employee ID already exists: " + employeeId);
        }

        user.setFullName(fullName);
        user.setEmployeeId(employeeId);
        user.setDepartment(department);
        user.setJoinDate(joinDate);
        user.setBasicSalary(basicSalary);

        User updatedUser = userDao.update(user);
        return convertToDto(updatedUser);
    }

    public void deleteUser(Long id) {
        if (!userDao.findById(id).isPresent()) {
            throw new ResourceNotFoundException("User", "id", id);
        }
        userDao.deleteById(id);
    }

    public boolean validatePassword(String rawPassword, String encodedPassword) {
        return passwordEncoder.matches(rawPassword, encodedPassword);
    }

    private UserDto convertToDto(User user) {
        UserDto dto = new UserDto();
        dto.setId(user.getId());
        dto.setEmail(user.getEmail());
        dto.setFullName(user.getFullName());
        dto.setRole(user.getRole().name());
        dto.setEmployeeId(user.getEmployeeId());
        dto.setDepartment(user.getDepartment());
        dto.setJoinDate(user.getJoinDate());
        dto.setBasicSalary(user.getBasicSalary());
        return dto;
    }
}
