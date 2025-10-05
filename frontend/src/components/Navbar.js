import React from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import './Style.css';

const Navbar = () => {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const [savedCount, setSavedCount] = React.useState(0);

  React.useEffect(() => {
    const updateCount = () => {
      try { setSavedCount(JSON.parse(localStorage.getItem('savedJobs') || '[]').length); } catch { setSavedCount(0); }
    };
    updateCount();
    window.addEventListener('storage', updateCount);
    window.addEventListener('savedJobsChanged', updateCount);
    return () => {
      window.removeEventListener('storage', updateCount);
      window.removeEventListener('savedJobsChanged', updateCount);
    };
  }, []);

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
          <Link to="/saved">Saved {savedCount > 0 && (<span style={{background:'#ef4444',color:'white',padding:'0.15rem 0.45rem',borderRadius:'999px',marginLeft:'0.25rem',fontSize:'0.75rem'}}>{savedCount}</span>)}</Link>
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
