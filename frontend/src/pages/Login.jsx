import { useState, useEffect } from 'react';
import { useNavigate, useSearchParams } from 'react-router-dom';
import { GraduationCap, Mail, Lock, Eye, EyeOff, ArrowRight, AlertCircle, Github } from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { loginUser } from '../api/auth';
import './Login.css';

export default function Login() {
  const navigate = useNavigate();
  const [searchParams] = useSearchParams();
  const { login } = useAuth();

  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [showPassword, setShowPassword] = useState(false);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(searchParams.get('error') || '');

  const GITHUB_AUTH_URL = "https://github.com/login/oauth/authorize?client_id=Ov23li7BykP39q8BY0gC&scope=read:user,user:email&redirect_uri=http://localhost:5173/auth/callback";

  useEffect(() => {
    const urlError = searchParams.get('error');
    if (urlError) setError(urlError);
  }, [searchParams]);

  const handleGithubLogin = () => {
    window.location.href = GITHUB_AUTH_URL;
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);

    try {
      const { data } = await loginUser(email, password);
      login(data.token, data.student);
      navigate('/', { replace: true });
    } catch (err) {
      const msg =
        err.response?.data?.message ||
        err.response?.data?.error ||
        'Invalid credentials. Please try again.';
      setError(msg);
    } finally {
      setLoading(false);
    }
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

        {/* Right panel – form */}
        <div className="login-form-panel">
          <form className="login-form" onSubmit={handleSubmit}>
            <div className="login-form-header">
              <h2>Welcome back</h2>
              <p>Sign in to your student account</p>
            </div>

            {error && (
              <div className="alert alert-danger">
                <AlertCircle size={20} className="alert-icon" />
                <span>{error}</span>
              </div>
            )}

            <div className="form-group">
              <label className="form-label" htmlFor="email">
                Email Address
              </label>
              <div className="login-input-wrap">
                <Mail size={18} className="login-input-icon" />
                <input
                  id="email"
                  type="email"
                  className="form-input login-input"
                  placeholder="student@example.com"
                  value={email}
                  onChange={(e) => setEmail(e.target.value)}
                  required
                  autoFocus
                />
              </div>
            </div>

            <div className="form-group">
              <label className="form-label" htmlFor="password">
                Password
              </label>
              <div className="login-input-wrap">
                <Lock size={18} className="login-input-icon" />
                <input
                  id="password"
                  type={showPassword ? 'text' : 'password'}
                  className="form-input login-input"
                  placeholder="Enter your password"
                  value={password}
                  onChange={(e) => setPassword(e.target.value)}
                  required
                />
                <button
                  type="button"
                  className="login-eye-btn"
                  onClick={() => setShowPassword(!showPassword)}
                  tabIndex={-1}
                >
                  {showPassword ? <EyeOff size={18} /> : <Eye size={18} />}
                </button>
              </div>
            </div>

            <button
              type="submit"
              className="btn btn-primary btn-lg login-submit"
              disabled={loading}
            >
              {loading ? (
                <>
                  <span className="spinner" />
                  Signing in…
                </>
              ) : (
                <>
                  Sign In
                  <ArrowRight size={18} />
                </>
              )}
            </button>

            <div className="login-separator">
              <span>or continue with</span>
            </div>

            <button
              type="button"
              className="btn btn-secondary btn-lg login-github"
              onClick={handleGithubLogin}
              disabled={loading}
            >
              <Github size={18} />
              Login with GitHub
            </button>

          </form>
        </div>
      </div>
    </div>
  );
}
