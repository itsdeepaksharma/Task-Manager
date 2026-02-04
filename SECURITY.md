# Task Tracker Security Implementation

## Overview
This document describes the comprehensive Spring Security implementation with JWT authentication for the Task Tracker application.

## Security Features Implemented

### 1. Authentication
- **JWT Token-based Authentication**
- **User Registration and Login**
- **Password Encryption with BCrypt**
- **Role-based Access Control**

### 2. Authorization
- **USER Role**: Can create, read, update tasks
- **ADMIN Role**: Full access including delete operations
- **Public Endpoints**: Some task endpoints are publicly accessible

### 3. Security Components

#### JWT Token Provider (`JwtTokenProvider`)
- Generates JWT tokens with 24-hour expiration
- Validates tokens and extracts username
- Uses HS256 algorithm with configurable secret

#### Authentication Filter (`JwtAuthenticationFilter`)
- Intercepts all requests except public endpoints
- Validates JWT tokens from Authorization header
- Sets authentication in SecurityContext

#### Security Configuration (`SecurityConfig`)
- Configures endpoint permissions
- Sets up CORS, CSRF, and session management
- Integrates JWT filter with Spring Security

#### User Details Service (`CustomUserDetailsService`)
- Loads users by username or email
- Implements Spring Security UserDetailsService
- Supports authentication with username or email

### 4. API Endpoints Security

#### Public Endpoints (No Authentication Required)
```
POST /api/auth/signin     - User login
POST /api/auth/signup     - User registration
GET  /api/tasks/get-all-tasks
GET  /api/tasks/{id}
GET  /api/tasks/search
GET  /api/tasks/status/{status}
GET  /api/tasks/due-before/{date}
```

#### Protected Endpoints (Authentication Required)
```
POST /api/tasks/create-task     - USER, ADMIN
PUT  /api/tasks/{id}             - USER, ADMIN
DELETE /api/tasks/{id}           - ADMIN only
PATCH /api/tasks/{id}/status     - USER, ADMIN
GET  /api/auth/me                - Authenticated users
```

#### Admin Only Endpoints
```
/api/admin/**                     - ADMIN only
```

### 5. User Entity Security Features
- Implements Spring Security `UserDetails`
- Provides role-based authorities
- Supports account status checks
- Automatic timestamp management

### 6. Authentication Flow

#### Login Flow
1. User sends credentials to `/api/auth/signin`
2. `AuthenticationManager` validates credentials
3. `JwtTokenProvider` generates JWT token
4. Token returned in response with user info

#### Protected Request Flow
1. Client includes JWT in `Authorization: Bearer <token>` header
2. `JwtAuthenticationFilter` extracts and validates token
3. User details loaded and authentication set
4. Request proceeds to controller with security context

### 7. Security Configuration Details

#### Password Security
- BCrypt hashing with default strength (10)
- Passwords never stored in plain text
- Secure password validation during registration

#### Token Security
- 24-hour token expiration
- Configurable secret key
- Proper token validation and error handling

#### CORS Configuration
- Supports cross-origin requests
- Configurable allowed origins and methods
- Credentials support enabled

### 8. Error Handling
- Custom authentication entry point
- Structured error responses
- Proper HTTP status codes
- Security-related logging

### 9. Usage Examples

#### Register New User
```bash
curl -X POST http://localhost:8081/api/auth/signup \
  -H "Content-Type: application/json" \
  -d '{
    "username": "john_doe",
    "email": "john@example.com",
    "password": "password123",
    "firstName": "John",
    "lastName": "Doe"
  }'
```

#### Login
```bash
curl -X POST http://localhost:8081/api/auth/signin \
  -H "Content-Type: application/json" \
  -d '{
    "username": "john_doe",
    "password": "password123"
  }'
```

#### Access Protected Endpoint
```bash
curl -X POST http://localhost:8081/api/tasks/create-task \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <your-jwt-token>" \
  -d '{
    "title": "New Task",
    "description": "Task description",
    "status": "PENDING",
    "dueDate": "2024-12-31"
  }'
```

### 10. Security Best Practices Implemented
- Stateless authentication with JWT
- Proper password hashing
- Role-based access control
- Input validation and sanitization
- Security headers configuration
- Comprehensive logging
- Error handling without information leakage

### 11. Configuration Properties
```properties
# JWT Configuration
app.jwt-secret=mySecretKeyForTaskTrackerApplication...
app.jwt-expiration-milliseconds=86400000

# Security Logging
logging.level.com.task.task_tracker.security=DEBUG
```

### 12. Testing Security
- Unit tests for security components
- Integration tests for authentication flow
- Security configuration testing
- Role-based access testing

This security implementation provides robust authentication and authorization for the Task Tracker application while maintaining clean separation of concerns and following Spring Security best practices.
