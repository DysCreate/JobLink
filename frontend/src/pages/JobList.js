import React, { useState, useEffect, useMemo } from 'react';
import { Link } from 'react-router-dom';
import { jobAPI } from '../services/api';
import { useAuth } from '../context/AuthContext';

// Utility: export jobs to CSV
const exportToCSV = (jobs) => {
  if (!jobs || jobs.length === 0) return;
  const headers = ['ID', 'Title', 'Pay', 'Location', 'Category', 'Status', 'Employer', 'Description'];
  const rows = jobs.map(j => [j.id, j.title, j.pay, j.location, j.category || '', j.status, j.employerName, `"${(j.description||'').replace(/"/g,'""')}"`]);
  const csvContent = [headers, ...rows].map(r => r.join(',')).join('\n');
  const blob = new Blob([csvContent], { type: 'text/csv;charset=utf-8;' });
  const url = URL.createObjectURL(blob);
  const a = document.createElement('a');
  a.href = url;
  a.download = `jobs_export_${new Date().toISOString()}.csv`;
  a.click();
  URL.revokeObjectURL(url);
};

const JobList = () => {
  const [jobs, setJobs] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const { user } = useAuth();
  const [query, setQuery] = useState('');
  const [categoryFilter, setCategoryFilter] = useState('');
  const [locationFilter, setLocationFilter] = useState('');
  const [sortBy, setSortBy] = useState('date');
  const [page, setPage] = useState(1);
  const pageSize = 8;
  const [savedJobs, setSavedJobs] = useState(() => {
    try {
      return JSON.parse(localStorage.getItem('savedJobs') || '[]');
    } catch { return []; }
  });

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

  const toggleSave = (job) => {
    const exists = savedJobs.find(s => s.id === job.id);
    let next;
    if (exists) {
      next = savedJobs.filter(s => s.id !== job.id);
    } else {
      next = [job, ...savedJobs];
    }
    setSavedJobs(next);
    localStorage.setItem('savedJobs', JSON.stringify(next));
    // notify other components in same tab
    try { window.dispatchEvent(new Event('savedJobsChanged')); } catch (e) {}
  };

  const uniqueCategories = useMemo(() => {
    const set = new Set();
    jobs.forEach(j => j.category && set.add(j.category));
    return Array.from(set);
  }, [jobs]);

  const filtered = useMemo(() => {
    let list = jobs.slice();
    if (query) {
      const q = query.toLowerCase();
      list = list.filter(j => (j.title||'').toLowerCase().includes(q) || (j.description||'').toLowerCase().includes(q) || (j.employerName||'').toLowerCase().includes(q));
    }
    if (categoryFilter) list = list.filter(j => j.category === categoryFilter);
    if (locationFilter) list = list.filter(j => (j.location||'').toLowerCase().includes(locationFilter.toLowerCase()));
    if (sortBy === 'pay') list.sort((a,b) => b.pay - a.pay);
    else list.sort((a,b) => new Date(b.createdAt || b.postedAt || 0) - new Date(a.createdAt || a.postedAt || 0));
    return list;
  }, [jobs, query, categoryFilter, locationFilter, sortBy]);

  const totalPages = Math.max(1, Math.ceil(filtered.length / pageSize));
  useEffect(() => {
    if (page > totalPages) setPage(totalPages);
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [totalPages]);
  const paged = filtered.slice((page-1)*pageSize, page*pageSize);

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
      <div style={{ display: 'flex', gap: '0.5rem', marginBottom: '1rem', flexWrap: 'wrap' }}>
        <input placeholder="Search jobs, company or description" value={query} onChange={e => setQuery(e.target.value)} style={{ flex: '1 1 300px', padding: '0.5rem' }} />
        <select value={categoryFilter} onChange={e => setCategoryFilter(e.target.value)}>
          <option value="">All Categories</option>
          {uniqueCategories.map(c => <option key={c} value={c}>{c}</option>)}
        </select>
        <input placeholder="Location" value={locationFilter} onChange={e => setLocationFilter(e.target.value)} />
        <select value={sortBy} onChange={e => setSortBy(e.target.value)}>
          <option value="date">Sort: Newest</option>
          <option value="pay">Sort: Highest Pay</option>
        </select>
        <button className="btn" onClick={() => exportToCSV(filtered)}>Export CSV</button>
      </div>
      {filtered.length === 0 ? (
        <div className="empty-state">
          <h3>No jobs available</h3>
          <p>Check back later for new opportunities</p>
        </div>
      ) : (
        <div className="job-grid">
          {paged.map((job) => (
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
                <button className="btn" onClick={() => toggleSave(job)}>
                  {savedJobs.find(s => s.id === job.id) ? 'Unsave' : 'Save'}
                </button>
              </div>
            </div>
          ))}
        </div>
      )}

      {/* Pagination */}
      {filtered.length > pageSize && (
        <div style={{ display: 'flex', gap: '0.5rem', justifyContent: 'center', marginTop: '1rem' }}>
          <button className="btn" onClick={() => setPage(p => Math.max(1, p-1))} disabled={page===1}>Prev</button>
          <div style={{ padding: '0.5rem 1rem' }}>Page {page} of {totalPages}</div>
          <button className="btn" onClick={() => setPage(p => Math.min(totalPages, p+1))} disabled={page===totalPages}>Next</button>
        </div>
      )}
    </div>
  );
};

export default JobList;
