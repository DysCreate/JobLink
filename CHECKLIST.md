# Setup and Testing Checklist

Use this checklist to ensure everything is set up correctly and working as expected.

## 📋 Pre-Setup Checklist

### Prerequisites Installed
- [ ] Java 17 or higher (`java -version`)
- [ ] Maven 3.6+ (`mvn -version`)
- [ ] MySQL 8.0+ (MySQL server running)
- [ ] Node.js 16+ (`node -version`)
- [ ] npm (`npm -version`)

### Database Prepared
- [ ] MySQL server is running
- [ ] Database `job_platform_db` created
- [ ] Database credentials updated in `backend/src/main/resources/hibernate.cfg.xml`

## 🔧 Backend Setup Checklist

### Configuration
- [ ] Opened `backend/src/main/resources/hibernate.cfg.xml`
- [ ] Updated `hibernate.connection.username`
- [ ] Updated `hibernate.connection.password`
- [ ] Verified database URL is correct

### Build and Run
- [ ] Navigated to `backend` directory
- [ ] Ran `mvn clean install` successfully
- [ ] No build errors
- [ ] Ran `mvn exec:java -Dexec.mainClass="com.jobplatform.App"`
- [ ] Saw "Server started on http://localhost:7070"
- [ ] Backend is running without errors

### Verify Backend
- [ ] Opened browser to `http://localhost:7070/api/health`
- [ ] Saw "OK" response
- [ ] No errors in backend console

## 🎨 Frontend Setup Checklist

### Installation
- [ ] Navigated to `frontend` directory
- [ ] Ran `npm install` successfully
- [ ] No installation errors
- [ ] All dependencies installed

### Configuration
- [ ] Verified API URL in `src/services/api.js` points to `http://localhost:7070/api`

### Run
- [ ] Ran `npm start`
- [ ] Browser opened automatically to `http://localhost:3000`
- [ ] No compilation errors
- [ ] Home page loads correctly

## ✅ Functionality Testing Checklist

### Home Page
- [ ] Home page loads at `http://localhost:3000`
- [ ] Navigation bar is visible
- [ ] "Login" and "Register" links work
- [ ] No console errors

### Employer Registration
- [ ] Click "Register" button
- [ ] Fill in registration form:
  - Name: "Test Employer"
  - Email: "employer@test.com"
  - Password: "password123"
  - Role: Select "Employer"
- [ ] Click "Register" button
- [ ] Registration successful
- [ ] Redirected to Dashboard
- [ ] Navbar shows user name and role
- [ ] Logout button visible

### Employer - Post Job
- [ ] On Employer Dashboard, click "Post New Job"
- [ ] Fill in job details:
  - Title: "Software Developer"
  - Description: "Looking for experienced developer"
  - Pay: 100000
  - Location: "New York, NY"
  - Category: "Technology"
- [ ] Click "Post Job"
- [ ] Success message appears
- [ ] Job appears in "Your Posted Jobs" section
- [ ] Job status shows "OPEN"

### Employer - View Jobs
- [ ] Job card displays all information correctly
- [ ] Can see job title, pay, location, category
- [ ] "View Details" button works
- [ ] Job details page shows all information
- [ ] "Back to Jobs" button works

### Employee Registration
- [ ] Logout from employer account
- [ ] Click "Register"
- [ ] Fill in registration form:
  - Name: "Test Employee"
  - Email: "employee@test.com"
  - Password: "password123"
  - Role: Select "Employee"
- [ ] Click "Register"
- [ ] Registration successful
- [ ] Redirected to Dashboard
- [ ] Employee dashboard shows

### Employee - Browse Jobs
- [ ] Click "Jobs" in navigation
- [ ] Can see all posted jobs
- [ ] Job posted by employer is visible
- [ ] Job information is correct

### Employee - View Job Details
- [ ] Click "View Details" on a job
- [ ] Job details page loads
- [ ] All job information displayed correctly
- [ ] Employer name shown
- [ ] "Apply for this Job" button visible

### Employee - Apply for Job
- [ ] Click "Apply for this Job"
- [ ] Success message appears: "Successfully applied for the job!"
- [ ] Go to Dashboard
- [ ] Applied job appears in "Your Applied Jobs"
- [ ] Job status updated to "ASSIGNED"

### Login Testing
- [ ] Logout
- [ ] Click "Login"
- [ ] Enter employer email and password
- [ ] Login successful
- [ ] Redirected to Employer Dashboard
- [ ] Logout
- [ ] Login with employee credentials
- [ ] Redirected to Employee Dashboard

### Error Handling
- [ ] Try to register with existing email → Error shown
- [ ] Try to login with wrong password → Error shown
- [ ] Try to access dashboard without login → Redirected to login
- [ ] Try invalid form data → Validation errors shown

## 🔐 Security Testing Checklist

### Authentication
- [ ] Cannot access dashboard without login
- [ ] Token stored in localStorage after login
- [ ] Token included in API requests
- [ ] Logout removes token from localStorage

