# 🔧 Troubleshooting Guide - Port 7070 Already in Use

## Problem
When starting the backend server, you get this error:
```
Port already in use. Make sure no other process is using port 7070 and try again.
```

This means an old instance of the backend server is still running.

---

## ✅ Quick Fix Solutions

### **Solution 1: Use the Restart Script (Easiest)**
Double-click or run:
```bash
restart-backend.bat
```
This will automatically:
1. Kill any process using port 7070
2. Start a new backend server in a new window

### **Solution 2: Use the Stop Script First**
```bash
stop-backend.bat          # Stops the old server
start-backend.bat         # Starts a new server
```

### **Solution 3: Manual PowerShell Commands**

**Step 1: Find the process using port 7070**
```powershell
netstat -ano | findstr :7070
```
Output example:
```
TCP    0.0.0.0:7070    0.0.0.0:0    LISTENING    9684
                                                  ^^^^
                                              Process ID
```

**Step 2: Kill the process**
```powershell
# Replace 9684 with the actual PID from Step 1
Stop-Process -Id 9684 -Force
```
Or using taskkill:
```cmd
taskkill /F /PID 9684
```

**Step 3: Start the server**
```powershell
cd backend
mvn exec:java
```

---

## 🔍 Why This Happens

Common reasons:
1. **Previous server didn't shut down cleanly** - You pressed Ctrl+C but the process kept running
2. **Multiple terminal windows** - You started the server in multiple terminals
3. **IDE running the server** - Your IDE (Eclipse, IntelliJ) might be running it
4. **Background process** - The server was started in the background and you forgot

---

## 🛑 How to Properly Stop the Server

### If running in a terminal:
1. Press `Ctrl+C` in the terminal
2. Wait for the shutdown message
3. If it doesn't stop, close the terminal window
4. Run `stop-backend.bat` to clean up

### If running as a background process:
```powershell
# Find it
netstat -ano | findstr :7070

# Kill it
Stop-Process -Id <PID> -Force
```

---

## 🔍 Checking if Backend is Running

### Method 1: Check port 7070
```powershell
netstat -ano | findstr :7070
```
- **If you see output** → Server is running (or port is blocked)
- **If you see nothing** → Port is free

### Method 2: Test the health endpoint
```powershell
curl http://localhost:7070/api/health
```
- **If you get "OK"** → Server is running correctly
- **If you get connection error** → Server is not running

### Method 3: Check running Java processes
```powershell
Get-Process -Name java | Select-Object Id, ProcessName, StartTime
```

---

## 🚀 Best Practices

### 1. **Always Use One Terminal Per Server**
- Backend: Terminal 1
- Frontend: Terminal 2
- Don't start multiple instances

### 2. **Use the Batch Scripts**
- `restart-backend.bat` - Handles everything automatically
- `start-backend.bat` - Starts the server
- `stop-backend.bat` - Stops the server cleanly

### 3. **Check Before Starting**
Before starting the backend, always check:
```powershell
netstat -ano | findstr :7070
```
If you see output, run `stop-backend.bat` first.

### 4. **Properly Stop the Server**
- Don't just close the terminal window
- Press `Ctrl+C` and wait for shutdown
- Or use `stop-backend.bat`

---

## 🔧 Alternative Solutions

### Change the Backend Port
If you need to run multiple instances or can't free port 7070:

**1. Edit `backend/src/main/java/com/jobplatform/App.java`:**
```java
}).start(7070);  // Change to 8080 or any free port
```

**2. Update frontend API URL in `frontend/src/services/api.js`:**
```javascript
const API_URL = 'http://localhost:7070/api';  // Update to new port
```

**3. Rebuild and restart:**
```bash
cd backend
mvn clean install
mvn exec:java
```

---

## 📋 Complete Restart Procedure

If everything is stuck, here's the nuclear option:

```powershell
# 1. Kill all Java processes (WARNING: This kills ALL Java apps)
Get-Process -Name java | Stop-Process -Force

# 2. Verify port is free
netstat -ano | findstr :7070
# Should return nothing

# 3. Start backend
cd backend
mvn exec:java

# 4. Test it's running
curl http://localhost:7070/api/health
# Should return: OK
```

---

## 🆘 Still Not Working?

### Check these:
1. **Is MySQL running?**
   ```sql
   mysql --version
   ```

2. **Are credentials correct?**
   Check `backend/src/main/resources/hibernate.cfg.xml`

3. **Is the database created?**
   ```sql
   CREATE DATABASE job_platform_db;
   ```

4. **Check for build errors:**
   ```bash
   cd backend
   mvn clean compile
   ```

5. **Check Java version:**
   ```bash
   java -version
   # Should be Java 17 or higher
   ```

---

## 📝 Quick Reference Commands

```powershell
# Find what's using port 7070
netstat -ano | findstr :7070

# Kill a specific process
Stop-Process -Id <PID> -Force

# Kill all Java processes
Get-Process -Name java | Stop-Process -Force

# Check if server is running
curl http://localhost:7070/api/health

# Start backend
cd backend
mvn exec:java

# Start with explicit class (if needed)
mvn exec:java "-Dexec.mainClass=com.jobplatform.App"
```

---

## ✅ Verification Steps

After starting the backend, verify it's working:

1. **Check the terminal** - Should see:
   ```
   Server started on http://localhost:7070
   ```

2. **Test health endpoint:**
   ```bash
   curl http://localhost:7070/api/health
   # Expected: OK
   ```

3. **Test in browser:**
   - Open: http://localhost:7070/api/health
   - Should show: OK

4. **Check port:**
   ```bash
   netstat -ano | findstr :7070
   # Should show LISTENING
   ```

---

## 🎯 Summary

**The most common fix:**
```bash
restart-backend.bat
```

**If that doesn't work:**
1. Run `stop-backend.bat`
2. Wait 5 seconds
3. Run `start-backend.bat`

**If still stuck:**
```powershell
Get-Process -Name java | Stop-Process -Force
cd backend
mvn exec:java
```

Your backend should now be running on http://localhost:7070! 🎉
