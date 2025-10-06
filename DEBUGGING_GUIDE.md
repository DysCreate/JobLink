# Debugging Guide - Job Platform Application

## Current Issue Summary

You're seeing errors in the Employer Dashboard:
- **Error Message**: "Failed to fetch your jobs"
- **API Response**: `{"error": "SERVER_ERROR", "message": "An error occurred while fetching jobs"}`
- **User**: jane (EMPLOYER)
- **Dashboard Status**: Shows "Your Posted Jobs (0)"

## Root Cause Analysis

The code inspection reveals:
1. ✅ **JOIN FETCH is correctly implemented** in all JobDAOImpl queries
2. ✅ **Hibernate SQL logging is enabled** (`show_sql=true`)
3. ⚠️ **Most likely cause**: No jobs exist in the database yet
4. ⚠️ **Alternative cause**: Error during job creation or fetching

## Debugging Steps

### Step 1: Verify Database State

```powershell
# Check if database and tables exist
mysql -u root -proot -e "SHOW DATABASES LIKE 'job_platform_db';"

# Check tables
mysql -u root -proot job_platform_db -e "SHOW TABLES;"

# Count users
mysql -u root -proot job_platform_db -e "SELECT COUNT(*) as user_count FROM users;"

# Count jobs
mysql -u root -proot job_platform_db -e "SELECT COUNT(*) as job_count FROM jobs;"

# List all users
mysql -u root -proot job_platform_db -e "SELECT id, name, email, role FROM users;"

# List all jobs (if any)
mysql -u root -proot job_platform_db -e "SELECT id, title, status, employer_id FROM jobs;"
```

### Step 2: Start Backend with Logging

```powershell
# Navigate to backend
cd e:\javalin\backend

# Kill any existing process on port 7070
netstat -ano | findstr :7070
# If found, kill: taskkill /F /PID <PID>

# Start backend (watch for SQL output)
mvn exec:java -Dexec.mainClass="com.jobplatform.App"
```

**Watch for**:
- Hibernate table creation logs
- Any SQL errors
- Connection pool messages

### Step 3: Test Job Creation

#### Option A: Using Frontend UI
1. Open browser: `http://localhost:3000`
2. Login as employer (jane)
3. Click "Post New Job"
4. Fill form and submit
5. **Watch backend console for**:
   - INSERT SQL statement
   - Any exceptions
   - Success message

#### Option B: Using curl/Postman
```powershell
# First, login to get token
$loginResponse = Invoke-RestMethod -Uri "http://localhost:7070/api/auth/login" `
  -Method POST `
  -ContentType "application/json" `
  -Body '{"email":"jane@test.com","password":"password123"}'

$token = $loginResponse.token

# Create a job
Invoke-RestMethod -Uri "http://localhost:7070/api/jobs" `
  -Method POST `
  -Headers @{"Authorization"="Bearer $token"} `
  -ContentType "application/json" `
  -Body '{"title":"Test Job","description":"Test Description","pay":50.00,"location":"Test Location","category":"IT"}'
```

### Step 4: Check Backend Logs for Exact Error

When the error occurs, check the backend console output for:
- Full exception stack trace
- The exact SQL query being executed
- LazyInitializationException (if it occurs)
- Database connection errors

### Step 5: Verify User Table

```powershell
# Check if user 'jane' exists and has correct role
mysql -u root -proot job_platform_db -e "SELECT * FROM users WHERE email='jane@test.com';"
```

## Common Issues and Solutions

### Issue 1: Empty Database
**Symptoms**: 
- Jobs count is 0
- Users count is 0

**Solution**: Register users first
```powershell
# Register employer
Invoke-RestMethod -Uri "http://localhost:7070/api/auth/register" `
  -Method POST `
  -ContentType "application/json" `
  -Body '{"name":"Jane Doe","email":"jane@test.com","password":"password123","role":"EMPLOYER"}'

# Register employee
Invoke-RestMethod -Uri "http://localhost:7070/api/auth/register" `
  -Method POST `
  -ContentType "application/json" `
  -Body '{"name":"John Smith","email":"john@test.com","password":"password123","role":"EMPLOYEE"}'
```

### Issue 2: LazyInitializationException Still Occurring
**Solution**: Check if the issue is in getAllJobs() endpoint vs getUserJobs()

Test each endpoint:
```powershell
# Test getAllJobs (no auth required)
Invoke-RestMethod -Uri "http://localhost:7070/api/jobs" -Method GET

# Test getUserJobs (auth required)
$token = "<your-jwt-token>"
Invoke-RestMethod -Uri "http://localhost:7070/api/users/<user-id>/jobs" `
  -Method GET `
  -Headers @{"Authorization"="Bearer $token"}
```

### Issue 3: JWT Token Issues
**Symptoms**: 
- 401 Unauthorized errors
- "Invalid token" messages

**Solution**: 
1. Check token expiration (currently set to 24 hours)
2. Login again to get fresh token
3. Verify token is being sent in Authorization header

### Issue 4: Port Already in Use
```powershell
# Find process
netstat -ano | findstr :7070

# Kill process
taskkill /F /PID <PID>
```

### Issue 5: MySQL Not Running
```powershell
# Check MySQL service
Get-Service -Name "*mysql*"

# Start if stopped
Start-Service MySQL80
```

## Verification Checklist

After fixing, verify:
- [ ] Backend starts without errors
- [ ] Frontend connects to backend
- [ ] User can register
- [ ] User can login
- [ ] Employer can create jobs
- [ ] Jobs appear in employer dashboard
- [ ] Employee can view all jobs
- [ ] Employee can apply to jobs
- [ ] No LazyInitializationException in console

## SQL Queries to Monitor

Watch the backend console for these queries when fetching jobs:

```sql
-- When fetching all jobs
Hibernate: select j1_0.id, e1_0.id, e1_0.email, e1_0.name, e1_0.password,
  e1_0.role, j1_0.category, j1_0.created_at, j1_0.description, 
  j1_0.location, j1_0.pay, j1_0.status, j1_0.title 
from jobs j1_0 
left join users e1_0 on e1_0.id=j1_0.employer_id 
order by j1_0.created_at desc

-- When fetching jobs by employer
Hibernate: select j1_0.id, e1_0.id, e1_0.email, e1_0.name, e1_0.password,
  e1_0.role, j1_0.category, j1_0.created_at, j1_0.description, 
  j1_0.location, j1_0.pay, j1_0.status, j1_0.title 
from jobs j1_0 
left join users e1_0 on e1_0.id=j1_0.employer_id 
where j1_0.employer_id=? 
order by j1_0.created_at desc
```

**Key point**: The `left join users e1_0` should be present in the SQL output, confirming JOIN FETCH is working.

## Next Steps

1. **Start with database verification** (Step 1)
2. **If database is empty**, create test data (register users, create jobs)
3. **If database has data**, check backend logs for exact error
4. **Test job creation flow** to ensure it works
5. **Once job is created successfully**, test fetching jobs again

## Contact Info

If issues persist, provide:
1. Full backend console output (especially during the error)
2. Database state (user count, job count)
3. Exact error message from frontend
4. HTTP response from API (use browser DevTools Network tab)
