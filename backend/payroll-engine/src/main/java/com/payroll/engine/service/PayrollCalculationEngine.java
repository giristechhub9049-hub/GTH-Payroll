package com.payroll.engine.service;

import com.payroll.engine.model.PayrollComponent;
import com.payroll.engine.model.PayrollConfig;
import com.payroll.common.exception.BadRequestException;
import org.mvel2.MVEL;
import org.mvel2.ParserContext;
import org.springframework.stereotype.Service;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class PayrollCalculationEngine {

    public Map<String, Object> calculatePayroll(PayrollConfig config, Map<String, Object> context) {
        if (config == null || config.getComponents() == null || config.getComponents().isEmpty()) {
            throw new BadRequestException("Invalid payroll configuration");
        }

        // Sort components by order
        List<PayrollComponent> sortedComponents = config.getComponents().stream()
                .sorted(Comparator.comparing(PayrollComponent::getOrder))
                .collect(Collectors.toList());

        Map<String, Object> results = new HashMap<>();
        results.putAll(context); // Start with base context

        // Calculate each component in order
        for (PayrollComponent component : sortedComponents) {
            String variableName = component.getName();
            
            if ("FIXED".equalsIgnoreCase(component.getType())) {
                // Fixed value - use formula as value or look up in context
                Object value = evaluateFormula(component.getFormula(), results);
                results.put(variableName, value);
            } else if ("CALCULATED".equalsIgnoreCase(component.getType())) {
                // Calculated value - evaluate formula
                Object value = evaluateFormula(component.getFormula(), results);
                results.put(variableName, value);
            }
        }

        return results;
    }

    public Map<String, Object> testCalculate(PayrollConfig config, Map<String, Object> context) {
        return calculatePayroll(config, context);
    }

    private Object evaluateFormula(String formula, Map<String, Object> context) {
        if (formula == null || formula.trim().isEmpty()) {
            return BigDecimal.ZERO;
        }

        try {
            // Prepare MVEL context
            Map<String, Object> mvelContext = new HashMap<>();
            
            // Add all context variables
            for (Map.Entry<String, Object> entry : context.entrySet()) {
                Object value = entry.getValue();
                // Convert BigDecimal to Double for MVEL calculations
                if (value instanceof BigDecimal) {
                    mvelContext.put(entry.getKey(), ((BigDecimal) value).doubleValue());
                } else {
                    mvelContext.put(entry.getKey(), value);
                }
            }

            // Compile and execute the expression
            Serializable compiledExpression = MVEL.compileExpression(formula, ParserContext.create());
            Object result = MVEL.executeExpression(compiledExpression, mvelContext);

            // Convert result back to BigDecimal if it's a number
            if (result instanceof Number) {
                return BigDecimal.valueOf(((Number) result).doubleValue());
            }

            return result;
        } catch (Exception e) {
            throw new BadRequestException("Error evaluating formula: " + formula + " - " + e.getMessage());
        }
    }

    public List<String> getVariableNames(PayrollConfig config) {
        if (config == null || config.getComponents() == null) {
            return Collections.emptyList();
        }

        return config.getComponents().stream()
                .map(PayrollComponent::getName)
                .collect(Collectors.toList());
    }

    public Map<String, String> analyzeDependencies(PayrollConfig config) {
        Map<String, String> dependencies = new HashMap<>();
        
        if (config == null || config.getComponents() == null) {
            return dependencies;
        }

        for (PayrollComponent component : config.getComponents()) {
            if ("CALCULATED".equalsIgnoreCase(component.getType()) && component.getFormula() != null) {
                String formula = component.getFormula();
                Set<String> referencedVars = extractVariables(formula);
                dependencies.put(component.getName(), String.join(", ", referencedVars));
            }
        }

        return dependencies;
    }

    private Set<String> extractVariables(String formula) {
        Set<String> variables = new HashSet<>();
        
        // Simple regex to extract variable names (alphanumeric with underscores)
        // This is a basic implementation - you might want to enhance it
        String[] tokens = formula.split("[^a-zA-Z0-9_]");
        
        for (String token : tokens) {
            if (!token.isEmpty() && !token.matches("\\d+")) { // Exclude pure numbers
                variables.add(token);
            }
        }
        
        return variables;
    }

    public boolean validateConfiguration(PayrollConfig config) {
        if (config == null || config.getComponents() == null || config.getComponents().isEmpty()) {
            return false;
        }

        // Check for duplicate component names
        Set<String> names = new HashSet<>();
        for (PayrollComponent component : config.getComponents()) {
            if (component.getName() == null || component.getName().trim().isEmpty()) {
                return false;
            }
            if (names.contains(component.getName())) {
                return false; // Duplicate name
            }
            names.add(component.getName());

            // Validate type
            if (!"FIXED".equalsIgnoreCase(component.getType()) && !"CALCULATED".equalsIgnoreCase(component.getType())) {
                return false;
            }

            // For calculated components, formula is required
            if ("CALCULATED".equalsIgnoreCase(component.getType()) && 
                (component.getFormula() == null || component.getFormula().trim().isEmpty())) {
                return false;
            }
        }

        return true;
    }
}
