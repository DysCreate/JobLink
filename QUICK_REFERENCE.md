# ⚡ Quick Reference - Job Platform

## 🚀 Start the Application

### Windows (Easiest):
```bash
start-backend.bat    # Terminal 1
start-frontend.bat   # Terminal 2
```

### PowerShell/CMD:
```bash
cd backend && mvn exec:java        # Terminal 1
cd frontend && npm start            # Terminal 2
```

---

## 🌐 URLs

| Service | URL |
|---------|-----|
| Backend API | http://localhost:7070 |
| Frontend App | http://localhost:3000 |
| Health Check | http://localhost:7070/api/health |

---

## 📡 API Endpoints

### Public Endpoints
```
POST /api/auth/register    # Register new user
POST /api/auth/login       # Login
GET  /api/jobs             # Get all jobs
GET  /api/jobs/{id}        # Get job by ID
```

### Protected Endpoints (Require JWT Token)
```
POST /api/jobs                  # Create job (EMPLOYER only)
PUT  /api/jobs/{id}/assign      # Apply for job (EMPLOYEE only)
GET  /api/users/{id}/jobs       # Get user's jobs
```

---

## 🔑 Default Test Users

Create these users via the registration endpoint or UI:

### Employer Account:
```json
{
  "name": "Test Employer",
  "email": "employer@test.com",
  "password": "password123",
  "role": "EMPLOYER"
}
```

### Employee Account:
```json
{
  "name": "Test Employee",
  "email": "employee@test.com",
  "password": "password123",
  "role": "EMPLOYEE"
}
```

---

## 🛠️ Common Commands

### Backend:
```bash
# Build
cd backend && mvn clean install

# Run
cd backend && mvn exec:java

# Run with explicit main class (if needed)
cd backend && mvn exec:java "-Dexec.mainClass=com.jobplatform.App"

# Check for errors
cd backend && mvn compile
```

### Frontend:
```bash
# Install dependencies
cd frontend && npm install

# Start dev server
cd frontend && npm start

# Build for production
cd frontend && npm run build
```

### Database:
```sql
-- Create database
CREATE DATABASE job_platform_db;

-- Use database
USE job_platform_db;

-- Show tables (after first run)
SHOW TABLES;

-- View users
SELECT * FROM users;

-- View jobs
SELECT * FROM jobs;

-- View applications
SELECT * FROM applications;
```

---

## 🐛 Quick Troubleshooting

| Problem | Solution |
|---------|----------|
| Port 7070 in use | Change port in `App.java` |
| Port 3000 in use | Set `PORT=3001` before `npm start` |
| Database connection failed | Check MySQL credentials in `hibernate.cfg.xml` |
| "Unknown lifecycle phase" | Add quotes: `mvn exec:java "-Dexec.mainClass=..."` |
| CORS error | Ensure backend is running first |
| 401 Unauthorized | Check JWT token is sent in Authorization header |

---

## 📁 Important Files

### Backend:
- `backend/pom.xml` - Maven dependencies
- `backend/src/main/resources/hibernate.cfg.xml` - Database config
- `backend/src/main/java/com/jobplatform/App.java` - Main entry point

### Frontend:
- `frontend/package.json` - npm dependencies
- `frontend/src/services/api.js` - API configuration
- `frontend/src/context/AuthContext.js` - Authentication state

---

## 🔄 Full Reset

If everything is broken, start fresh:

```bash
# 1. Stop all running servers (Ctrl+C)

# 2. Reset backend
cd backend
mvn clean
mvn clean install

# 3. Reset frontend
cd ../frontend
rm -rf node_modules
npm install

# 4. Reset database (WARNING: Deletes all data!)
mysql -u root -p
DROP DATABASE job_platform_db;
CREATE DATABASE job_platform_db;
EXIT;

# 5. Start backend
cd ../backend
mvn exec:java

# 6. Start frontend (new terminal)
cd ../frontend
npm start
```

---

## 📚 Documentation Index

- `README.md` - Complete project documentation
- `QUICKSTART.md` - Step-by-step setup guide
- `RUNNING_THE_APP.md` - Detailed run instructions
- `BUILD_FIX_SUMMARY.md` - Build issue solutions
- `API_TESTING.md` - API testing examples
- `CHECKLIST.md` - Testing checklist
- `DEPLOYMENT.md` - Production deployment guide
- `ARCHITECTURE.md` - System architecture diagrams

---

## ✅ Health Checks

### Check if Backend is Running:
```bash
curl http://localhost:7070/api/health
# Expected: OK
```

### Check if Database is Connected:
Try registering a user - if successful, database connection works.

### Check if Frontend Can Reach Backend:
Open browser console at http://localhost:3000 and check for any CORS or network errors.

---

## 🎯 Quick Test Flow

1. **Start Backend:** `cd backend && mvn exec:java`
2. **Start Frontend:** `cd frontend && npm start`
3. **Open Browser:** http://localhost:3000
4. **Register Employer:** Click "Register" → Choose "Employer"
5. **Post a Job:** Login → Dashboard → "Post New Job"
6. **Register Employee:** Logout → Register → Choose "Employee"  
7. **Apply for Job:** Browse Jobs → Click job → "Apply Now"
8. **Check Dashboards:** Both users can see their jobs in Dashboard

Done! 🎉