### Authorization
- [ ] Employer can post jobs
- [ ] Employee cannot post jobs (403 error if attempted via API)
- [ ] Employee can apply for jobs
- [ ] Employer cannot apply for jobs (403 error if attempted via API)
- [ ] Users can only view their own jobs

### Password Security
- [ ] Passwords are not visible in network requests
- [ ] Passwords are hashed (check database)
- [ ] Cannot login with incorrect password

## 🗄️ Database Verification Checklist

### Connect to MySQL
```bash
mysql -u your_username -p
USE job_platform_db;
```

### Verify Tables Created
```sql
SHOW TABLES;
```
- [ ] `users` table exists
- [ ] `jobs` table exists
- [ ] `applications` table exists

### Verify Data
```sql
-- Check users
SELECT id, name, email, role FROM users;
```
- [ ] Employer user exists
- [ ] Employee user exists
- [ ] Passwords are hashed (long encrypted strings)

```sql
-- Check jobs
SELECT id, title, pay, location, status, employer_id FROM jobs;
```
- [ ] Posted job exists
- [ ] employer_id matches employer user
- [ ] Status is correct

```sql
-- Check applications
SELECT id, job_id, employee_id, status FROM applications;
```
- [ ] Application exists after employee applied
- [ ] job_id and employee_id are correct

## 🌐 API Testing Checklist

### Test with curl or Postman

#### Health Check
```bash
curl http://localhost:7070/api/health
```
- [ ] Returns "OK"

#### Register
```bash
curl -X POST http://localhost:7070/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"name":"API User","email":"api@test.com","password":"password123","role":"EMPLOYEE"}'
```
- [ ] Returns 201 status
- [ ] Returns token and user data

#### Login
```bash
curl -X POST http://localhost:7070/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"api@test.com","password":"password123"}'
```
- [ ] Returns 200 status
- [ ] Returns valid token

#### Get Jobs (Public)
```bash
curl http://localhost:7070/api/jobs
```
- [ ] Returns list of jobs
- [ ] Returns 200 status

#### Create Job (Protected)
```bash
curl -X POST http://localhost:7070/api/jobs \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -d '{"title":"API Job","description":"Test","pay":50000,"location":"Remote","category":"Tech"}'
```
- [ ] Returns 201 if employer token
- [ ] Returns 403 if employee token
- [ ] Returns 401 if no token

## 🚨 Common Issues Checklist

### Backend Won't Start
- [ ] MySQL is running
- [ ] Database credentials are correct
- [ ] Database `job_platform_db` exists
- [ ] Port 7070 is not in use
- [ ] Java 17 is installed
- [ ] Maven dependencies downloaded

### Frontend Won't Start
- [ ] Node.js is installed
- [ ] npm dependencies installed
- [ ] Port 3000 is not in use
- [ ] No syntax errors in code

### Cannot Connect to Backend
- [ ] Backend is running on port 7070
- [ ] Check `src/services/api.js` for correct URL
- [ ] CORS is enabled in backend
- [ ] Check browser console for errors

### Login/Registration Not Working
- [ ] Check backend console for errors
- [ ] Verify database connection
- [ ] Check if user already exists
- [ ] Verify password meets requirements (6+ characters)

### Jobs Not Showing
- [ ] Backend has no errors
- [ ] Database has job records
- [ ] API endpoint `/api/jobs` returns data
- [ ] Check browser console for errors

### Cannot Apply for Jobs
- [ ] Logged in as employee (not employer)
- [ ] Token is valid
- [ ] Job status is "OPEN"
- [ ] Haven't already applied

## 📊 Performance Checklist

### Response Times
- [ ] API responses < 1 second
- [ ] Page loads < 2 seconds
- [ ] No lag when navigating

### Console
- [ ] No errors in browser console
- [ ] No warnings (except development warnings)
- [ ] No errors in backend console

## 🎉 Final Verification

### Overall Functionality
- [ ] All pages load correctly
- [ ] Navigation works
- [ ] Authentication works
- [ ] Authorization works (role-based)
- [ ] CRUD operations work
- [ ] Error handling works
- [ ] UI is responsive

### Code Quality
- [ ] No console.error() calls
- [ ] No TODO comments in production code
- [ ] Code is properly formatted
- [ ] Comments where needed

### Documentation
- [ ] README.md is complete
- [ ] QUICKSTART.md is clear
- [ ] API_TESTING.md is helpful
- [ ] All setup steps documented

## ✨ Success Criteria

If you checked all boxes above, congratulations! Your Job Posting Platform is:
- ✅ Fully functional
- ✅ Properly configured
- ✅ Secure
- ✅ Tested
- ✅ Ready to use

## 📝 Notes

Record any issues or observations here:

**Issues Found:**
_________________________
_________________________
_________________________

**Resolutions:**
_________________________
_________________________
_________________________

**Performance Notes:**
_________________________
_________________________
_________________________

---

Last Updated: October 5, 2025
Version: 1.0
