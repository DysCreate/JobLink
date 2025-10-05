# Job Posting Platform - Visual Architecture

## 🏗️ System Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                         USER BROWSER                         │
│                    http://localhost:3000                     │
└─────────────────────┬───────────────────────────────────────┘
                      │
                      │ HTTP/HTTPS
                      │
┌─────────────────────▼───────────────────────────────────────┐
│                     REACT FRONTEND                           │
│  ┌─────────────┐  ┌──────────────┐  ┌──────────────┐      │
│  │   Pages     │  │  Components  │  │   Services   │      │
│  │             │  │              │  │              │      │
│  │ - Home      │  │ - Navbar     │  │ - API Client │      │
│  │ - Login     │  │ - Protected  │  │ - Axios      │      │
│  │ - Register  │  │   Route      │  │ - Auth       │      │
│  │ - Jobs      │  │              │  │   Context    │      │
│  │ - Dashboard │  │              │  │              │      │
│  └─────────────┘  └──────────────┘  └──────────────┘      │
└─────────────────────┬───────────────────────────────────────┘
                      │
                      │ REST API Calls
                      │ (JSON + JWT Token)
                      │
┌─────────────────────▼───────────────────────────────────────┐
│                    JAVALIN BACKEND                           │
│                   http://localhost:7070                      │
│                                                              │
│  ┌────────────────────────────────────────────────────┐    │
│  │              App.java (Main Entry)                  │    │
│  │         - CORS Configuration                        │    │
│  │         - JWT Access Manager                        │    │
│  │         - Route Definitions                         │    │
│  └─────────────────┬──────────────────────────────────┘    │
│                    │                                         │
│  ┌─────────────────▼──────────────────────────────────┐    │
│  │              Controllers                            │    │
│  │  ┌──────────────────┐  ┌──────────────────────┐  │    │
│  │  │ AuthController   │  │  JobController       │  │    │
│  │  │ - register()     │  │  - createJob()       │  │    │
│  │  │ - login()        │  │  - getAllJobs()      │  │    │
│  │  └──────────────────┘  │  - getJobById()      │  │    │
│  │                        │  - assignJob()       │  │    │
│  │                        │  - getUserJobs()     │  │    │
│  │                        └──────────────────────┘  │    │
│  └─────────────────┬──────────────────────────────────┘    │
│                    │                                         │
│  ┌─────────────────▼──────────────────────────────────┐    │
│  │              DAO Layer (Data Access)                │    │
│  │  ┌─────────────┐  ┌─────────────┐  ┌──────────┐  │    │
│  │  │  UserDAO    │  │   JobDAO    │  │  AppDAO  │  │    │
│  │  │  - save()   │  │  - save()   │  │ - save() │  │    │
│  │  │  - findById │  │  - findAll  │  │ - find   │  │    │
│  │  │  - findBy   │  │  - findBy   │  │   By...  │  │    │
│  │  │    Email    │  │   Employer  │  │          │  │    │
│  │  └─────────────┘  └─────────────┘  └──────────┘  │    │
│  └─────────────────┬──────────────────────────────────┘    │
│                    │                                         │
│  ┌─────────────────▼──────────────────────────────────┐    │
│  │            Hibernate ORM                            │    │
│  │    - Session Management                             │    │
│  │    - Transaction Handling                           │    │
│  │    - Entity Mapping                                 │    │
│  └─────────────────┬──────────────────────────────────┘    │
└────────────────────┼─────────────────────────────────────────┘
                     │
                     │ JDBC
                     │
