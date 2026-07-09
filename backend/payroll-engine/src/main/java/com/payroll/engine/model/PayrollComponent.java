package com.payroll.engine.model;

public class PayrollComponent {
    private Long id;
    private String name;
    private String type; // FIXED or CALCULATED
    private String formula;
    private Integer order;
    private Boolean isEarning;

    // Constructors
    public PayrollComponent() {}

    public PayrollComponent(String name, String type, String formula, Integer order, Boolean isEarning) {
        this.name = name;
        this.type = type;
        this.formula = formula;
        this.order = order;
        this.isEarning = isEarning;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getFormula() {
        return formula;
    }

    public void setFormula(String formula) {
        this.formula = formula;
    }

    public Integer getOrder() {
        return order;
    }

    public void setOrder(Integer order) {
        this.order = order;
    }

    public Boolean getIsEarning() {
        return isEarning;
    }

    public void setIsEarning(Boolean isEarning) {
        this.isEarning = isEarning;
    }
}
