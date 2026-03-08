import { useState, useEffect } from 'react';
import { useNavigate, useSearchParams } from 'react-router-dom';
import { GraduationCap, ArrowRight, AlertCircle, Github } from 'lucide-react';
import { GoogleLogin } from '@react-oauth/google';
import { useAuth } from '../context/AuthContext';
import { registerStudent, verifyGoogleToken } from '../api/auth';
import '../pages/Login.css'; // Reuse Login styles

export default function Register() {
  const navigate = useNavigate();
  const [searchParams] = useSearchParams();
  const { login } = useAuth();

  const [error, setError] = useState(searchParams.get('error') || '');
  const [loading, setLoading] = useState(false);

  const [step, setStep] = useState(1);
  const [githubCode, setGithubCode] = useState('');
  const [googleToken, setGoogleToken] = useState('');

  const [formData, setFormData] = useState({
    fullName: '',
    phone: '',
    collegeRollNo: '',
    department: '',
    yearOfStudy: '',
    graduationYear: '',
    cgpa: ''
  });

  const GITHUB_AUTH_URL = "https://github.com/login/oauth/authorize?client_id=Ov23li7BykP39q8BY0gC&scope=read:user,user:email&redirect_uri=http://localhost:5173/auth/callback&state=register";

  useEffect(() => {
    const code = searchParams.get('code');
    console.log(`Code: ${code}`);
    if (code) {
      setGithubCode(code);
      setStep(2);
      // Clean up URL
      window.history.replaceState({}, document.title, "/register");
    }
  }, [searchParams]);

  const handleGithubLogin = () => {
    setError('');
    window.location.href = GITHUB_AUTH_URL;
  };

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData(prev => ({ ...prev, [name]: value }));
  };

  const handleRegister = async (e) => {
    e.preventDefault();
    if (!githubCode || !googleToken) {
      setError('Missing authentication tokens');
      return;
    }
    setLoading(true);
    setError('');
    try {
      const { data } = await registerStudent({
        githubCode,
        googleToken,
        ...formData
      });
      login(data.token, data.student);
      navigate('/', { replace: true });
    } catch (err) {
      setError(err.response?.data?.message || 'Registration failed');
      setLoading(false);
    }
  };

  // For Google Login, since we need ID token and useGoogleLogin hook gives access_token for implicit flow,
  // we can use standard implicit flow but ask for id_token, OR we just use the GoogleLogin component.
  // Let's use useGoogleOAuth code flow or change to use pure GoogleLogin component inline.

  return (
    <div className="login-page">
      <div className="login-bg">
        <div className="login-bg-shape login-bg-shape--1" />
        <div className="login-bg-shape login-bg-shape--2" />
        <div className="login-bg-shape login-bg-shape--3" />
      </div>

      <div className="login-container" style={{ maxWidth: '900px' }}>
        <div className="login-info" style={{ flex: 1 }}>
          <div className="login-info-content">
            <div className="login-brand">
              <div className="login-brand-icon">
                <GraduationCap size={28} />
              </div>
              <h1>ITP System</h1>
            </div>
            <h2>Student Registration</h2>
            <p>
              Link your GitHub and College accounts to track your progress and apply to companies.
            </p>
          </div>
        </div>

        <div className="login-form-panel" style={{ flex: 1.5 }}>
          <div className="login-form" style={{ maxWidth: '100%' }}>
            <div className="login-form-header">
              <h2>Register</h2>
              <p>Step {step} of 3</p>
            </div>

            {error && (
              <div className="alert alert-danger" style={{ marginBottom: '1rem' }}>
                <AlertCircle size={20} className="alert-icon" />
                <span>{error}</span>
              </div>
            )}

            {step === 1 && (
              <div className="login-github-container">
                <button
                  type="button"
                  className="btn btn-primary btn-lg login-github"
                  onClick={handleGithubLogin}
                >
                  <Github size={20} />
                  Connect GitHub Account
                  <ArrowRight size={18} />
                </button>
                <p className="login-help-text mt-3 text-center">
                  Already have an account? <a href="/login">Login here</a>
                </p>
              </div>
            )}

            {step === 2 && (
              <div className="login-github-container" style={{ display: 'flex', flexDirection: 'column', alignItems: 'center' }}>
                <p style={{ marginBottom: '1.5rem', color: 'var(--color-text-secondary)', textAlign: 'center' }}>
                  GitHub connected successfully! Now, please sign in with your college Google account (@skcet.ac.in).
                </p>
                <GoogleLogin
                  onSuccess={async (credentialResponse) => {
                    const token = credentialResponse.credential;
                    setGoogleToken(token);
                    setLoading(true);
                    try {
                      const res = await verifyGoogleToken(token);
                      console.log("Extracted Google Info:", res.data);
                      
                      const { name, rollNo } = res.data;
                      
                      // Auto-fill form data
                      setFormData(prev => ({
                        ...prev,
                        fullName: name || prev.fullName,
                        collegeRollNo: rollNo || prev.collegeRollNo
                      }));
                      
                      setStep(3);
                    } catch (err) {
                      const msg = err.response?.data?.message || 'Google Verification Failed';
                      console.error("Google verify error:", msg);
                      setError(msg);
                    } finally {
                      setLoading(false);
                    }
                  }}
                  onError={() => {
                    setError('Google Login Failed');
                  }}
                  useOneTap={false}
                />
              </div>
            )}

            {step === 3 && (
              <form onSubmit={handleRegister} style={{ display: 'grid', gap: '1rem' }}>
                 <div className="form-group">
                   <label>Full Name</label>
                   <input className="form-control" name="fullName" value={formData.fullName} onChange={handleChange} required />
                 </div>
                 <div className="form-group" style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1rem' }}>
                   <div>
                     <label>Phone Number</label>
                     <input className="form-control" name="phone" value={formData.phone} onChange={handleChange} />
                   </div>
                   <div>
                     <label>Roll Number</label>
                     <input className="form-control" name="collegeRollNo" value={formData.collegeRollNo} readOnly title="Auto-extracted from your college email" />
                   </div>
                 </div>
                 <div className="form-group" style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1rem' }}>
                   <div>
                     <label>Department</label>
                     <input className="form-control" name="department" value={formData.department} onChange={handleChange} required />
                   </div>
                   <div>
                     <label>Year of Study</label>
                     <input type="number" className="form-control" name="yearOfStudy" value={formData.yearOfStudy} onChange={handleChange} required />
                   </div>
                 </div>
                 <div className="form-group" style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1rem' }}>
                   <div>
                     <label>Graduation Year</label>
                     <input type="number" className="form-control" name="graduationYear" value={formData.graduationYear} onChange={handleChange} required />
                   </div>
                   <div>
                     <label>CGPA</label>
                     <input type="number" step="0.01" className="form-control" name="cgpa" value={formData.cgpa} onChange={handleChange} required />
                   </div>
                 </div>
                 <button type="submit" className="btn btn-primary" disabled={loading} style={{ marginTop: '1rem' }}>
                   {loading ? <span className="spinner" /> : 'Complete Registration'}
                 </button>
              </form>
            )}
          </div>
        </div>
      </div>
    </div>
  );
}
