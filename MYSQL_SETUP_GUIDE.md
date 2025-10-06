# 🗄️ MySQL Database Setup & Connection Guide

## 📋 What is `schema.sql`?

### Purpose:
`schema.sql` is a **reference file** that contains the complete database structure for your application. It defines:
- All tables (users, jobs, applications)
- Columns and data types
- Relationships (foreign keys)
- Indexes for performance
- Constraints (unique keys, etc.)

### ⚠️ Important: You DON'T Need to Run It Manually!

**Hibernate handles database creation automatically** with this setting in `hibernate.cfg.xml`:
```xml
<property name="hibernate.hbm2ddl.auto">update</property>
```

This means:
- ✅ Hibernate creates tables automatically from your Java entity classes
- ✅ Tables are created when you first start the backend
- ✅ Schema updates automatically when you modify entity classes
- ✅ Existing data is preserved

### When to Use `schema.sql`:
1. **Documentation** - To understand the database structure
2. **Manual setup** - If you want to create tables manually
3. **Troubleshooting** - To verify table structures
4. **Fresh install** - To reset the database (drop and recreate)

---

## 🔍 Check if MySQL is Running

### Method 1: Using PowerShell
```powershell
# Check if MySQL service is running
Get-Service -Name MySQL* | Select-Object Name, Status, DisplayName
```

**Expected output:**
```
Name     Status  DisplayName
----     ------  -----------
MySQL    Running MySQL
```

### Method 2: Using Command Line
```powershell
# Check MySQL version (if this works, MySQL is installed and accessible)
mysql --version
```

**Expected output:**
```
mysql  Ver 8.0.x for Win64 on x86_64
```

### Method 3: Try to Connect
```powershell
# Connect to MySQL
mysql -u root -p
```
Enter your password when prompted. If successful, you'll see:
```
Welcome to the MySQL monitor...
mysql>
```

### Method 4: Check if Port 3306 is Open
```powershell
# Check if MySQL is listening on port 3306
netstat -ano | findstr :3306
```

**Expected output:**
```
TCP    0.0.0.0:3306    0.0.0.0:0    LISTENING    <PID>
```

---

## 🔌 Verify MySQL Connection to Backend

### Step 1: Check Your Credentials

Open `backend/src/main/resources/hibernate.cfg.xml` and verify:

```xml
<!-- Current configuration -->
<property name="hibernate.connection.username">root</property>
<property name="hibernate.connection.password">root</property>
```

**✏️ Update these if your MySQL credentials are different!**

### Step 2: Verify Database Exists

```sql
-- Connect to MySQL
mysql -u root -p

-- List all databases
SHOW DATABASES;

-- You should see 'job_platform_db' in the list
-- If not, create it:
CREATE DATABASE job_platform_db;
```

### Step 3: Test Connection Manually

```powershell
# Try to connect to the specific database
mysql -u root -p job_platform_db
```

If successful:
```
mysql> SHOW TABLES;
```

If tables exist, you'll see:
```
+----------------------------+
| Tables_in_job_platform_db  |
+----------------------------+
| applications               |
| jobs                       |
| users                      |
+----------------------------+
```

**If no tables exist, that's OK!** Hibernate will create them when you first start the backend.

---

## 🚀 Complete Setup Procedure

### 1. Install MySQL (if not installed)
Download from: https://dev.mysql.com/downloads/mysql/

During installation:
- Set root password (remember it!)
- Enable "MySQL Server" to start automatically

### 2. Start MySQL Service

**Option A: Using Services**
1. Press `Win + R`
2. Type `services.msc`
3. Find "MySQL" or "MySQL80"
4. Right-click → Start

**Option B: Using Command Line (as Administrator)**
```cmd
net start MySQL
```

### 3. Create the Database

```sql
-- Connect to MySQL
mysql -u root -p

-- Create database
CREATE DATABASE job_platform_db;

-- Verify it was created
SHOW DATABASES;

-- Exit
EXIT;
```

### 4. Update Backend Configuration

Edit `backend/src/main/resources/hibernate.cfg.xml`:

```xml
<!-- Update with YOUR credentials -->
<property name="hibernate.connection.username">root</property>
<property name="hibernate.connection.password">YOUR_MYSQL_PASSWORD</property>
```

### 5. Start the Backend

```powershell
cd backend
mvn exec:java
```

Watch the logs for:
```
[INFO] HHH10001501: Connection obtained from JdbcConnectionAccess
[INFO] Hibernate: create table users ...
[INFO] Hibernate: create table jobs ...
[INFO] Hibernate: create table applications ...
```

This means Hibernate successfully connected and created the tables!

---

## ✅ Verify Everything is Working

### Test 1: Backend Logs
When you start the backend, you should see:

```
INFO: HHH10001005: Loaded JDBC driver class: com.mysql.cj.jdbc.Driver
INFO: HHH10001012: Connecting with JDBC URL [jdbc:mysql://localhost:3306/job_platform_db?...]
INFO: HHH10001001: Connection properties: {user=root, password=****}
INFO: HHH10001115: Connection pool size: 10 (min=1)
```

✅ If you see these, MySQL connection is successful!

### Test 2: Check Tables in MySQL

```sql
mysql -u root -p
USE job_platform_db;
SHOW TABLES;
```

Expected output:
```
+----------------------------+
| Tables_in_job_platform_db  |
+----------------------------+
| applications               |
| jobs                       |
| users                      |
+----------------------------+
```

### Test 3: Test Backend API

```powershell
# Health check
curl http://localhost:7070/api/health
# Expected: OK

# Try to register a user
curl -X POST http://localhost:7070/api/auth/register -H "Content-Type: application/json" -d '{\"name\":\"Test User\",\"email\":\"test@test.com\",\"password\":\"password123\",\"role\":\"EMPLOYER\"}'
```

