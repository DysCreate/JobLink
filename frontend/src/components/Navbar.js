import React from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';

const Navbar = () => {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  return (
    <div className="navbar">
      <div className="container navbar-content">
        <Link to="/">
          <h1>JobLink</h1>
        </Link>
        <nav>
          <Link to="/">Home</Link>
          <Link to="/jobs">Jobs</Link>
          {user ? (
            <>
              <Link to="/dashboard">Dashboard</Link>
              <span style={{ color: 'white' }}>
                {user.name} ({user.role})
              </span>
              <button onClick={handleLogout}>Logout</button>
            </>
          ) : (
            <>
              <Link to="/login">Login</Link>
              <Link to="/register">Register</Link>
            </>
          )}
        </nav>
      </div>
    </div>
  );
};

export default Navbar;
