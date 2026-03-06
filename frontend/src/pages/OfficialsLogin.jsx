import { useState } from 'react';
import { useNavigate, Link } from 'react-router-dom';
import { ShieldCheck, Mail, Lock, Loader2, ArrowLeft } from 'lucide-react';
import { loginPlacementCell, loginFacultyMentor } from '../api/auth';
import { useAuth } from '../context/AuthContext';
import './OfficialsLogin.css';

export default function OfficialsLogin() {
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [roleType, setRoleType] = useState('PLACEMENT_CELL'); // 'PLACEMENT_CELL' or 'FACULTY_MENTOR'
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const { login } = useAuth();
  const navigate = useNavigate();

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
    setError('');

    try {
      let res;
      if (roleType === 'PLACEMENT_CELL') {
        res = await loginPlacementCell(email, password);
      } else {
        res = await loginFacultyMentor(email, password);
      }

      const { token, ...userData } = res.data;
      login(token, userData);
      navigate('/placement');
    } catch (err) {
      console.error(err);
      setError(err.response?.data?.message || 'Invalid email or password. Please try again.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="officials-login-container">
      <Link to="/login" className="back-link">
        <ArrowLeft size={16} />
        Student Login
      </Link>

      <div className="officials-login-card">
        <div className="officials-login-header">
          <div className="officials-logo">
            <ShieldCheck size={32} />
          </div>
          <h1>Officials Login</h1>
          <p>Sign in to your staff or placement cell account</p>
        </div>

        <div className="role-selector">
          <button
            type="button"
            className={roleType === 'PLACEMENT_CELL' ? 'active' : ''}
            onClick={() => setRoleType('PLACEMENT_CELL')}
          >
            Placement Cell
          </button>
          <button
            type="button"
            className={roleType === 'FACULTY_MENTOR' ? 'active' : ''}
            onClick={() => setRoleType('FACULTY_MENTOR')}
          >
            Faculty Mentor
          </button>
        </div>

        <form className="officials-login-form" onSubmit={handleSubmit}>
          {error && <div className="alert alert-danger">{error}</div>}

          <div className="form-group">
            <label className="form-label" htmlFor="email">Email Address</label>
            <div className="input-with-icon">
              <Mail className="input-icon" size={18} />
              <input
                id="email"
                type="email"
                className="form-input"
                placeholder="official@skcet.ac.in"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                required
              />
            </div>
          </div>

          <div className="form-group">
            <label className="form-label" htmlFor="password">Password</label>
            <div className="input-with-icon">
              <Lock className="input-icon" size={18} />
              <input
                id="password"
                type="password"
                className="form-input"
                placeholder="••••••••"
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                required
              />
            </div>
          </div>

          <button
            type="submit"
            className="btn btn-primary btn-block"
            disabled={loading}
          >
            {loading ? (
              <>
                <Loader2 className="spin-icon" size={18} />
                Signing in...
              </>
            ) : (
              'Sign In'
            )}
          </button>
        </form>

        <div className="officials-login-footer">
          <p>
            Authorized personnel only. Access is monitored and logged.
          </p>
        </div>
      </div>
    </div>
  );
}
