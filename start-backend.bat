@echo off
echo ===================================
echo Job Platform - Backend Server
echo ===================================
echo.
echo Starting backend server on port 7070...
echo.
cd backend
call mvn exec:java
pause
