import { useEffect, useRef } from 'react';
import { useNavigate, useSearchParams } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import { loginWithGithub } from '../api/auth';
import { AlertCircle, Loader2 } from 'lucide-react';
import './Login.css';

export default function GithubCallback() {
  const [searchParams] = useSearchParams();
  const navigate = useNavigate();
  const { login } = useAuth();
  const effectRan = useRef(false);

  useEffect(() => {
    // Avoid double-running in StrictMode
    if (effectRan.current) return;
    effectRan.current = true;

    const code = searchParams.get('code');
    const state = searchParams.get('state');
    if (!code) {
      navigate('/login?error=No+code+provided+from+GitHub');
      return;
    }
    console.log(`Code: ${code}, State: ${state}`);

    // Branch logic based on the 'state' parameter
    if (state === 'register') {
      navigate(`/register?code=${code}`, { replace: true });
      return;
    }

    const handleCallback = async () => {
      try {
        const base = import.meta.env.BASE_URL.endsWith('/') ? import.meta.env.BASE_URL : import.meta.env.BASE_URL + '/';
        const redirectUri = `${window.location.origin}${base}auth/callback`;
        const { data } = await loginWithGithub(code, redirectUri);
        console.log('GitHub login successful:', data);
        login(data.token, data.student);
        navigate('/', { replace: true });
      } catch (err) {
        console.error('GitHub login failed:', err);
        const msg = err.response?.data?.message || err.response?.data?.error || 'GitHub authentication failed';
        navigate(`/login?error=${encodeURIComponent(msg)}`);
      }
    };

    handleCallback();
  }, [searchParams, navigate, login]);

  return (
    <div className="login-page">
      <div className="login-container" style={{ justifyContent: 'center', alignItems: 'center' }}>
        <div style={{ textAlign: 'center', padding: 'var(--space-12)' }}>
          <Loader2 className="spinner" size={48} style={{ color: 'var(--color-primary)', margin: '0 auto var(--space-6)' }} />
          <h2 style={{ fontSize: 'var(--font-size-xl)', fontWeight: 700, marginBottom: 'var(--space-2)' }}>
            Authenticating with GitHub...
          </h2>
          <p style={{ color: 'var(--color-text-secondary)' }}>
            Please wait while we secure your session.
          </p>
        </div>
      </div>
    </div>
  );
}
