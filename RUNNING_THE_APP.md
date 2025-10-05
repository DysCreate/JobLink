# Running the Job Platform Application

## Prerequisites
✅ Java 17+ installed
✅ Maven 3.6+ installed  
✅ Node.js 16+ and npm installed
✅ MySQL 8.0+ installed and running
✅ Database created: `job_platform_db`
✅ Database credentials configured in `backend/src/main/resources/hibernate.cfg.xml`

---

## 🚀 Quick Start

### **Method 1: Using Batch Scripts (Easiest - Windows)**

1. **Start Backend:**
   ```bash
   # Double-click or run:
   start-backend.bat
   ```
   Server will start on: http://localhost:7070

2. **Start Frontend (in a new terminal):**
   ```bash
   # Double-click or run:
   start-frontend.bat
   ```
   Frontend will open on: http://localhost:3000

---

## 🔧 Method 2: Manual Commands

### **Backend Server**

**Option A: Using PowerShell**
```powershell
cd backend
mvn exec:java
```

**Option B: Using Command Prompt (cmd.exe)**
```cmd
cd backend
mvn exec:java
```

**Option C: With explicit main class (if needed)**
```powershell
cd backend
mvn exec:java "-Dexec.mainClass=com.jobplatform.App"
```

The backend server will start on **http://localhost:7070**

### **Frontend Application**

```bash
cd frontend
npm install  # First time only
npm start
```

The frontend will open automatically on **http://localhost:3000**

---

## 🐛 Troubleshooting

### Issue: "Unknown lifecycle phase .mainClass=com.jobplatform.App"

**Problem:** PowerShell interprets `-Dexec.mainClass=com.jobplatform.App` as separate arguments.

**Solutions:**
1. Add quotes around the parameter:
   ```powershell
   mvn exec:java "-Dexec.mainClass=com.jobplatform.App"
   ```

2. OR use the exec-maven-plugin configuration (already added to pom.xml):
   ```powershell
   mvn exec:java
   ```

3. OR use Command Prompt instead of PowerShell:
   ```cmd
   mvn exec:java -Dexec.mainClass="com.jobplatform.App"
   ```

### Issue: "Goal requires a project to execute but there is no POM"

**Problem:** You're not in the `backend` directory.

**Solution:** Navigate to the backend directory first:
```bash
cd backend
mvn exec:java
```

### Issue: Database Connection Failed

**Problem:** MySQL credentials not configured or database not created.

**Solution:**
1. Check MySQL is running:
   ```bash
   mysql --version
   ```

2. Create database:
   ```sql
   CREATE DATABASE job_platform_db;
   ```

3. Update credentials in `backend/src/main/resources/hibernate.cfg.xml`:
   ```xml
   <property name="hibernate.connection.username">your_username</property>
   <property name="hibernate.connection.password">your_password</property>
   ```

### Issue: Port 7070 Already in Use

**Problem:** Another application is using port 7070.

**Solution:** Change the port in `backend/src/main/java/com/jobplatform/App.java`:
```java
}).start(7070);  // Change to any available port, e.g., 8080
```

Don't forget to update the frontend API URL in `frontend/src/services/api.js`:
```javascript
const API_URL = 'http://localhost:7070/api';  // Update port here too
```

### Issue: Frontend Cannot Connect to Backend

**Problem:** CORS error or backend not running.

**Solutions:**
1. Ensure backend is running on port 7070
2. Check browser console for errors
3. Verify CORS is enabled in `App.java` (it is by default)
4. Make sure the API_URL in `frontend/src/services/api.js` is correct

---

## 📝 Testing the Application

### 1. Check Backend Health
```bash
curl http://localhost:7070/api/health
# Should return: OK
```

### 2. Register a User
```bash
curl -X POST http://localhost:7070/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Test Employer",
    "email": "employer@test.com",
    "password": "password123",
    "role": "EMPLOYER"
  }'
```

### 3. Login
```bash
curl -X POST http://localhost:7070/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "employer@test.com",
    "password": "password123"
  }'
```

### 4. Access Frontend
Open browser: http://localhost:3000

---

## 🎯 Development Workflow

### Start Development Servers:

**Terminal 1 - Backend:**
```bash
cd backend
mvn exec:java
```
Leave this running...

**Terminal 2 - Frontend:**
```bash
cd frontend
npm start
```
Leave this running...

**Browser:**
Navigate to http://localhost:3000

### Stop Servers:
- Press `Ctrl+C` in each terminal

---

## 📦 Building for Production

### Backend JAR:
```bash
cd backend
mvn clean package
```
JAR file: `backend/target/job-platform-backend-1.0-SNAPSHOT.jar`

### Run Production JAR:
```bash
java -jar backend/target/job-platform-backend-1.0-SNAPSHOT.jar
```

### Frontend Build:
```bash
cd frontend
npm run build
```
Production files: `frontend/build/`

---

## 🔍 Useful Commands

### Check if Backend is Running:
```bash
curl http://localhost:7070/api/health
```

### View Backend Logs:
Check the terminal where you ran `mvn exec:java`

### Rebuild Backend:
```bash
cd backend
mvn clean install
```

### Reinstall Frontend Dependencies:
```bash
cd frontend
rm -rf node_modules
npm install
```

---

## 📚 Additional Resources

- **API Documentation:** See `API_TESTING.md`
- **Testing Checklist:** See `CHECKLIST.md`
- **Deployment Guide:** See `DEPLOYMENT.md`
- **Project Summary:** See `README.md`

---

## ✅ Success Indicators

Backend is running successfully when you see:
```
Server started on http://localhost:7070
```

Frontend is running successfully when you see:
```
webpack compiled successfully
```
And your browser opens to http://localhost:3000

---

## 🆘 Still Having Issues?

1. Check all prerequisites are installed and configured
2. Verify MySQL is running: `mysql --version`
3. Ensure ports 7070 and 3000 are not in use
4. Review error messages in terminal
5. Check `BUILD_FIX_SUMMARY.md` for build-related issues

**Common First-Time Setup Steps:**
```bash
# 1. Create database
mysql -u root -p
CREATE DATABASE job_platform_db;
EXIT;

# 2. Configure credentials
# Edit: backend/src/main/resources/hibernate.cfg.xml

# 3. Build backend
cd backend
mvn clean install

# 4. Install frontend dependencies
cd ../frontend
npm install

# 5. Start backend (in one terminal)
cd ../backend
mvn exec:java

# 6. Start frontend (in another terminal)
cd ../frontend
npm start
```
