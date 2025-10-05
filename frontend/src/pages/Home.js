import React from 'react';
import { Link } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

const Home = () => {
  const { user } = useAuth();

  return (
    <div className="container" style={{ paddingTop: '3rem' }}>
      <div style={{ textAlign: 'center', maxWidth: '800px', margin: '0 auto' }}>
        <h1 style={{ fontSize: '3rem', marginBottom: '1rem', color: '#1f2937' }}>
          Welcome to Job Platform
        </h1>
        <p style={{ fontSize: '1.25rem', color: '#6b7280', marginBottom: '2rem' }}>
          Connect employers with talented employees. Post jobs or find your next opportunity.
        </p>
        <div style={{ display: 'flex', gap: '1rem', justifyContent: 'center' }}>
          {user ? (
            <>
              <Link to="/jobs">
                <button className="btn" style={{ width: 'auto', padding: '1rem 2rem' }}>
                  Browse Jobs
                </button>
              </Link>
              <Link to="/dashboard">
                <button className="btn btn-secondary" style={{ width: 'auto', padding: '1rem 2rem' }}>
                  Go to Dashboard
                </button>
              </Link>
            </>
          ) : (
            <>
              <Link to="/register">
                <button className="btn" style={{ width: 'auto', padding: '1rem 2rem' }}>
                  Get Started
                </button>
              </Link>
              <Link to="/login">
                <button className="btn btn-secondary" style={{ width: 'auto', padding: '1rem 2rem' }}>
                  Login
                </button>
              </Link>
            </>
          )}
        </div>
      </div>

      <div style={{ marginTop: '4rem' }}>
        <h2 style={{ textAlign: 'center', marginBottom: '2rem', color: '#1f2937' }}>
          How It Works
        </h2>
        <div className="job-grid">
          <div className="job-card">
            <h3>For Employers</h3>
            <p>Post job opportunities with details about pay, location, and requirements.</p>
          </div>
          <div className="job-card">
            <h3>For Employees</h3>
            <p>Browse available jobs and apply to positions that match your skills.</p>
          </div>
          <div className="job-card">
            <h3>Easy Management</h3>
            <p>Track your posted jobs or applications from your personal dashboard.</p>
          </div>
        </div>
      </div>
    </div>
  );
};

export default Home;
