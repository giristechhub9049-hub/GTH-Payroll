package com.payroll.engine.controller;

import com.payroll.common.dto.ApiResponse;
import com.payroll.engine.dto.PayrollCalculationRequest;
import com.payroll.engine.dto.PayslipDto;
import com.payroll.engine.model.PayrollConfig;
import com.payroll.engine.service.PayrollCalculationEngine;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/payroll")
public class PayrollEngineController {

    private final PayrollCalculationEngine calculationEngine;

    public PayrollEngineController(PayrollCalculationEngine calculationEngine) {
        this.calculationEngine = calculationEngine;
    }

    @PostMapping("/calculate")
    public ResponseEntity<ApiResponse<Map<String, Object>>> calculatePayroll(
            @RequestBody PayrollCalculationRequest request) {
        Map<String, Object> results = calculationEngine.calculatePayroll(request.getConfig(), request.getContext());
        return ResponseEntity.ok(ApiResponse.success("Payroll calculated successfully", results));
    }

    @PostMapping("/test-calculate")
    public ResponseEntity<ApiResponse<Map<String, Object>>> testCalculate(
            @RequestBody PayrollCalculationRequest request) {
        Map<String, Object> results = calculationEngine.testCalculate(request.getConfig(), request.getContext());
        return ResponseEntity.ok(ApiResponse.success("Test calculation completed successfully", results));
    }

    @PostMapping("/validate")
    public ResponseEntity<ApiResponse<Boolean>> validateConfiguration(@RequestBody PayrollConfig config) {
        boolean isValid = calculationEngine.validateConfiguration(config);
        return ResponseEntity.ok(ApiResponse.success("Configuration validated", isValid));
    }

    @PostMapping("/analyze")
    public ResponseEntity<ApiResponse<Map<String, String>>> analyzeDependencies(@RequestBody PayrollConfig config) {
        Map<String, String> dependencies = calculationEngine.analyzeDependencies(config);
        return ResponseEntity.ok(ApiResponse.success("Dependencies analyzed successfully", dependencies));
    }

    @PostMapping("/variables")
    public ResponseEntity<ApiResponse<List<String>>> getVariableNames(@RequestBody PayrollConfig config) {
        List<String> variables = calculationEngine.getVariableNames(config);
        return ResponseEntity.ok(ApiResponse.success("Variable names retrieved successfully", variables));
    }
}
