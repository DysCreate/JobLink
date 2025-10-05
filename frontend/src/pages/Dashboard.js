import React from 'react';
import { useAuth } from '../context/AuthContext';
import EmployerDashboard from './EmployerDashboard';
import EmployeeDashboard from './EmployeeDashboard';

const Dashboard = () => {
  const { user } = useAuth();

  if (!user) {
    return <div className="loading">Loading...</div>;
  }

  return user.role === 'EMPLOYER' ? <EmployerDashboard /> : <EmployeeDashboard />;
};

export default Dashboard;
