# Student Management System - API Documentation

## Base URL
```
http://localhost:8080
```

---

## 🔐 Authentication Endpoints

### 1. Register User
**POST** `/auth/signup`

**Request Body:**
```json
{
  "username": "john_doe",
  "password": "password123",
  "role": "USER"
}
```

**Validation Rules:**
- `username`: Required, 3-50 characters
- `password`: Required, minimum 6 characters
- `role`: Required

**Success Response (201 Created):**
```json
{
  "id": 1,
  "username": "john_doe",
  "role": "USER"
}
```

**Error Response (400 Bad Request):**
```json
{
  "status": 400,
  "error": "Validation Failed",
  "message": "Invalid input data",
  "fieldErrors": {
    "username": "Username must be between 3 and 50 characters",
    "password": "Password must be at least 6 characters"
  },
  "timestamp": "2025-11-28T10:30:00",
  "path": "/auth/signup"
}
```

---

### 2. Login
**POST** `/auth/login`

**Request Body:**
```json
{
  "username": "john_doe",
  "password": "password123"
}
```

**Validation Rules:**
- `username`: Required
- `password`: Required

**Success Response (200 OK):**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "username": "john_doe",
  "role": "USER"
}
```

**Error Response (401 Unauthorized):**
```json
{
  "status": 401,
  "message": "Invalid username or password",
  "timestamp": "2025-11-28T10:30:00"
}
```

---

## 👨‍🎓 Student CRUD Endpoints

### 3. Create Student
**POST** `/api/students/save`

**Headers:**
```
Authorization: Bearer <your_jwt_token>
Content-Type: application/json
```

**Request Body:**
```json
{
  "name": "John Smith",
  "course": "Computer Science",
  "address": "123 Main St, City",
  "phnNumber": 1234567890,
  "joinDate": "2024-01-15",
  "dob": "2000-05-20"
}
```

**Validation Rules:**
- `name`: Required, not blank
- `course`: Required, not blank
- `address`: Required, not blank
- `phnNumber`: Required, must be a number
- `joinDate`: Required, cannot be in the future
- `dob`: Required, must be in the past

**Success Response (201 Created):**
```json
{
  "id": 1,
  "name": "John Smith",
  "course": "Computer Science",
  "address": "123 Main St, City",
  "phnNumber": 1234567890,
  "joinDate": "2024-01-15",
  "dob": "2000-05-20"
}
```

**Error Response (400 Bad Request):**
```json
{
  "status": 400,
  "error": "Validation Failed",
  "message": "Invalid input data",
  "fieldErrors": {
    "name": "Name is required",
    "dob": "Date of birth must be in the past"
  },
  "timestamp": "2025-11-28T10:30:00",
  "path": "/api/students/save"
}
```

---

### 4. Get Student by ID
**GET** `/api/students/{id}`

**No Authentication Required** (Public endpoint)

**Example:**
```
GET /api/students/1
```

**Success Response (200 OK):**
```json
{
  "id": 1,
  "name": "John Smith",
  "course": "Computer Science",
  "address": "123 Main St, City",
  "phnNumber": 1234567890,
  "joinDate": "2024-01-15",
  "dob": "2000-05-20"
}
```

**Error Response (404 Not Found):**
```json
{
  "status": 404,
  "message": "Student not found with ID: 999",
  "timestamp": "2025-11-28T10:30:00"
}
```

---

### 5. Get All Students (Simple List)
**GET** `/api/students`

**No Authentication Required** (Public endpoint)

**Success Response (200 OK):**
```json
[
  {
    "id": 1,
    "name": "John Smith",
    "course": "Computer Science",
    "address": "123 Main St, City",
    "phnNumber": 1234567890,
    "joinDate": "2024-01-15",
    "dob": "2000-05-20"
  },
  {
    "id": 2,
    "name": "Jane Doe",
    "course": "Mathematics",
    "address": "456 Oak Ave, Town",
    "phnNumber": 9876543210,
    "joinDate": "2024-02-20",
    "dob": "2001-08-15"
  }
]
```

---

### 6. Get All Students with Pagination & Sorting ⭐
**GET** `/api/students/paginated`

**No Authentication Required** (Public endpoint)

**Query Parameters:**
- `page` (optional, default: 0) - Page number (0-indexed)
- `size` (optional, default: 10) - Number of items per page
- `sortBy` (optional, default: "id") - Field to sort by (id, name, course, joinDate, etc.)
- `sortDir` (optional, default: "asc") - Sort direction (asc or desc)

**Examples:**

1. **Get first page with 10 students:**
```
GET /api/students/paginated
```

2. **Get second page with 5 students:**
```
GET /api/students/paginated?page=1&size=5
```

3. **Sort by name in ascending order:**
```
GET /api/students/paginated?sortBy=name&sortDir=asc
```

4. **Sort by join date in descending order:**
```
GET /api/students/paginated?sortBy=joinDate&sortDir=desc
```

5. **Complex query - Page 2, 20 items, sorted by course:**
```
GET /api/students/paginated?page=1&size=20&sortBy=course&sortDir=asc
```

**Success Response (200 OK):**
```json
{
  "content": [
    {
      "id": 1,
      "name": "John Smith",
      "course": "Computer Science",
      "address": "123 Main St, City",
      "phnNumber": 1234567890,
      "joinDate": "2024-01-15",
      "dob": "2000-05-20"
    },
    {
      "id": 2,
      "name": "Jane Doe",
      "course": "Mathematics",
      "address": "456 Oak Ave, Town",
      "phnNumber": 9876543210,
      "joinDate": "2024-02-20",
      "dob": "2001-08-15"
    }
  ],
  "pageable": {
    "sort": {
      "sorted": true,
      "unsorted": false,
      "empty": false
    },
    "pageNumber": 0,
    "pageSize": 10,
    "offset": 0,
    "paged": true,
    "unpaged": false
  },
  "totalPages": 5,
  "totalElements": 50,
  "last": false,
  "first": true,
  "size": 10,
  "number": 0,
  "sort": {
    "sorted": true,
    "unsorted": false,
    "empty": false
  },
  "numberOfElements": 10,
  "empty": false
}
```

**Response Fields Explanation:**
- `content`: Array of student objects for current page
- `totalPages`: Total number of pages
- `totalElements`: Total number of students in database
- `size`: Number of items per page
- `number`: Current page number (0-indexed)
- `first`: Is this the first page?
- `last`: Is this the last page?
- `numberOfElements`: Number of elements in current page

---

### 7. Update Student
**PUT** `/api/students/{id}`

**Headers:**
```
Authorization: Bearer <your_jwt_token>
Content-Type: application/json
```

**Request Body:**
```json
{
  "name": "John Smith Updated",
  "course": "Data Science",
  "address": "789 New St, City",
  "phnNumber": 1112223333,
  "joinDate": "2024-01-15",
  "dob": "2000-05-20"
}
```

**Success Response (200 OK):**
```json
{
  "id": 1,
  "name": "John Smith Updated",
  "course": "Data Science",
  "address": "789 New St, City",
  "phnNumber": 1112223333,
  "joinDate": "2024-01-15",
  "dob": "2000-05-20"
}
```

**Error Response (404 Not Found):**
```json
{
  "status": 404,
  "message": "Cannot update. Student not found with ID: 999",
  "timestamp": "2025-11-28T10:30:00"
}
```

---

### 8. Delete Student
**DELETE** `/api/students/{id}`

**Headers:**
```
Authorization: Bearer <your_jwt_token>
```

**Example:**
```
DELETE /api/students/1
```

**Success Response (200 OK):**
```json
"Student deleted successfully with ID: 1"
```

**Error Response (404 Not Found):**
```json
{
  "status": 404,
  "message": "Cannot delete. Student not found with ID: 999",
  "timestamp": "2025-11-28T10:30:00"
}
```

---

## 🔒 Security Notes

### Public Endpoints (No Authentication Required):
- `POST /auth/signup`
- `POST /auth/login`
- `GET /api/students` (all students)
- `GET /api/students/{id}` (single student)
- `GET /api/students/paginated` (paginated students)

### Protected Endpoints (JWT Token Required):
- `POST /api/students/save`
- `PUT /api/students/{id}`
- `DELETE /api/students/{id}`

### How to Use JWT Token:
1. Login via `/auth/login`
2. Copy the `token` from response
3. Add to request headers:
   ```
   Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
   ```

---

## 📊 Pagination Best Practices

### Recommended Page Sizes:
- Mobile: 5-10 items
- Desktop: 10-20 items
- API: 20-50 items

### Sortable Fields:
- `id` - Student ID
- `name` - Student name
- `course` - Course name
- `joinDate` - Join date
- `dob` - Date of birth
- `address` - Address
- `phnNumber` - Phone number

### Example Use Cases:

**1. Show newest students first:**
```
GET /api/students/paginated?sortBy=joinDate&sortDir=desc
```

**2. Alphabetical list of students:**
```
GET /api/students/paginated?sortBy=name&sortDir=asc
```

**3. Students by age (oldest first):**
```
GET /api/students/paginated?sortBy=dob&sortDir=asc
```

---

## ⚠️ Common Error Responses

### 400 Bad Request - Validation Error
```json
{
  "status": 400,
  "error": "Validation Failed",
  "message": "Invalid input data",
  "fieldErrors": {
    "field_name": "error message"
  },
  "timestamp": "2025-11-28T10:30:00",
  "path": "/api/endpoint"
}
```

### 401 Unauthorized - Invalid/Expired Token
```json
{
  "status": 401,
  "message": "JWT token has expired. Please login again",
  "timestamp": "2025-11-28T10:30:00"
}
```

### 404 Not Found - Resource Not Found
```json
{
  "status": 404,
  "message": "Student not found with ID: 999",
  "timestamp": "2025-11-28T10:30:00"
}
```

### 409 Conflict - Duplicate Resource
```json
{
  "status": 409,
  "message": "Username already exists",
  "timestamp": "2025-11-28T10:30:00"
}
```

### 500 Internal Server Error
```json
{
  "status": 500,
  "message": "An unexpected error occurred. Please try again later",
  "timestamp": "2025-11-28T10:30:00"
}
```
