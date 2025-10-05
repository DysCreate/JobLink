import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { jobAPI } from '../services/api';
import { useAuth } from '../context/AuthContext';

const JobList = () => {
  const [jobs, setJobs] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const { user } = useAuth();

  useEffect(() => {
    fetchJobs();
  }, []);

  const fetchJobs = async () => {
    try {
      const response = await jobAPI.getAllJobs();
      setJobs(response.data);
    } catch (err) {
      setError('Failed to fetch jobs');
    } finally {
      setLoading(false);
    }
  };

  const handleApply = async (jobId) => {
    if (!user) {
      alert('Please login to apply for jobs');
      return;
    }

    if (user.role !== 'EMPLOYEE') {
      alert('Only employees can apply for jobs');
      return;
    }

    try {
      await jobAPI.assignJob(jobId);
      alert('Successfully applied for the job!');
      fetchJobs(); // Refresh the list
    } catch (err) {
      alert(err.response?.data?.message || 'Failed to apply for the job');
    }
  };

  if (loading) {
    return <div className="loading">Loading jobs...</div>;
  }

  if (error) {
    return (
      <div className="container" style={{ paddingTop: '2rem' }}>
        <div className="error-message">{error}</div>
      </div>
    );
  }

  return (
    <div className="container dashboard">
      <h2>All Jobs</h2>
      {jobs.length === 0 ? (
        <div className="empty-state">
          <h3>No jobs available</h3>
          <p>Check back later for new opportunities</p>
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
                Posted by: {job.employerName}
              </div>
              <div className="job-actions">
                <Link to={`/jobs/${job.id}`}>
                  <button className="btn-view">View Details</button>
                </Link>
                {user && user.role === 'EMPLOYEE' && job.status === 'OPEN' && (
                  <button
                    className="btn-apply"
                    onClick={() => handleApply(job.id)}
                  >
                    Apply Now
                  </button>
                )}
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
};

export default JobList;