┌────────────────────▼─────────────────────────────────────────┐
│                      MySQL DATABASE                           │
│                    localhost:3306                             │
│                                                               │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐      │
│  │    users     │  │     jobs     │  │ applications │      │
│  │──────────────│  │──────────────│  │──────────────│      │
│  │ id (PK)      │  │ id (PK)      │  │ id (PK)      │      │
│  │ name         │  │ title        │  │ job_id (FK)  │      │
│  │ email        │  │ description  │  │ employee_id  │      │
│  │ password     │  │ pay          │  │  (FK)        │      │
│  │ role         │  │ location     │  │ status       │      │
│  │ created_at   │  │ category     │  │ applied_at   │      │
│  │              │  │ employer_id  │  │              │      │
│  │              │  │  (FK)        │  │              │      │
│  │              │  │ status       │  │              │      │
│  │              │  │ created_at   │  │              │      │
│  └──────────────┘  └──────────────┘  └──────────────┘      │
│         │                  │                  │              │
│         └──────────────────┴──────────────────┘              │
│                    Relationships:                            │
│         users(employer) ←─ 1:N ─→ jobs                      │
│         users(employee) ←─ 1:N ─→ applications              │
│         jobs ←─ 1:N ─→ applications                         │
└───────────────────────────────────────────────────────────────┘
```

## 🔄 Request Flow Diagrams

### User Registration Flow

```
┌──────┐     POST /api/auth/register      ┌──────────────┐
│Client│────────────────────────────────▶│AuthController│
└──────┘       {name, email,              └──────┬───────┘
               password, role}                    │
                                                  │ 1. Validate input
                                                  │
                                          ┌───────▼────┐
                                          │   UserDAO  │
                                          └───────┬────┘
                                                  │ 2. Check if exists
                                                  │ 3. Hash password
                                                  │ 4. Save to DB
                                          ┌───────▼─────┐
                                          │   Database  │
                                          └───────┬─────┘
                                                  │ 5. Return user
                                          ┌───────▼────┐
                                          │  JWTUtil   │
                                          └───────┬────┘
                                                  │ 6. Generate token
┌──────┐     {token, userId,             ┌───────▼────────┐
│Client│◀────name, email, role}──────────│AuthController  │
└──────┘     201 Created                 └────────────────┘
```

### Create Job Flow (Employer Only)

```
┌──────┐     POST /api/jobs              ┌──────────────┐
│Client│────────────────────────────────▶│JobController │
└──────┘   Authorization: Bearer token   └──────┬───────┘
           {title, description,                  │
            pay, location}                       │ 1. Extract token
                                                 │ 2. Verify JWT
                                          ┌──────▼─────┐
                                          │ JWTUtil    │
                                          └──────┬─────┘
                                                 │ 3. Get userId & role
                                          ┌──────▼──────┐
                                          │JobController│
                                          └──────┬──────┘
                                                 │ 4. Check role = EMPLOYER
                                                 │ 5. Validate input
                                          ┌──────▼─────┐
                                          │  UserDAO   │
                                          └──────┬─────┘
                                                 │ 6. Get employer
                                          ┌──────▼─────┐
                                          │  JobDAO    │
                                          └──────┬─────┘
                                                 │ 7. Create job
                                                 │ 8. Save to DB
                                          ┌──────▼──────┐
                                          │  Database   │
                                          └──────┬──────┘
                                                 │ 9. Return job
┌──────┐     {id, title, pay...}         ┌──────▼──────┐
│Client│◀────201 Created──────────────────│JobController│
└──────┘                                  └─────────────┘
```

### Apply for Job Flow (Employee Only)

```
┌──────┐     PUT /api/jobs/{id}/assign   ┌──────────────┐
│Client│────────────────────────────────▶│JobController │
└──────┘   Authorization: Bearer token   └──────┬───────┘
                                                 │ 1. Extract token
                                                 │ 2. Verify JWT
                                          ┌──────▼─────┐
                                          │ JWTUtil    │
                                          └──────┬─────┘
                                                 │ 3. Get userId & role
                                          ┌──────▼──────┐
                                          │JobController│
                                          └──────┬──────┘
                                                 │ 4. Check role = EMPLOYEE
                                          ┌──────▼─────┐
                                          │  JobDAO    │
                                          └──────┬─────┘
                                                 │ 5. Get job
                                                 │ 6. Check status = OPEN
                                          ┌──────▼──────┐
                                          │ApplicationDAO
                                          └──────┬──────┘
                                                 │ 7. Check not already applied
                                                 │ 8. Create application
                                                 │ 9. Update job status
                                          ┌──────▼──────┐
                                          │  Database   │
                                          └──────┬──────┘
                                                 │ 10. Return updated job
┌──────┐     {job with status ASSIGNED}  ┌──────▼──────┐
│Client│◀────200 OK───────────────────────│JobController│
└──────┘                                  └─────────────┘
```

## 🎭 User Role Flows

### Employer Journey

```
┌─────────────┐
│   REGISTER  │ → Role: EMPLOYER
│   AS        │
│  EMPLOYER   │
└──────┬──────┘
       │
       ▼
┌──────────────┐
│    LOGIN     │ → Get JWT token
└──────┬───────┘
       │
       ▼
