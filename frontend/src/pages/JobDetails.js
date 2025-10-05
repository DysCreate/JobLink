import React, { useState, useEffect } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { jobAPI } from '../services/api';
import { useAuth } from '../context/AuthContext';

const JobDetails = () => {
  const { id } = useParams();
  const [job, setJob] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const { user } = useAuth();
  const navigate = useNavigate();

  useEffect(() => {
    fetchJob();
  }, [id]);

  const fetchJob = async () => {
    try {
      const response = await jobAPI.getJobById(id);
      setJob(response.data);
    } catch (err) {
      setError('Failed to fetch job details');
    } finally {
      setLoading(false);
    }
  };

  const handleApply = async () => {
    if (!user) {
      alert('Please login to apply for jobs');
      navigate('/login');
      return;
    }

    if (user.role !== 'EMPLOYEE') {
      alert('Only employees can apply for jobs');
      return;
    }

    try {
      await jobAPI.assignJob(id);
      alert('Successfully applied for the job!');
      fetchJob(); // Refresh job details
    } catch (err) {
      alert(err.response?.data?.message || 'Failed to apply for the job');
    }
  };

  if (loading) {
    return <div className="loading">Loading job details...</div>;
  }

  if (error || !job) {
    return (
      <div className="container" style={{ paddingTop: '2rem' }}>
        <div className="error-message">{error || 'Job not found'}</div>
        <button className="btn" onClick={() => navigate('/jobs')}>
          Back to Jobs
        </button>
      </div>
    );
  }

  return (
    <div className="container">
      <div className="job-details">
        <h2>{job.title}</h2>
        <div className="job-meta">
          <div className="job-meta-item">
            <div className="job-meta-label">Pay</div>
            <div className="job-meta-value" style={{ color: '#059669', fontSize: '1.5rem' }}>
              ${job.pay}
            </div>
          </div>
          <div className="job-meta-item">
            <div className="job-meta-label">Location</div>
            <div className="job-meta-value">📍 {job.location}</div>
          </div>
          {job.category && (
            <div className="job-meta-item">
              <div className="job-meta-label">Category</div>
              <div className="job-meta-value">{job.category}</div>
            </div>
          )}
          <div className="job-meta-item">
            <div className="job-meta-label">Status</div>
            <div className="job-meta-value">
              <span className={`job-status ${job.status.toLowerCase()}`}>
                {job.status}
              </span>
            </div>
          </div>
          <div className="job-meta-item">
            <div className="job-meta-label">Posted By</div>
            <div className="job-meta-value">{job.employerName}</div>
          </div>
        </div>
        <div>
          <h3 style={{ marginBottom: '0.5rem' }}>Description</h3>
          <p className="job-description">{job.description}</p>
        </div>
        <div className="job-actions">
          <button className="btn" onClick={() => navigate('/jobs')}>
            Back to Jobs
          </button>
          {user && user.role === 'EMPLOYEE' && job.status === 'OPEN' && (
            <button className="btn btn-secondary" onClick={handleApply}>
              Apply for this Job
            </button>
          )}
        </div>
      </div>
    </div>
  );
};

export default JobDetails;
