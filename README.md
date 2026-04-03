Finance Dashboard Backend
1. Project Overview

This is a Finance Dashboard backend built using Spring Boot with JWT authentication and role-based access control. The system allows management of users, financial records, and provides dashboard summary data such as total income, expenses, net balance, and recent activity.

It is designed for multiple roles:

Viewer: Can view dashboard and records
Analyst: Can view and manage financial records, access insights
Admin: Full access – manage users and records

This backend is structured to demonstrate clean architecture, security, and maintainable service design.

2. Tech Stack
Backend Framework: Spring Boot
Database: PostgreSQL / NeonDB
ORM: Hibernate / JPA
Authentication: JWT
Password Hashing: BCrypt
Build Tool: Maven
Optional: Docker & docker-compose
3. Features
User Management
Create, read, and delete users (Admin only)
Assign roles (Viewer, Analyst, Admin)
Passwords stored securely with BCrypt
Financial Records
Create, read, update, delete records (based on role)
Record fields: amount, type (INCOME/EXPENSE), category, date, description
Filter records by type, category, or date
Dashboard Summary
Total income and expenses
Net balance
Category-wise totals
Recent activity (latest transactions)
Security
JWT-based authentication
Role-based access control (Viewer / Analyst / Admin)
Unauthorized actions return 403 Forbidden
Validation & Error Handling
Input validation for records and users
Meaningful HTTP status codes (400, 401, 403, 404)
Global exception handler
Seed Data
Admin: admin/admin123
Analyst: analyst/analyst123
Viewer: viewer/viewer123
4. Setup Instructions
Database
Create database: finance_db
Username/password: postgres/postgres (update application.properties if different)
Spring Boot
# Build project
mvn clean install

# Run backend
java -jar target/finance-dashboard.jar
Docker (Optional)
docker build -t finance-dashboard .
docker-compose up
Environment
application.properties contains database URL, credentials, JWT secret, and server port
JWT expiration: 1 day
5. API Endpoints
Method	Endpoint	Role Required	Request Body Example	Description
POST	/api/auth/login	Public	{ "username": "admin", "password": "admin123" }	Login and receive JWT token
GET	/api/users	Admin	N/A	List all users
GET	/api/users/{id}	Admin	N/A	Get specific user
POST	/api/users	Admin	{ "username":"newuser", "password":"pass123", "role":"ANALYST" }	Create new user
DELETE	/api/users/{id}	Admin	N/A	Delete user
GET	/api/records	Viewer+	N/A	List all financial records
GET	/api/records/{id}	Viewer+	N/A	Get record by ID
POST	/api/records	Analyst/Admin	{ "amount":5000, "type":"INCOME", "category":"Salary", "date":"2026-04-04", "description":"April salary" }	Create record
PUT	/api/records/{id}	Analyst/Admin	Same as POST	Update record
DELETE	/api/records/{id}	Admin	N/A	Delete record
GET	/api/records/dashboard	Viewer+	N/A	Get dashboard summary (total income/expenses, net balance)

Note: Add Authorization: Bearer <JWT_TOKEN> in headers for protected endpoints.

6. Assumptions
Passwords are always hashed with BCrypt
Roles are strictly enforced
Users cannot perform actions outside their role (403 Forbidden)
Dashboard summary aggregates all user records visible to their role
No frontend; API is tested with Postman / HTTP clients
7. Demo / Testing

Login as seeded admin:

POST /api/auth/login
{
    "username": "admin",
    "password": "admin123"
}

Create user using admin token:

POST /api/users
{
    "username": "analyst2",
    "password": "analyst2123",
    "role": "ANALYST"
}

Create financial record as analyst:

POST /api/records
{
    "amount": 1200,
    "type": "INCOME",
    "category": "Freelance",
    "date": "2026-04-04",
    "description": "Project payment"
}

Get dashboard summary as viewer:

GET /api/records/dashboard
Unauthorized test: Try creating a record as viewer → should return 403

Optional: Export Postman collection to show all working endpoints.

8. Optional Enhancements
Pagination for /api/records
Filtering by date/category/type
Soft delete (inactive records instead of delete)
Unit tests for services
Swagger/OpenAPI documentation
Dockerized deployment
9. Submission Notes
All core requirements from the assignment are implemented
Seed data and JWT authentication ensure secure testing
The backend demonstrates clean structure, role-based logic, validation, and maintainability
Project is ready to test with Postman or any REST client