┌──────────────┐
│  EMPLOYER    │
│  DASHBOARD   │
└──────┬───────┘
       │
       ├─────▶ POST NEW JOB
       │       ├─ Title
       │       ├─ Description
       │       ├─ Pay
       │       ├─ Location
       │       └─ Category
       │
       └─────▶ VIEW MY JOBS
               ├─ See all posted jobs
               ├─ Check status (OPEN/ASSIGNED)
               └─ View applications
```

### Employee Journey

```
┌─────────────┐
│   REGISTER  │ → Role: EMPLOYEE
│   AS        │
│  EMPLOYEE   │
└──────┬──────┘
       │
       ▼
┌──────────────┐
│    LOGIN     │ → Get JWT token
└──────┬───────┘
       │
       ▼
┌──────────────┐
│  EMPLOYEE    │
│  DASHBOARD   │
└──────┬───────┘
       │
       ├─────▶ BROWSE JOBS
       │       ├─ View all available jobs
       │       ├─ Filter by status
       │       └─ See job details
       │
       ├─────▶ APPLY FOR JOB
       │       ├─ Click "Apply Now"
       │       └─ Job marked as ASSIGNED
       │
       └─────▶ VIEW MY APPLICATIONS
               └─ See applied jobs
```

## 🔐 Security Architecture

```
┌─────────────────────────────────────────────────────────┐
│                    Security Layers                       │
├─────────────────────────────────────────────────────────┤
│                                                          │
│  1. ┌──────────────────────────────────────────────┐  │
│     │  Frontend - Authentication Check              │  │
│     │  - ProtectedRoute component                   │  │
│     │  - JWT token in localStorage                  │  │
│     │  - Redirect to login if not authenticated     │  │
│     └──────────────────────────────────────────────┘  │
│                        │                                │
│                        ▼                                │
│  2. ┌──────────────────────────────────────────────┐  │
│     │  API Layer - Token Validation                 │  │
│     │  - Extract token from Authorization header    │  │
│     │  - Verify JWT signature                       │  │
│     │  - Check token expiration                     │  │
│     │  - Extract userId and role                    │  │
│     └──────────────────────────────────────────────┘  │
│                        │                                │
│                        ▼                                │
│  3. ┌──────────────────────────────────────────────┐  │
│     │  Controller - Role Authorization              │  │
│     │  - Check user role matches endpoint           │  │
│     │  - EMPLOYER: can create jobs                  │  │
│     │  - EMPLOYEE: can apply for jobs               │  │
│     └──────────────────────────────────────────────┘  │
│                        │                                │
│                        ▼                                │
│  4. ┌──────────────────────────────────────────────┐  │
│     │  Database - Secure Storage                    │  │
│     │  - Passwords hashed with BCrypt               │  │
│     │  - Foreign key constraints                    │  │
│     │  - Unique constraints on email                │  │
│     └──────────────────────────────────────────────┘  │
│                                                          │
└─────────────────────────────────────────────────────────┘
```

## 📊 Data Model Relationships

```
┌──────────────────┐
│      User        │
│   (Employer)     │
│──────────────────│
│ id: 1            │
│ name: "John"     │
│ role: EMPLOYER   │
└────────┬─────────┘
         │ 1
         │
         │ N (postedJobs)
         │
┌────────▼─────────┐     N      ┌──────────────────┐
│       Job        │◀────────────│   Application    │
│──────────────────│             │──────────────────│
│ id: 1            │             │ id: 1            │
│ title: "Dev Job" │             │ job_id: 1        │
│ employer_id: 1   │             │ employee_id: 2   │
│ status: ASSIGNED │             │ status: ACCEPTED │
└──────────────────┘             └────────┬─────────┘
                                          │ N
                                          │
                                          │ 1 (employee)
                                          │
                             ┌────────────▼─────┐
                             │      User        │
                             │   (Employee)     │
                             │──────────────────│
                             │ id: 2            │
                             │ name: "Jane"     │
                             │ role: EMPLOYEE   │
                             └──────────────────┘

