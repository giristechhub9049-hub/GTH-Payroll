package com.payroll.user.controller;

import com.payroll.common.dto.ApiResponse;
import com.payroll.common.dto.LoginRequest;
import com.payroll.common.dto.LoginResponse;
import com.payroll.common.dto.UserDto;
import com.payroll.common.enums.Role;
import com.payroll.common.exception.BadRequestException;
import com.payroll.common.exception.UnauthorizedException;
import com.payroll.security.JwtTokenProvider;
import com.payroll.user.dao.UserDao;
import com.payroll.user.model.User;
import com.payroll.user.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;
    private final JwtTokenProvider tokenProvider;
    private final UserDao userDao;

    public AuthController(UserService userService, JwtTokenProvider tokenProvider, UserDao userDao) {
        this.userService = userService;
        this.tokenProvider = tokenProvider;
        this.userDao = userDao;
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(@Valid @RequestBody LoginRequest loginRequest) {
        User user = userDao.findByEmail(loginRequest.getEmail())
                .orElseThrow(() -> new UnauthorizedException("Invalid email or password"));
        
        if (!userService.validatePassword(loginRequest.getPassword(), user.getPassword())) {
            throw new UnauthorizedException("Invalid email or password");
        }
        
        String token = tokenProvider.generateTokenFromUsername(user.getEmail());
        UserDto userDto = userService.getUserByEmail(user.getEmail());
        
        LoginResponse response = new LoginResponse(token, userDto);
        return ResponseEntity.ok(ApiResponse.success("Login successful", response));
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<UserDto>> register(
            @RequestParam String email,
            @RequestParam String password,
            @RequestParam String fullName,
            @RequestParam(defaultValue = "EMPLOYEE") String role,
            @RequestParam(required = false) String employeeId,
            @RequestParam(required = false) String department,
            @RequestParam(required = false) LocalDate joinDate,
            @RequestParam(required = false) BigDecimal basicSalary) {
        
        try {
            Role userRole = Role.valueOf(role.toUpperCase());
            UserDto user = userService.registerUser(email, password, fullName, userRole, 
                                                    employeeId, department, joinDate, basicSalary);
            return ResponseEntity.ok(ApiResponse.success("User registered successfully", user));
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Invalid role: " + role);
        }
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserDto>> getCurrentUser(@RequestParam String email) {
        UserDto user = userService.getUserByEmail(email);
        return ResponseEntity.ok(ApiResponse.success("User retrieved successfully", user));
    }
}
