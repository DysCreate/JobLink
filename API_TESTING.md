# API Testing Guide

This guide helps you test the API endpoints using tools like Postman, curl, or any HTTP client.

## Base URL
```
http://localhost:7070/api
```

## Testing Flow

### 1. Health Check
```bash
curl http://localhost:7070/api/health
```
Expected: `OK`

### 2. Register Employer
```bash
curl -X POST http://localhost:7070/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "name": "John Employer",
    "email": "employer@example.com",
    "password": "password123",
    "role": "EMPLOYER"
  }'
```

Save the `token` from response for later use.

### 3. Register Employee
```bash
curl -X POST http://localhost:7070/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Jane Employee",
    "email": "employee@example.com",
    "password": "password123",
    "role": "EMPLOYEE"
  }'
```

### 4. Login
```bash
curl -X POST http://localhost:7070/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "employer@example.com",
    "password": "password123"
  }'
```

### 5. Create Job (Employer)
Replace `YOUR_TOKEN` with the actual token:
```bash
curl -X POST http://localhost:7070/api/jobs \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -d '{
    "title": "Senior Software Developer",
    "description": "We are looking for an experienced developer...",
    "pay": 120000.00,
    "location": "San Francisco, CA",
    "category": "Technology"
  }'
```

### 6. Get All Jobs (Public)
```bash
curl http://localhost:7070/api/jobs
```

### 7. Get Job by ID (Public)
```bash
curl http://localhost:7070/api/jobs/1
```

### 8. Apply for Job (Employee)
Replace `YOUR_TOKEN` with employee token and `1` with job ID:
```bash
curl -X PUT http://localhost:7070/api/jobs/1/assign \
  -H "Authorization: Bearer YOUR_TOKEN"
```

### 9. Get User's Jobs
Replace `YOUR_TOKEN` and `USER_ID`:
```bash
curl http://localhost:7070/api/users/1/jobs \
  -H "Authorization: Bearer YOUR_TOKEN"
```

## Postman Collection

### Setup
1. Create a new collection in Postman
2. Add these variables:
   - `base_url`: http://localhost:7070/api
   - `employer_token`: (will be set after login)
   - `employee_token`: (will be set after login)

### Requests

#### 1. Register Employer
- Method: POST
- URL: `{{base_url}}/auth/register`
- Body (JSON):
```json
{
  "name": "John Employer",
  "email": "employer@test.com",
  "password": "password123",
  "role": "EMPLOYER"
}
```
- Tests (to save token):
```javascript
if (pm.response.code === 201) {
  pm.collectionVariables.set("employer_token", pm.response.json().token);
}
```

#### 2. Login Employer
- Method: POST
- URL: `{{base_url}}/auth/login`
- Body (JSON):
```json
{
  "email": "employer@test.com",
  "password": "password123"
}
```

#### 3. Create Job
- Method: POST
- URL: `{{base_url}}/jobs`
- Headers:
  - Authorization: `Bearer {{employer_token}}`
- Body (JSON):
```json
{
  "title": "Software Engineer",
  "description": "Looking for talented developers",
  "pay": 100000,
  "location": "Remote",
  "category": "Technology"
}
```

#### 4. Get All Jobs
- Method: GET
- URL: `{{base_url}}/jobs`

#### 5. Apply for Job
- Method: PUT
- URL: `{{base_url}}/jobs/1/assign`
- Headers:
  - Authorization: `Bearer {{employee_token}}`

## Expected Responses

### Success Responses

#### Register/Login Success (201/200)
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "userId": 1,
  "name": "John Doe",
  "email": "john@example.com",
  "role": "EMPLOYER"
}
```

#### Job Created (201)
```json
{
  "id": 1,
  "title": "Software Developer",
  "description": "Looking for...",
  "pay": 75000.00,
  "location": "New York, NY",
  "category": "Technology",
  "status": "OPEN",
  "employerId": 1,
  "employerName": "John Employer",
  "employerEmail": "employer@test.com",
  "createdAt": "2025-10-05T10:00:00"
}
```

### Error Responses

#### Validation Error (400)
```json
{
  "error": "VALIDATION_ERROR",
  "message": "Email is required"
}
```

#### Unauthorized (401)
```json
{
  "error": "UNAUTHORIZED",
  "message": "Invalid or expired token"
}
```

#### Forbidden (403)
```json
{
  "error": "FORBIDDEN",
  "message": "Only employers can create jobs"
}
```

#### Not Found (404)
```json
{
  "error": "JOB_NOT_FOUND",
  "message": "Job not found"
}
```

#### Conflict (409)
```json
{
  "error": "USER_EXISTS",
  "message": "User with this email already exists"
}
```

## Testing Scenarios

### Scenario 1: Complete Job Posting Flow
1. Register employer → Save token
2. Create 3 different jobs
3. Get all jobs (verify 3 jobs exist)
4. Get specific job by ID

### Scenario 2: Complete Job Application Flow
1. Register employee → Save token
2. Get all jobs
3. Apply for a job
4. Get employee's jobs (verify application)

### Scenario 3: Security Testing
1. Try to create job without token → Should fail (401)
2. Try to create job with employee token → Should fail (403)
3. Try to apply with expired/invalid token → Should fail (401)
4. Try to access another user's jobs → Should fail (403)

### Scenario 4: Error Handling
1. Register with existing email → Should fail (409)
2. Login with wrong password → Should fail (401)
3. Create job with missing fields → Should fail (400)
4. Apply for non-existent job → Should fail (404)

## Validation Rules

### Registration
- Name: Required, not empty
- Email: Required, valid email format
- Password: Required, minimum 6 characters
- Role: Required, must be "EMPLOYER" or "EMPLOYEE"

### Job Creation
- Title: Required, not empty
- Description: Required, not empty
- Pay: Required, must be > 0
- Location: Required, not empty
- Category: Optional

### Authentication
- JWT token must be included in Authorization header
- Format: `Bearer <token>`
- Token must be valid and not expired

## Tips for Testing

1. **Use environment variables** in Postman for base URL and tokens
2. **Save tokens** automatically using Postman tests
3. **Test error cases** as well as success cases
4. **Check response times** (should be < 1 second for most endpoints)
5. **Verify database state** after operations
6. **Test with multiple users** to ensure isolation
7. **Check logs** in backend console for debugging

## Common Issues

### "401 Unauthorized"
- Check if token is included in header
- Verify token format: `Bearer <token>`
- Check if token has expired (24 hours)

### "403 Forbidden"
- Verify user role matches endpoint requirements
- Employers can only create jobs
- Employees can only apply for jobs

### "409 Conflict"
- User already exists with that email
- Already applied for this job

### Database Errors
- Check if MySQL is running
- Verify database connection in hibernate.cfg.xml
- Check if tables are created