Legend:
1 = One-to-One or One side of relationship
N = Many side of relationship
◀─ = Foreign key relationship
```

## 🗂️ Project File Tree

```
job-platform/
│
├── 📄 README.md                    Main documentation
├── 📄 QUICKSTART.md               Quick setup guide
├── 📄 PROJECT_SUMMARY.md          Project overview
├── 📄 CHECKLIST.md                Testing checklist
├── 📄 API_TESTING.md              API testing guide
├── 📄 DEPLOYMENT.md               Deployment guide
├── 📄 DOCUMENTATION_INDEX.md      This file
├── 📄 .gitignore                  Git ignore rules
├── 🔧 start-backend.bat           Windows backend starter
├── 🔧 start-frontend.bat          Windows frontend starter
│
├── 📁 backend/                    Java backend
│   ├── 📄 pom.xml                Maven dependencies
│   ├── 📄 README.md              Backend docs
│   │
│   └── src/main/
│       ├── java/com/jobplatform/
│       │   ├── 📁 controller/    REST controllers
│       │   │   ├── AuthController.java
│       │   │   └── JobController.java
│       │   │
│       │   ├── 📁 dao/           Data Access Layer
│       │   │   ├── UserDAO.java
│       │   │   ├── UserDAOImpl.java
│       │   │   ├── JobDAO.java
│       │   │   ├── JobDAOImpl.java
│       │   │   ├── ApplicationDAO.java
│       │   │   └── ApplicationDAOImpl.java
│       │   │
│       │   ├── 📁 dto/           Data Transfer Objects
│       │   │   ├── LoginRequest.java
│       │   │   ├── RegisterRequest.java
│       │   │   ├── AuthResponse.java
│       │   │   ├── JobRequest.java
│       │   │   ├── JobResponse.java
│       │   │   └── ErrorResponse.java
│       │   │
│       │   ├── 📁 model/         Entity Models
│       │   │   ├── User.java
│       │   │   ├── Job.java
│       │   │   └── Application.java
│       │   │
│       │   ├── 📁 util/          Utilities
│       │   │   ├── HibernateUtil.java
│       │   │   └── JWTUtil.java
│       │   │
│       │   └── 📄 App.java       Main application
│       │
│       └── resources/
│           ├── hibernate.cfg.xml  Hibernate config
│           └── schema.sql         Database schema
│
└── 📁 frontend/                   React frontend
    ├── 📄 package.json           NPM dependencies
    ├── 📄 README.md              Frontend docs
    │
    ├── public/
    │   └── index.html            HTML template
    │
    └── src/
        ├── 📁 components/        Reusable components
        │   ├── Navbar.js
        │   └── ProtectedRoute.js
        │
        ├── 📁 context/           React Context
        │   └── AuthContext.js
        │
        ├── 📁 pages/             Page components
        │   ├── Home.js
        │   ├── Login.js
        │   ├── Register.js
        │   ├── JobList.js
        │   ├── JobDetails.js
        │   ├── Dashboard.js
        │   ├── EmployerDashboard.js
        │   └── EmployeeDashboard.js
        │
        ├── 📁 services/          API services
        │   └── api.js
        │
        ├── 📄 App.js             Main app component
        ├── 📄 index.js           Entry point
        └── 📄 index.css          Global styles
```

## 🚀 Technology Stack Visual

```
┌─────────────────────────────────────────────────────────────┐
│                      FRONTEND STACK                          │
├─────────────────────────────────────────────────────────────┤
│  React 18.2.0       │  User Interface Library                │
│  React Router 6.20  │  Client-side Routing                   │
│  Axios 1.6.2        │  HTTP Client                           │
│  CSS3               │  Styling                               │
└─────────────────────────────────────────────────────────────┘
                              │
                              │ REST API (JSON)
                              │
┌─────────────────────────────▼───────────────────────────────┐
│                      BACKEND STACK                           │
├─────────────────────────────────────────────────────────────┤
│  Java 17            │  Programming Language                  │
│  Javalin 5.6.3      │  Web Framework                         │
│  Hibernate 6.3.1    │  ORM (Object-Relational Mapping)       │
│  auth0/java-jwt 4.4 │  JWT Token Management                  │
│  jBCrypt 0.4        │  Password Hashing                      │
│  Lombok 1.18.30     │  Code Generation                       │
│  Maven 3.6+         │  Build Tool                            │
└─────────────────────────────────────────────────────────────┘
                              │
                              │ JDBC
                              │
┌─────────────────────────────▼───────────────────────────────┐
│                      DATABASE                                │
├─────────────────────────────────────────────────────────────┤
│  MySQL 8.0+         │  Relational Database                   │
│  3 Tables           │  users, jobs, applications             │
└─────────────────────────────────────────────────────────────┘
```

---

**This visual guide helps you understand the application architecture at a glance!**

For detailed information, see [DOCUMENTATION_INDEX.md](DOCUMENTATION_INDEX.md)
