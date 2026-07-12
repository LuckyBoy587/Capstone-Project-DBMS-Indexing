import { useState, useEffect } from 'react';
import { useNavigate, useSearchParams, Link } from 'react-router-dom';
import { GraduationCap, ArrowRight, AlertCircle, Github, Mail, UserCheck, Briefcase, Users, Moon, Sun } from 'lucide-react';
import { GoogleLogin } from '@react-oauth/google';
import { useAuth } from '../context/AuthContext';
import { loginWithCollegeEmail, loginPlacementCell, loginFacultyMentor } from '../api/auth';
import './Login.css';

export default function Login() {
  const navigate = useNavigate();
  const [searchParams] = useSearchParams();
  const { login, theme, toggleTheme } = useAuth();

  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(searchParams.get('error') || '');
  const [loginMode, setLoginMode] = useState('student'); // 'student' or 'staff'
  const [staffForm, setStaffForm] = useState({ email: '', password: '', type: 'placement' });
  const googleButtonTheme = theme === 'dark' ? 'filled_black' : 'outline';

  const githubClientId = import.meta.env.VITE_GITHUB_CLIENT_ID || 'Ov23li7BykP39q8BY0gC';
  const base = import.meta.env.BASE_URL.endsWith('/') ? import.meta.env.BASE_URL : import.meta.env.BASE_URL + '/';
  const redirectUri = `${window.location.origin}${base}auth/callback`;
  const GITHUB_AUTH_URL = `https://github.com/login/oauth/authorize?client_id=${githubClientId}&scope=read:user,user:email&redirect_uri=${encodeURIComponent(redirectUri)}&state=login`;

  useEffect(() => {
    const urlError = searchParams.get('error');
    if (urlError) setError(urlError);
  }, [searchParams]);

  const handleGithubLogin = () => {
    setError('');
    setLoading(true);
    window.location.href = GITHUB_AUTH_URL;
  };

  const handleCollegeEmailLogin = async (credentialResponse) => {
    setError('');
    setLoading(true);
    try {
      const { data } = await loginWithCollegeEmail(credentialResponse.credential);
      login(data.token, data.student);
      navigate('/', { replace: true });
    } catch (err) {
      const msg = err.response?.data?.message || err.response?.data?.error || 'College email login failed';
      setError(msg);
      setLoading(false);
    }
  };

  const handleStaffLogin = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);
    try {
      const loginFn = staffForm.type === 'placement' ? loginPlacementCell : loginFacultyMentor;
      const { data } = await loginFn(staffForm.email, staffForm.password);
      
      // data: { token, role, email, name }
      login(data.token, {
        fullName: data.name,
        email: data.email,
        role: data.role
      });
      
      navigate('/', { replace: true });
    } catch (err) {
      const msg = err.response?.data?.message || err.response?.data?.error || 'Staff login failed';
      setError(msg);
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
        <button
          type="button"
          className="login-theme-toggle"
          title={theme === 'dark' ? 'Switch to light mode' : 'Switch to dark mode'}
          aria-label={theme === 'dark' ? 'Switch to light mode' : 'Switch to dark mode'}
          onClick={toggleTheme}
        >
          {theme === 'dark' ? <Sun size={18} /> : <Moon size={18} />}
        </button>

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
              <p>Sign in to your account</p>
              
              <div className="login-mode-tabs">
                <button 
                  className={`login-mode-btn ${loginMode === 'student' ? 'active' : ''}`}
                  onClick={() => setLoginMode('student')}
                >
                  Student
                </button>
                <button 
                  className={`login-mode-btn ${loginMode === 'staff' ? 'active' : ''}`}
                  onClick={() => setLoginMode('staff')}
                >
                  Staff
                </button>
              </div>
            </div>

            {error && (
              <div className="alert alert-danger">
                <AlertCircle size={20} className="alert-icon" />
                <span>{error}</span>
              </div>
            )}

            {loginMode === 'student' ? (
              <div className="login-methods-container">
                {/* GitHub login */}
                <button
                  type="button"
                  className="btn btn-primary btn-lg login-github"
                  onClick={handleGithubLogin}
                  disabled={loading}
                  id="github-login-btn"
                >
                  {loading ? (
                    <>
                      <span className="spinner" />
                      Connecting…
                    </>
                  ) : (
                    <>
                      <Github size={20} />
                      Login with GitHub
                      <ArrowRight size={18} />
                    </>
                  )}
                </button>

                {/* Divider */}
                <div className="login-divider">
                  <span>or</span>
                </div>

                {/* College Email login via Google */}
                <div className="login-google-container" id="college-email-login">
                  <div className="login-google-label">
                    <Mail size={16} />
                    <span>Login with College Email</span>
                  </div>
                  <GoogleLogin
                    onSuccess={handleCollegeEmailLogin}
                    onError={() => {
                      setError('Google Login Failed');
                    }}
                    useOneTap={false}
                    text="signin_with"
                    shape="rectangular"
                    width="320"
                    theme={googleButtonTheme}
                  />
                  <p className="login-google-hint">Use your @skcet.ac.in account</p>
                </div>

                <p className="login-help-text" style={{ marginTop: '1rem' }}>
                  Don't have an account? <Link to="/register">Register here</Link>
                </p>
              </div>
            ) : (
              <form className="login-staff-form" onSubmit={handleStaffLogin}>
                <div className="staff-type-toggle">
                  <button
                    type="button"
                    className={`staff-type-btn ${staffForm.type === 'placement' ? 'active' : ''}`}
                    onClick={() => setStaffForm({ ...staffForm, type: 'placement' })}
                  >
                    <Briefcase size={16} />
                    <span>Placement Cell</span>
                  </button>
                  <button
                    type="button"
                    className={`staff-type-btn ${staffForm.type === 'mentor' ? 'active' : ''}`}
                    onClick={() => setStaffForm({ ...staffForm, type: 'mentor' })}
                  >
                    <Users size={16} />
                    <span>Faculty Mentor</span>
                  </button>
                </div>

                <div className="staff-login-card">
                <div className="form-group">
                  <label className="form-label" htmlFor="staff-email">Email Address</label>
                  <input 
                    id="staff-email"
                    type="email" 
                    className="form-input" 
                    placeholder="Enter staff email"
                    required
                    autoComplete="email"
                    value={staffForm.email}
                    onChange={(e) => setStaffForm({...staffForm, email: e.target.value})}
                  />
                </div>
                <div className="form-group">
                  <label className="form-label" htmlFor="staff-password">Password</label>
                  <input 
                    id="staff-password"
                    type="password" 
                    className="form-input" 
                    placeholder="••••••••"
                    required
                    autoComplete="current-password"
                    value={staffForm.password}
                    onChange={(e) => setStaffForm({...staffForm, password: e.target.value})}
                  />
                </div>
                </div>
                <p className="staff-login-hint">
                  Use your authorized institutional account credentials to continue.
                </p>
                <button 
                  type="submit" 
                  className="btn btn-primary btn-lg w-full staff-submit-btn" 
                  disabled={loading}
                >
                  {loading ? <span className="spinner" /> : (
                    <>
                      <UserCheck size={20} />
                      Staff Sign In
                    </>
                  )}
                </button>
              </form>
            )}
          </div>
        </div>
      </div>
    </div>
  );
}
