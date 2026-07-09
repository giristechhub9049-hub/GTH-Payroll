-- Seed data for Live Payroll Spreadsheet-Engine

-- Insert default admin user
INSERT INTO users (email, password, full_name, role, employee_id, department, join_date, basic_salary) VALUES
('admin@payroll.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'System Administrator', 'ADMIN', 'ADM001', 'HR', '2024-01-01', 0.00);

-- Insert sample employees
INSERT INTO users (email, password, full_name, role, employee_id, department, join_date, basic_salary) VALUES
('john.doe@company.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'John Doe', 'EMPLOYEE', 'EMP001', 'Engineering', '2024-02-01', 50000.00),
('jane.smith@company.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Jane Smith', 'EMPLOYEE', 'EMP002', 'Marketing', '2024-02-15', 45000.00),
('bob.johnson@company.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Bob Johnson', 'EMPLOYEE', 'EMP003', 'Engineering', '2024-03-01', 55000.00),
('alice.williams@company.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Alice Williams', 'EMPLOYEE', 'EMP004', 'Finance', '2024-03-15', 48000.00);

-- Note: The password hash above is for 'password123' (bcrypt)

-- Insert leave types
INSERT INTO leave_types (name, description, days_allowed, is_paid) VALUES
('Annual Leave', 'Regular vacation leave', 20, TRUE),
('Sick Leave', 'Medical leave with certificate', 10, TRUE),
('Personal Leave', 'Personal emergency leave', 5, TRUE),
('Maternity Leave', 'Maternity leave as per company policy', 90, TRUE),
('Paternity Leave', 'Paternity leave as per company policy', 14, TRUE);

-- Insert sample attendance records (for current month)
INSERT INTO attendance (user_id, date, clock_in, clock_out, total_hours, status, notes) VALUES
(2, CURDATE() - INTERVAL 1 DAY, '09:00:00', '18:00:00', 9.00, 'PRESENT', NULL),
(2, CURDATE() - INTERVAL 2 DAY, '09:15:00', '18:30:00', 9.25, 'PRESENT', NULL),
(2, CURDATE() - INTERVAL 3 DAY, '09:00:00', '17:30:00', 8.50, 'PRESENT', NULL),
(3, CURDATE() - INTERVAL 1 DAY, '09:30:00', '18:00:00', 8.50, 'PRESENT', NULL),
(3, CURDATE() - INTERVAL 2 DAY, '09:00:00', '18:00:00', 9.00, 'PRESENT', NULL),
(4, CURDATE() - INTERVAL 1 DAY, '08:45:00', '17:45:00', 9.00, 'PRESENT', NULL),
(4, CURDATE() - INTERVAL 2 DAY, '09:00:00', '18:15:00', 9.25, 'PRESENT', NULL);

-- Insert sample leave requests
INSERT INTO leave_requests (user_id, leave_type_id, start_date, end_date, total_days, reason, status) VALUES
(2, 1, CURDATE() + INTERVAL 7 DAY, CURDATE() + INTERVAL 10 DAY, 3.00, 'Family vacation', 'PENDING'),
(3, 2, CURDATE() - INTERVAL 5 DAY, CURDATE() - INTERVAL 4 DAY, 2.00, 'Medical appointment', 'APPROVED');

-- Insert sample payroll configuration
INSERT INTO payroll_config (name, description, config_json, is_active, effective_from, created_by) VALUES
('Standard Payroll 2024', 'Standard payroll configuration for 2024', 
'{
  "components": [
    {
      "id": 1,
      "name": "Basic_Pay",
      "type": "FIXED",
      "formula": null,
      "order": 1,
      "is_earning": true
    },
    {
      "id": 2,
      "name": "HRA",
      "type": "CALCULATED",
      "formula": "Basic_Pay * 0.40",
      "order": 2,
      "is_earning": true
    },
    {
      "id": 3,
      "name": "DA",
      "type": "CALCULATED",
      "formula": "Basic_Pay * 0.20",
      "order": 3,
      "is_earning": true
    },
    {
      "id": 4,
      "name": "Total_Earnings",
      "type": "CALCULATED",
      "formula": "Basic_Pay + HRA + DA",
      "order": 4,
      "is_earning": true
    },
    {
      "id": 5,
      "name": "Provident_Fund",
      "type": "CALCULATED",
      "formula": "Basic_Pay * 0.12",
      "order": 5,
      "is_earning": false
    },
    {
      "id": 6,
      "name": "Professional_Tax",
      "type": "FIXED",
      "formula": "200",
      "order": 6,
      "is_earning": false
    },
    {
      "id": 7,
      "name": "Total_Deductions",
      "type": "CALCULATED",
      "formula": "Provident_Fund + Professional_Tax",
      "order": 7,
      "is_earning": false
    },
    {
      "id": 8,
      "name": "Net_Pay",
      "type": "CALCULATED",
      "formula": "Total_Earnings - Total_Deductions",
      "order": 8,
      "is_earning": true
    }
  ]
}', 
TRUE, '2024-01-01', 1);
