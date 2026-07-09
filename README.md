# Live Payroll Spreadsheet-Engine

A comprehensive HR/payroll system that allows HR administrators to define and manage payroll components and calculation formulas through an in-app, spreadsheet-like interface.

## Tech Stack

### Backend
- Java 21
- Spring Boot 3.3.5
- Spring JDBC (JdbcTemplate + RowMapper, DAO pattern)
- Spring Security (JWT)
- MySQL 8
- MVEL Expression Engine for formula evaluation
- Gradle (multi-module build)

### Frontend
- React 18
- Vite
- React Router
- CSS (inline styles)

## Project Structure

```
live-payroll/
├── backend/                        # Gradle multi-module backend
│   ├── payroll-common/             # Shared code (DTOs, exceptions, utils)
│   ├── payroll-security/           # JWT + Spring Security
│   ├── payroll-user/               # Auth + user management
│   ├── payroll-attendance/         # Attendance DAO + service + controller
│   ├── payroll-leave/              # Leave DAO + service + controller
│   ├── payroll-engine/             # Formula parser + calculation engine
│   └── payroll-api/                # Main Spring Boot application
├── frontend/                       # React app (Vite)
│   ├── src/
│   │   ├── components/             # Reusable components
│   │   ├── pages/                  # Page components
│   │   ├── services/               # API service
│   │   └── utils/                  # Utility functions
├── db/                             # Database scripts
│   ├── schema.sql                  # MySQL DDL
│   └── seed.sql                    # Sample data
└── docker-compose.yml              # MySQL for local dev
```

## Prerequisites

- JDK 21
- Gradle 8.5+
- MySQL 8 (or Docker)
- Node.js 20 LTS + npm

## Getting Started

### 1. Start MySQL Database

Using Docker:
```bash
docker-compose up -d
```

Or manually create a MySQL database named `payroll_db` with user `payroll_user` and password `payroll_password`.

### 2. Initialize Database Schema

Run the schema and seed scripts:
```bash
mysql -u payroll_user -ppayroll_password payroll_db < db/schema.sql
mysql -u payroll_user -ppayroll_password payroll_db < db/seed.sql
```

### 3. Build and Run Backend

```bash
cd backend
./gradlew build
./gradlew :payroll-api:bootRun
```

The backend will start on `http://localhost:8080`

### 4. Run Frontend

```bash
cd frontend
npm install
npm run dev
```

The frontend will start on `http://localhost:5173`

## Default Credentials

- **Admin User**: admin@payroll.com / password123
- **Employee**: john.doe@company.com / password123

## API Endpoints

### Authentication
- `POST /api/auth/login` - User login
- `POST /api/auth/register` - User registration
- `GET /api/auth/me` - Get current user

### Users
- `GET /api/users/{id}` - Get user by ID
- `GET /api/users` - Get all users
- `GET /api/users/role/{role}` - Get users by role
- `PUT /api/users/{id}` - Update user
- `DELETE /api/users/{id}` - Delete user

### Attendance
- `POST /api/attendance/clock-in` - Clock in
- `POST /api/attendance/clock-out` - Clock out
- `GET /api/attendance/{id}` - Get attendance by ID
- `GET /api/attendance/user/{userId}` - Get user attendance
- `GET /api/attendance/user/{userId}/date/{date}` - Get attendance by date
- `GET /api/attendance/user/{userId}/range` - Get attendance by date range
- `POST /api/attendance/manual` - Create manual attendance

### Leave
- `POST /api/leave/requests` - Apply for leave
- `GET /api/leave/requests/{id}` - Get leave request by ID
- `GET /api/leave/requests/user/{userId}` - Get user leave requests
- `POST /api/leave/requests/{id}/approve` - Approve leave request
- `POST /api/leave/requests/{id}/reject` - Reject leave request
- `GET /api/leave/types` - Get all leave types
- `POST /api/leave/types` - Create leave type

### Payroll Engine
- `POST /api/payroll/calculate` - Calculate payroll
- `POST /api/payroll/test-calculate` - Test calculate with sample data
- `POST /api/payroll/validate` - Validate payroll configuration
- `POST /api/payroll/analyze` - Analyze formula dependencies

## Features

### 1. User Management
- User registration and authentication
- Role-based access (Admin/Employee)
- User profile management

### 2. Attendance Management
- Clock in/out functionality
- Attendance history tracking
- Manual attendance entry by admin
- Date range filtering

### 3. Leave Management
- Leave application
- Leave type configuration
- Leave approval/rejection workflow
- Leave balance tracking

### 4. Payroll Spreadsheet Engine
- User-configurable payroll components
- Formula-based calculations using MVEL
- Dependency-aware formula evaluation
- Test calculate for instant validation
- Real-time spreadsheet-like interface

## Development Notes

### Backend Architecture
- Multi-module Gradle structure for parallel development
- Spring JDBC with DAO pattern for database access
- JWT-based authentication
- MVEL expression engine for formula evaluation
- RESTful API design

### Frontend Architecture
- React 18 with functional components
- React Router for navigation
- Protected routes for authenticated users
- Centralized API service
- Inline CSS styling for simplicity

## Database Schema

The system uses the following main tables:
- `users` - User accounts and profiles
- `attendance` - Attendance records
- `leave_types` - Leave type definitions
- `leave_requests` - Leave applications
- `payroll_config` - Payroll configurations (JSON)
- `payslips` - Generated payslips
- `audit_logs` - System audit trail

## Security

- Password hashing with BCrypt
- JWT token-based authentication
- Role-based access control
- CORS configuration for frontend integration
- SQL injection prevention through parameterized queries

## Future Enhancements

- Advanced reporting and analytics
- Integration with third-party HR systems
- Mobile application
- Advanced leave policies
- Multi-tenant support
- Performance optimization for large datasets

## License

This project is developed as an MVP for educational and demonstration purposes.
