# Global Exception Handling Documentation

## Overview
This application implements comprehensive global exception handling using `@RestControllerAdvice` to provide consistent error responses across all endpoints.

## Exception Types Handled

### 1. **ResourceNotFoundException** (404)
- **When**: Resource not found in database
- **Example**: Student with ID 999 doesn't exist
- **Response**:
```json
{
  "status": 404,
  "message": "Student not found with ID: 999",
  "timestamp": "2025-11-28T10:30:00"
}
```

### 2. **Validation Errors** (400)
- **When**: `@Valid` annotation fails on request body
- **Example**: Missing required fields or invalid data format
- **Response**:
```json
{
  "status": 400,
  "error": "Validation Failed",
  "message": "Invalid input data",
  "fieldErrors": {
    "name": "Name is required",
    "email": "Email should be valid"
  },
  "timestamp": "2025-11-28T10:30:00",
  "path": "/api/students"
}
```

### 3. **DuplicateResourceException** (409)
- **When**: Attempting to create a resource that already exists
- **Example**: Username already taken during registration
- **Response**:
```json
{
  "status": 409,
  "message": "Username already exists",
  "timestamp": "2025-11-28T10:30:00"
}
```

### 4. **BadCredentialsException** (401)
- **When**: Invalid login credentials
- **Response**:
```json
{
  "status": 401,
  "message": "Invalid username or password",
  "timestamp": "2025-11-28T10:30:00"
}
```

### 5. **JWT Expired Token** (401)
- **When**: JWT token has expired
- **Response**:
```json
{
  "status": 401,
  "message": "JWT token has expired. Please login again",
  "timestamp": "2025-11-28T10:30:00"
}
```

### 6. **Invalid JWT Signature** (401)
- **When**: JWT token signature is invalid
- **Response**:
```json
{
  "status": 401,
  "message": "Invalid JWT signature",
  "timestamp": "2025-11-28T10:30:00"
}
```

### 7. **Malformed JWT** (400)
- **When**: JWT token format is incorrect
- **Response**:
```json
{
  "status": 400,
  "message": "Malformed JWT token",
  "timestamp": "2025-11-28T10:30:00"
}
```

### 8. **Invalid Request Body** (400)
- **When**: JSON parsing fails or invalid format
- **Response**:
```json
{
  "status": 400,
  "message": "Invalid request body format. Please check your JSON",
  "timestamp": "2025-11-28T10:30:00"
}
```

### 9. **Type Mismatch** (400)
- **When**: Path variable or parameter type doesn't match
- **Example**: Passing "abc" for Long ID
- **Response**:
```json
{
  "status": 400,
  "message": "Invalid value 'abc' for parameter 'id'. Expected type: Long",
  "timestamp": "2025-11-28T10:30:00"
}
```

### 10. **Missing Request Parameters** (400)
- **When**: Required query parameter is missing
- **Response**:
```json
{
  "status": 400,
  "message": "Required parameter 'page' is missing",
  "timestamp": "2025-11-28T10:30:00"
}
```

### 11. **Method Not Supported** (405)
- **When**: Using wrong HTTP method (e.g., POST instead of GET)
- **Response**:
```json
{
  "status": 405,
  "message": "HTTP method 'POST' is not supported for this endpoint. Supported methods: [GET, PUT]",
  "timestamp": "2025-11-28T10:30:00"
}
```

### 12. **Endpoint Not Found** (404)
- **When**: Accessing non-existent endpoint
- **Response**:
```json
{
  "status": 404,
  "message": "Endpoint not found: /api/invalid-endpoint",
  "timestamp": "2025-11-28T10:30:00"
}
```

### 13. **Illegal Argument** (400)
- **When**: Invalid argument passed to method
- **Response**:
```json
{
  "status": 400,
  "message": "Invalid argument provided",
  "timestamp": "2025-11-28T10:30:00"
}
```

### 14. **Authentication Exception** (401)
- **When**: General authentication failure
- **Response**:
```json
{
  "status": 401,
  "message": "Authentication failed: Access denied",
  "timestamp": "2025-11-28T10:30:00"
}
```

### 15. **Generic Exception** (500)
- **When**: Unexpected server error
- **Response**:
```json
{
  "status": 500,
  "message": "An unexpected error occurred. Please try again later",
  "timestamp": "2025-11-28T10:30:00"
}
```

## Custom Exception Classes

### Available Custom Exceptions:
1. `ResourceNotFoundException` - For 404 errors
2. `DuplicateResourceException` - For 409 conflicts
3. `UnauthorizedException` - For 401 unauthorized access
4. `BadRequestException` - For 400 bad requests

### Usage Example:
```java
// In your service class
public Student getById(Long id) {
    return studentRepository.findById(id)
        .orElseThrow(() -> 
            new ResourceNotFoundException("Student not found with ID: " + id)
        );
}
```

## Testing Exception Handling

### Test Scenarios:

1. **Test 404 - Resource Not Found**
```bash
GET http://localhost:8080/api/students/9999
```

2. **Test 400 - Validation Error**
```bash
POST http://localhost:8080/api/students/save
Content-Type: application/json

{
  "name": "",
  "course": ""
}
```

3. **Test 401 - Invalid Credentials**
```bash
POST http://localhost:8080/auth/login
Content-Type: application/json

{
  "username": "wrong",
  "password": "wrong"
}
```

4. **Test 401 - Expired Token**
```bash
GET http://localhost:8080/api/students
Authorization: Bearer <expired_token>
```

5. **Test 400 - Invalid JSON**
```bash
POST http://localhost:8080/api/students/save
Content-Type: application/json

{
  "name": "John",
  "invalid json
}
```

6. **Test 405 - Wrong HTTP Method**
```bash
POST http://localhost:8080/api/students/1
```

7. **Test 400 - Type Mismatch**
```bash
GET http://localhost:8080/api/students/abc
```

## Benefits

✅ **Consistent Error Format** - All errors follow the same structure
✅ **Clear Error Messages** - User-friendly messages for debugging
✅ **Security** - Sensitive information is not exposed
✅ **Maintainability** - Centralized error handling logic
✅ **Client-Friendly** - Easy to parse and handle on frontend
✅ **Production-Ready** - Comprehensive coverage of common errors
