import { useState, useEffect } from 'react';
import { useNavigate, useSearchParams } from 'react-router-dom';
import { GraduationCap, ArrowRight, AlertCircle, Github } from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import './Login.css';

export default function Login() {
  const navigate = useNavigate();
  const [searchParams] = useSearchParams();
  const { login } = useAuth();

  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(searchParams.get('error') || '');

  const GITHUB_AUTH_URL = "https://github.com/login/oauth/authorize?client_id=Ov23li7BykP39q8BY0gC&scope=read:user,user:email&redirect_uri=http://localhost:5173/auth/callback";

  useEffect(() => {
    const urlError = searchParams.get('error');
    if (urlError) setError(urlError);
  }, [searchParams]);

  const handleGithubLogin = () => {
    setError('');
    setLoading(true);
    window.location.href = GITHUB_AUTH_URL;
  };

  return (
    <div className="login-page">
      {/* Decorative background shapes */}
      <div className="login-bg">
        <div className="login-bg-shape login-bg-shape--1" />
        <div className="login-bg-shape login-bg-shape--2" />
        <div className="login-bg-shape login-bg-shape--3" />
      </div>

      <div className="login-container">
        {/* Left panel – info */}
        <div className="login-info">
          <div className="login-info-content">
            <div className="login-brand">
              <div className="login-brand-icon">
                <GraduationCap size={28} />
              </div>
              <h1>ITP System</h1>
            </div>
            <h2>Internship Training<br />&amp; Placement Portal</h2>
            <p>
              Track your coding progress, measure placement readiness, manage
              skills, and apply to top companies — all in one place.
            </p>

            <div className="login-features">
              <div className="login-feature">
                <div className="login-feature-dot" />
                <span>Real-time LeetCode progress sync</span>
              </div>
              <div className="login-feature">
                <div className="login-feature-dot" />
                <span>AI-powered readiness scoring</span>
              </div>
              <div className="login-feature">
                <div className="login-feature-dot" />
                <span>One-click company applications</span>
              </div>
            </div>
          </div>
        </div>

        {/* Right panel – login */}
        <div className="login-form-panel">
          <div className="login-form">
            <div className="login-form-header">
              <h2>Welcome</h2>
              <p>Sign in to your student account</p>
            </div>

            {error && (
              <div className="alert alert-danger">
                <AlertCircle size={20} className="alert-icon" />
                <span>{error}</span>
              </div>
            )}

            <div className="login-github-container">
              <button
                type="button"
                className="btn btn-primary btn-lg login-github"
                onClick={handleGithubLogin}
                disabled={loading}
              >
                {loading ? (
                  <>
                    <span className="spinner" />
                    Connecting to GitHub…
                  </>
                ) : (
                  <>
                    <Github size={20} />
                    Login with GitHub
                    <ArrowRight size={18} />
                  </>
                )}
              </button>
              
              <p className="login-help-text">
                Currently, we only support GitHub authentication. 
                Other login methods (like college email) are planned for future updates.
              </p>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}
