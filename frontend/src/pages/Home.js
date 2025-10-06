import React from "react";
import "./Home.css";

// Small inline icon components (emoji) to avoid external icon dependency
const Briefcase = ({ className }) => <span className={className} aria-hidden>💼</span>;
const Users = ({ className }) => <span className={className} aria-hidden>👥</span>;
const TrendingUp = ({ className }) => <span className={className} aria-hidden>📈</span>;
const Search = ({ className }) => <span className={className} aria-hidden>🔍</span>;
const FileText = ({ className }) => <span className={className} aria-hidden>📄</span>;
const CheckCircle = ({ className }) => <span className={className} aria-hidden>✔️</span>;
const ArrowRight = ({ className }) => <span className={className} aria-hidden>→</span>;

const Button = ({ children, variant, className }) => (
  <button className={`btn ${variant === "outline" ? "btn-outline" : "btn-primary"} ${className}`}>
    {children}
  </button>
);

const Card = ({ icon, title, description }) => (
  <div className="card">
    <div className="card-icon">{icon}</div>
    <h3 className="card-title">{title}</h3>
    <p className="card-desc">{description}</p>
  </div>
);

const Home = () => {
  return (
    <div className="home">
      {/* Navigation */}
      <nav className="nav">
        <div className="container nav-container">
          <div className="logo">
            
            <span>JobLink</span>
          </div>
          <div className="nav-buttons">
            <a href="/login"><Button variant="outline">Login</Button></a>
            <a href="/register"><Button>Get Started</Button></a>
          </div>
        </div>
      </nav>

      {/* Hero Section */}
      <section className="hero">
        <div className="hero-container">
          <h1 className="hero-title">
            The complete platform to <span className="highlight">find your dream job</span>
          </h1>
          <p className="hero-subtitle">
            Connect with top employers and discover opportunities that match your skills.
          </p>
          <div className="hero-buttons">
            <Button>
              Browse Jobs <ArrowRight className="arrow-icon" />
            </Button>
            <Button variant="outline">Post a Job</Button>
          </div>
        </div>
      </section>

      {/* Stats Section */}
      <section className="stats">
        <div className="container stats-container">
          <div className="stat">
            <div className="stat-number">10K+</div>
            <div className="stat-label">Active Jobs</div>
          </div>
          <div className="stat">
            <div className="stat-number">50K+</div>
            <div className="stat-label">Job Seekers</div>
          </div>
          <div className="stat">
            <div className="stat-number">5K+</div>
            <div className="stat-label">Companies</div>
          </div>
          <div className="stat">
            <div className="stat-number">95%</div>
            <div className="stat-label">Success Rate</div>
          </div>
        </div>
      </section>

      {/* Features Section */}
      <section className="features">
        <div className="container features-container">
          <Card
            icon={<Search />}
            title="Smart Job Search"
            description="Advanced filters to find jobs that perfectly match your skills."
          />
          <Card
            icon={<FileText />}
            title="Easy Applications"
            description="Apply to multiple jobs with one click."
          />
          <Card
            icon={<Users />}
            title="Top Employers"
            description="Connect with leading companies actively looking for talent."
          />
          <Card
            icon={<TrendingUp />}
            title="Career Growth"
            description="Access resources and opportunities for career advancement."
          />
          <Card
            icon={<CheckCircle />}
            title="Verified Jobs"
            description="All job postings are verified to ensure legitimacy."
          />
          <Card
            icon={<Briefcase />}
            title="Job Management"
            description="Employers can manage jobs with a powerful dashboard."
          />
        </div>
      </section>

      {/* CTA Section */}
      <section className="cta">
        <div className="container cta-container">
          <h2>Ready to take the next step?</h2>
          <p>Join thousands of professionals and companies already using JobConnect.</p>
          <div className="cta-buttons">
            <Button>
              Get Started Free <ArrowRight className="arrow-icon" />
            </Button>
            <Button variant="outline">Explore Jobs</Button>
          </div>
        </div>
      </section>

      {/* Footer */}
      <footer className="footer">
        <div className="container footer-container">
          <p>&copy; 2025 JobConnect. All rights reserved.</p>
        </div>
      </footer>
    </div>
  );
};

export default Home;
