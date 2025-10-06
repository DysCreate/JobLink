import React, { useState } from 'react';
import { useNavigate, Link } from 'react-router-dom';
import { authAPI } from '../services/api';
import { useAuth } from '../context/AuthContext';

const Register = () => {
  const [formData, setFormData] = useState({
    name: '',
    email: '',
    password: '',
    role: 'EMPLOYEE',
    jobTitle: '',
    experienceYears: '',
    experienceSummary: '',
  });
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  const navigate = useNavigate();
  const { login } = useAuth();

  const handleChange = (e) => {
    setFormData({
      ...formData,
      [e.target.name]: e.target.value,
    });
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);

    if (formData.password.length < 6) {
      setError('Password must be at least 6 characters');
      setLoading(false);
      return;
    }

    try {
      const response = await authAPI.register(formData);
      const { token, userId, name, email, role } = response.data;
      
      login(token, { userId, name, email, role });
      navigate('/dashboard');
    } catch (err) {
      setError(err.response?.data?.message || 'Registration failed. Please try again.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="form-container">
      <h2>Register</h2>
      {error && <div className="error-message">{error}</div>}
      <form onSubmit={handleSubmit}>
        <div className="form-group">
          <label>Name</label>
          <input
            type="text"
            name="name"
            value={formData.name}
            onChange={handleChange}
            required
          />
        </div>
        <div className="form-group">
          <label>Email</label>
          <input
            type="email"
            name="email"
            value={formData.email}
            onChange={handleChange}
            required
          />
        </div>
        <div className="form-group">
          <label>Password</label>
          <input
            type="password"
            name="password"
            value={formData.password}
            onChange={handleChange}
            required
          />
        </div>
        <div className="form-group">
          <label>I am a</label>
          <select name="role" value={formData.role} onChange={handleChange}>
            <option value="EMPLOYEE">Employee (Looking for jobs)</option>
            <option value="EMPLOYER">Employer (Posting jobs)</option>
          </select>
        </div>
        {formData.role === 'EMPLOYEE' && (
          <>
            <div className="form-group">
              <label>Current Job Title (optional)</label>
              <input
                type="text"
                name="jobTitle"
                value={formData.jobTitle}
                onChange={handleChange}
              />
            </div>
            <div className="form-group">
              <label>Years of Experience (optional)</label>
              <input
                type="number"
                name="experienceYears"
                min="0"
                step="1"
                value={formData.experienceYears}
                onChange={handleChange}
              />
            </div>
            <div className="form-group">
              <label>Experience Summary (optional)</label>
              <textarea
                name="experienceSummary"
                value={formData.experienceSummary}
                onChange={handleChange}
              />
            </div>
          </>
        )}
        <button type="submit" className="btn" disabled={loading}>
          {loading ? 'Registering...' : 'Register'}
        </button>
      </form>
      <div className="form-link">
        Already have an account? <Link to="/login">Login here</Link>
      </div>
    </div>
  );
};

export default Register;
