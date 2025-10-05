import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { jobAPI } from '../services/api';
import { useAuth } from '../context/AuthContext';

const EmployeeDashboard = () => {
  const [jobs, setJobs] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const { user } = useAuth();

  useEffect(() => {
    if (user) {
      fetchMyJobs();
    }
  }, [user]);

  const fetchMyJobs = async () => {
    try {
      const response = await jobAPI.getUserJobs(user.userId);
      setJobs(response.data);
    } catch (err) {
      setError('Failed to fetch your jobs');
    } finally {
      setLoading(false);
    }
  };

  if (loading) {
    return <div className="loading">Loading your jobs...</div>;
  }

  return (
    <div className="container dashboard">
      <h2>Employee Dashboard</h2>
      {error && <div className="error-message">{error}</div>}

      <div className="dashboard-actions">
        <Link to="/jobs">
          <button className="btn">Browse Available Jobs</button>
        </Link>
      </div>

      <h3>Your Applied Jobs ({jobs.length})</h3>
      {jobs.length === 0 ? (
        <div className="empty-state">
          <h3>No jobs applied yet</h3>
          <p>Browse available jobs and apply to start your journey</p>
        </div>
      ) : (
        <div className="job-grid">
          {jobs.map((job) => (
            <div key={job.id} className="job-card">
              <h3>{job.title}</h3>
              <div className="job-pay">${job.pay}</div>
              <div className="job-location">📍 {job.location}</div>
              {job.category && (
                <span className="job-category">{job.category}</span>
              )}
              <span className={`job-status ${job.status.toLowerCase()}`}>
                {job.status}
              </span>
              <p className="job-description">{job.description}</p>
              <div style={{ fontSize: '0.875rem', color: '#6b7280', marginBottom: '0.5rem' }}>
                Employer: {job.employerName}
              </div>
              <div className="job-actions">
                <Link to={`/jobs/${job.id}`}>
                  <button className="btn-view">View Details</button>
                </Link>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
};

export default EmployeeDashboard;