If registration works, the database connection is perfect!

### Test 4: Verify Data Was Saved

```sql
mysql -u root -p
USE job_platform_db;
SELECT * FROM users;
```

You should see the test user you just created!

---

## 🐛 Common Issues & Solutions

### Issue 1: "Access denied for user 'root'@'localhost'"

**Problem:** Wrong MySQL password

**Solution:**
1. Find your actual MySQL password
2. Update `hibernate.cfg.xml`:
   ```xml
   <property name="hibernate.connection.password">YOUR_ACTUAL_PASSWORD</property>
   ```

### Issue 2: "Unknown database 'job_platform_db'"

**Problem:** Database doesn't exist

**Solution:**
```sql
mysql -u root -p
CREATE DATABASE job_platform_db;
EXIT;
```

### Issue 3: "Cannot connect to database"

**Problem:** MySQL service is not running

**Solution:**
```powershell
# Check status
Get-Service -Name MySQL*

# Start service (as Administrator)
net start MySQL
```

### Issue 4: "Communications link failure"

**Problem:** MySQL is not listening on port 3306

**Solution:**
```powershell
# Check if MySQL is on port 3306
netstat -ano | findstr :3306

# If not, check MySQL configuration
# File: C:\ProgramData\MySQL\MySQL Server X.X\my.ini
# Look for: port=3306
```

### Issue 5: Hibernate creates tables but with wrong structure

**Problem:** Entity classes don't match `schema.sql`

**Solution:**
```sql
-- Drop and recreate database (WARNING: Deletes all data!)
DROP DATABASE job_platform_db;
CREATE DATABASE job_platform_db;
```

Then restart the backend - Hibernate will recreate tables correctly.

---

## 🔧 MySQL Configuration File

Your MySQL password is stored in:
```
backend/src/main/resources/hibernate.cfg.xml
```

**Current configuration:**
```xml
<property name="hibernate.connection.username">root</property>
<property name="hibernate.connection.password">root</property>
```

**⚠️ For Production:** 
- Never commit real passwords to Git!
- Use environment variables instead:
  ```java
  String password = System.getenv("MYSQL_PASSWORD");
  ```

---

## 📊 Understanding hibernate.hbm2ddl.auto

In `hibernate.cfg.xml`:
```xml
<property name="hibernate.hbm2ddl.auto">update</property>
```

Options:
- **`update`** ✅ (Current) - Creates/updates tables, keeps data
- **`create`** - Drops and recreates tables on every startup (loses data!)
- **`create-drop`** - Creates on startup, drops on shutdown (for testing)
- **`validate`** - Only validates schema, doesn't change anything
- **`none`** - No automatic schema management

**Recommendation:** Keep it as `update` for development.

---

## 🎯 Quick Checklist

Before starting the backend, verify:

- [ ] MySQL service is running
  ```powershell
  Get-Service -Name MySQL*
  ```

- [ ] Database exists
  ```sql
  SHOW DATABASES;
  ```

- [ ] Credentials are correct in `hibernate.cfg.xml`

- [ ] Can connect manually
  ```powershell
  mysql -u root -p job_platform_db
  ```

- [ ] Port 3306 is open
  ```powershell
  netstat -ano | findstr :3306
  ```

If all checks pass ✅, start the backend:
```powershell
cd backend
mvn exec:java
```

---

## 🔄 Reset Database (If Needed)

If you want to start fresh:

```sql
-- Connect to MySQL
mysql -u root -p

-- Drop existing database (WARNING: Deletes ALL data!)
DROP DATABASE IF EXISTS job_platform_db;

-- Create new database
CREATE DATABASE job_platform_db;

-- Exit
EXIT;
```

Then restart the backend - Hibernate will create fresh tables.

---

## 🎓 Understanding the Flow

1. **You start the backend** (`mvn exec:java`)
2. **Hibernate reads** `hibernate.cfg.xml`
3. **Hibernate connects** to MySQL using your credentials
4. **Hibernate checks** if database and tables exist
5. **Hibernate creates/updates** tables based on entity classes
6. **Backend is ready** to handle API requests
7. **Data is saved** to MySQL when you use the API

**schema.sql is just documentation** - Hibernate does the actual work! 🎉

---

## 📚 Useful MySQL Commands

```sql
-- Show all databases
SHOW DATABASES;

-- Use a specific database
USE job_platform_db;

-- Show all tables
SHOW TABLES;

-- Show table structure
DESCRIBE users;
DESCRIBE jobs;
DESCRIBE applications;

-- View data
SELECT * FROM users;
SELECT * FROM jobs;
SELECT * FROM applications;

-- Count records
SELECT COUNT(*) FROM users;

-- Delete all data (keep tables)
TRUNCATE TABLE applications;
TRUNCATE TABLE jobs;
TRUNCATE TABLE users;

-- Drop entire database
DROP DATABASE job_platform_db;
```

---

## ✅ Success Indicators

Your MySQL connection is working when you see:

**In backend logs:**
```
INFO: HHH10001012: Connecting with JDBC URL [jdbc:mysql://localhost:3306/job_platform_db...]
INFO: HHH10001115: Connection pool size: 10 (min=1)
Server started on http://localhost:7070
```

**In MySQL:**
```sql
mysql> USE job_platform_db;
mysql> SHOW TABLES;
+----------------------------+
| Tables_in_job_platform_db  |
+----------------------------+
| applications               |
| jobs                       |
| users                      |
+----------------------------+
```

**In API:**
```bash
curl http://localhost:7070/api/health
# Response: OK
```

Everything working? You're all set! 🎉
