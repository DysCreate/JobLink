import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';

const SavedJobs = () => {
  const [saved, setSaved] = useState([]);

  useEffect(() => {
    try {
      const data = JSON.parse(localStorage.getItem('savedJobs') || '[]');
      setSaved(data);
    } catch (e) {
      setSaved([]);
    }
  }, []);

  const remove = (id) => {
    const next = saved.filter(s => s.id !== id);
    setSaved(next);
    localStorage.setItem('savedJobs', JSON.stringify(next));
  };

  return (
    <div className="container dashboard">
      <h2>Saved Jobs</h2>
      {saved.length === 0 ? (
        <div className="empty-state">
          <h3>No saved jobs</h3>
          <p>Save jobs from the jobs list to view them later.</p>
        </div>
      ) : (
        <div className="job-grid">
          {saved.map(job => (
            <div key={job.id} className="job-card">
              <h3>{job.title}</h3>
              <div className="job-pay">${job.pay}</div>
              <div className="job-location">📍 {job.location}</div>
              {job.category && <span className="job-category">{job.category}</span>}
              <span className={`job-status ${job.status.toLowerCase()}`}>{job.status}</span>
              <p className="job-description">{job.description}</p>
              <div style={{ fontSize: '0.875rem', color: '#6b7280', marginBottom: '0.5rem' }}>
                Posted by: {job.employerName}
              </div>
              <div className="job-actions">
                <Link to={`/jobs/${job.id}`}>
                  <button className="btn-view">View Details</button>
                </Link>
                <button className="btn" onClick={() => remove(job.id)}>Remove</button>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
};

export default SavedJobs;
