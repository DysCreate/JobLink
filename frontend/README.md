# Job Platform Frontend

## Running the Application

### Development Mode
```bash
npm install
npm start
```

The application will open at `http://localhost:3000`

### Build for Production
```bash
npm run build
```

## Features

- User authentication (login/register)
- Role-based dashboards (Employer/Employee)
- Job listing and details
- Job posting (employers)
- Job application (employees)
- Protected routes
- JWT token management

## Environment

The backend API URL is configured in `src/services/api.js`. Update if your backend runs on a different port:

```javascript
const API_BASE_URL = 'http://localhost:7070/api';
```

## Project Structure

```
src/
├── components/       # Reusable components
│   ├── Navbar.js
│   └── ProtectedRoute.js
├── context/         # React context
│   └── AuthContext.js
├── pages/           # Page components
│   ├── Home.js
│   ├── Login.js
│   ├── Register.js
│   ├── JobList.js
│   ├── JobDetails.js
│   ├── Dashboard.js
│   ├── EmployerDashboard.js
│   └── EmployeeDashboard.js
├── services/        # API services
│   └── api.js
├── App.js          # Main app component
├── index.js        # Entry point
└── index.css       # Global styles
```

## Available Scripts

- `npm start` - Runs the app in development mode
- `npm test` - Launches the test runner
- `npm run build` - Builds the app for production
- `npm run eject` - Ejects from Create React App
