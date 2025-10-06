import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { jobAPI } from '../services/api';
import { useAuth } from '../context/AuthContext';

const EmployerDashboard = () => {
  const [jobs, setJobs] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [showForm, setShowForm] = useState(false);
  const [formData, setFormData] = useState({
    title: '',
    description: '',
    pay: '',
    location: '',
    category: '',
  });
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

  const handleDelete = async (jobId) => {
    const confirmDelete = window.confirm('Are you sure you want to delete this job?');
    if (!confirmDelete) return;
    try {
      await jobAPI.deleteJob(jobId);
      setJobs((prev) => prev.filter((j) => j.id !== jobId));
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to delete job');
    }
  };

  const handleChange = (e) => {
    setFormData({
      ...formData,
      [e.target.name]: e.target.value,
    });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');

    try {
      await jobAPI.createJob({
        ...formData,
        pay: parseFloat(formData.pay),
      });
      alert('Job posted successfully!');
      setShowForm(false);
      setFormData({
        title: '',
        description: '',
        pay: '',
        location: '',
        category: '',
      });
      fetchMyJobs();
    } catch (err) {
      setError(err.response?.data?.message || 'Failed to create job');
    }
  };

  if (loading) {
    return <div className="loading">Loading your jobs...</div>;
  }

  return (
    <div className="container dashboard">
      <h2>Employer Dashboard</h2>
      <div className="dashboard-actions">
        <button
          className="btn"
          onClick={() => setShowForm(!showForm)}
        >
          {showForm ? 'Cancel' : 'Post New Job'}
        </button>
      </div>

      {error && <div className="error-message">{error}</div>}

      {showForm && (
        <div style={{ backgroundColor: 'white', padding: '2rem', borderRadius: '0.5rem', marginBottom: '2rem' }}>
          <h3 style={{ marginBottom: '1rem' }}>Post a New Job</h3>
          <form onSubmit={handleSubmit}>
            <div className="form-group">
              <label>Job Title</label>
              <input
                type="text"
                name="title"
                value={formData.title}
                onChange={handleChange}
                required
              />
            </div>
            <div className="form-group">
              <label>Description</label>
              <textarea
                name="description"
                value={formData.description}
                onChange={handleChange}
                required
              />
            </div>
            <div className="form-group">
              <label>Pay ($)</label>
              <input
                type="number"
                name="pay"
                value={formData.pay}
                onChange={handleChange}
                min="0"
                step="0.01"
                required
              />
            </div>
            <div className="form-group">
              <label>Location</label>
              <input
                type="text"
                name="location"
                value={formData.location}
                onChange={handleChange}
                required
              />
            </div>
            <div className="form-group">
              <label>Category (Optional)</label>
              <input
                type="text"
                name="category"
                value={formData.category}
                onChange={handleChange}
              />
            </div>
            <button type="submit" className="btn">
              Post Job
            </button>
          </form>
        </div>
      )}

      <h3>Your Posted Jobs ({jobs.length})</h3>
      {jobs.length === 0 ? (
        <div className="empty-state">
          <h3>No jobs posted yet</h3>
          <p>Click "Post New Job" to create your first job posting</p>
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
                Created: {new Date(job.createdAt).toLocaleDateString()}
              </div>
              <div className="job-actions">
                <Link to={`/jobs/${job.id}`}>
                  <button className="btn-view">View Details</button>
                </Link>
                <button className="btn-danger" onClick={() => handleDelete(job.id)} style={{ marginLeft: '0.5rem' }}>
                  Delete
                </button>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
};

export default EmployerDashboard;
