package com.payroll.engine.dto;

import com.payroll.engine.model.PayrollConfig;
import java.util.Map;

public class PayrollCalculationRequest {
    private PayrollConfig config;
    private Map<String, Object> context;

    // Constructors
    public PayrollCalculationRequest() {}

    public PayrollCalculationRequest(PayrollConfig config, Map<String, Object> context) {
        this.config = config;
        this.context = context;
    }

    // Getters and Setters
    public PayrollConfig getConfig() {
        return config;
    }

    public void setConfig(PayrollConfig config) {
        this.config = config;
    }

    public Map<String, Object> getContext() {
        return context;
    }

    public void setContext(Map<String, Object> context) {
        this.context = context;
    }
}
