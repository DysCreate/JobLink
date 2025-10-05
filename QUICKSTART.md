# Quick Start Guide

## Prerequisites Check

Before starting, ensure you have:
- [ ] Java 17 or higher installed (`java -version`)
- [ ] Maven 3.6+ installed (`mvn -version`)
- [ ] MySQL 8.0+ running
- [ ] Node.js 16+ and npm installed (`node -version`)

## Step-by-Step Setup

### 1. Database Setup (5 minutes)

```sql
-- Start MySQL and run:
CREATE DATABASE job_platform_db;
```

Update credentials in `backend/src/main/resources/hibernate.cfg.xml`:
```xml
<property name="hibernate.connection.username">root</property>
<property name="hibernate.connection.password">your_password</property>
```

### 2. Backend Setup (3 minutes)

```bash
cd backend
mvn clean install
mvn exec:java -Dexec.mainClass="com.jobplatform.App"
```

You should see: "Server started on http://localhost:7070"

### 3. Frontend Setup (3 minutes)

Open a new terminal:

```bash
cd frontend
npm install
npm start
```

Browser will open at `http://localhost:3000`

## Testing the Application

### Create an Employer Account
1. Click "Register"
2. Fill in details, select "Employer"
3. Submit and you'll be redirected to dashboard
4. Click "Post New Job"
5. Fill in job details and submit

### Create an Employee Account
1. Open incognito/private window or logout
2. Click "Register"
3. Fill in details, select "Employee"
4. Submit and you'll be redirected to dashboard
5. Click "Browse Available Jobs"
6. View a job and click "Apply Now"

## Verify Everything Works

- [ ] Backend running on http://localhost:7070
- [ ] Frontend running on http://localhost:3000
- [ ] Can register employer
- [ ] Can post job as employer
- [ ] Can register employee
- [ ] Can view and apply for jobs as employee
- [ ] Dashboard shows correct information for each role

## Common Issues

### "Port 7070 already in use"
Change port in `backend/src/main/java/com/jobplatform/App.java`:
```java
.start(7071);  // Change to different port
```

### "Database connection failed"
- Verify MySQL is running
- Check username/password in hibernate.cfg.xml
- Ensure database `job_platform_db` exists

### "npm install fails"
Try:
```bash
rm -rf node_modules package-lock.json
npm install
```

### "Cannot connect to backend from frontend"
- Verify backend is running on port 7070
- Check browser console for errors
- Ensure CORS is enabled in Javalin

## What's Next?

Now you have a fully functional job platform! You can:
- Customize the styling
- Add more features (job search, filters, etc.)
- Deploy to production
- Add email notifications
- Implement chat between employer and employee

## Need Help?

Check the main README.md for detailed documentation and API reference.
