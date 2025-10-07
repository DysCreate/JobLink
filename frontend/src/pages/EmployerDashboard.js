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
  const [applicants, setApplicants] = useState({});
  const [loadingApplicants, setLoadingApplicants] = useState({});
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

  const fetchJobApplicants = async (jobId) => {
    setLoadingApplicants(prev => ({ ...prev, [jobId]: true }));
    try {
      const response = await jobAPI.getJobApplicants(jobId);
      setApplicants(prev => ({ ...prev, [jobId]: response.data }));
    } catch (err) {
      console.error('Failed to fetch applicants:', err);
      setError('Failed to fetch applicants for this job');
    } finally {
      setLoadingApplicants(prev => ({ ...prev, [jobId]: false }));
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
              <label>Pay (Rs)</label>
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
              <div className="job-pay">Rs{job.pay}</div>
              <div className="job-location">📍 {job.location}</div>
              {job.category && (
                <span className="job-category">{job.category}</span>
              )}
              <span className={`job-status Rs{job.status.toLowerCase()}`}>
                {job.status}
              </span>
              <p className="job-description">{job.description}</p>
              <div style={{ fontSize: '0.875rem', color: '#6b7280', marginBottom: '0.5rem' }}>
                Created: {new Date(job.createdAt).toLocaleDateString()}
              </div>
              <div className="job-actions">
                <Link to={`/jobs/Rs{job.id}`}>
                  <button className="btn-view">View Details</button>
                </Link>
                <button 
                  className="btn" 
                  onClick={() => fetchJobApplicants(job.id)}
                  disabled={loadingApplicants[job.id]}
                  style={{ marginLeft: '0.5rem' }}
                >
                  {loadingApplicants[job.id] ? 'Loading...' : 'View Applicants'}
                </button>
                <button className="btn-danger" onClick={() => handleDelete(job.id)} style={{ marginLeft: '0.5rem' }}>
                  Delete
                </button>
              </div>
              
              {/* Applicants Section */}
              {applicants[job.id] && (
                <div style={{ marginTop: '1rem', padding: '1rem', backgroundColor: '#f9fafb', borderRadius: '0.5rem' }}>
                  <h4 style={{ marginBottom: '1rem', color: '#374151' }}>
                    Applicants ({applicants[job.id].length})
                  </h4>
                  {applicants[job.id].length === 0 ? (
                    <p style={{ color: '#6b7280', fontStyle: 'italic' }}>No applicants yet</p>
                  ) : (
                    <div style={{ display: 'flex', flexDirection: 'column', gap: '0.75rem' }}>
                      {applicants[job.id].map((applicant) => (
                        <div key={applicant.applicationId} style={{ 
                          padding: '1rem', 
                          backgroundColor: 'white', 
                          borderRadius: '0.375rem',
                          border: '1px solid #e5e7eb'
                        }}>
                          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', marginBottom: '0.5rem' }}>
                            <div>
                              <h5 style={{ margin: '0 0 0.25rem 0', color: '#111827' }}>{applicant.employeeName}</h5>
                              <p style={{ margin: '0', color: '#6b7280', fontSize: '0.875rem' }}>{applicant.employeeEmail}</p>
                            </div>
                            <span style={{ 
                              padding: '0.25rem 0.5rem', 
                              borderRadius: '0.25rem', 
                              fontSize: '0.75rem',
                              fontWeight: '500',
                              backgroundColor: applicant.applicationStatus === 'ACCEPTED' ? '#dcfce7' : '#fef3c7',
                              color: applicant.applicationStatus === 'ACCEPTED' ? '#166534' : '#92400e'
                            }}>
                              {applicant.applicationStatus}
                            </span>
                          </div>
                          
                          {applicant.jobTitle && (
                            <p style={{ margin: '0.25rem 0', color: '#374151', fontSize: '0.875rem' }}>
                              <strong>Current Role:</strong> {applicant.jobTitle}
                            </p>
                          )}
                          
                          {applicant.experienceYears !== null && (
                            <p style={{ margin: '0.25rem 0', color: '#374151', fontSize: '0.875rem' }}>
                              <strong>Experience:</strong> {applicant.experienceYears} years
                            </p>
                          )}
                          
                          {applicant.experienceSummary && (
                            <p style={{ margin: '0.5rem 0 0 0', color: '#374151', fontSize: '0.875rem' }}>
                              <strong>Summary:</strong> {applicant.experienceSummary}
                            </p>
                          )}
                          
                          <p style={{ margin: '0.5rem 0 0 0', color: '#6b7280', fontSize: '0.75rem' }}>
                            Applied: {new Date(applicant.appliedAt).toLocaleString()}
                          </p>
                        </div>
                      ))}
                    </div>
                  )}
                </div>
              )}
            </div>
          ))}
        </div>
      )}
    </div>
  );
};

export default EmployerDashboard;
