import { Routes, Route, Navigate } from 'react-router-dom';
import { useAuth } from './context/AuthContext';
import Layout from './components/Layout/Layout';
import Login from './pages/Login';
import OfficialsLogin from './pages/OfficialsLogin';
import Register from './pages/Register';
import GithubCallback from './pages/GithubCallback';
import Dashboard from './pages/Dashboard';
import Profile from './pages/Profile';
import Progress from './pages/Progress';
import Readiness from './pages/Readiness';
import Applications from './pages/Applications';
import Skills from './pages/Skills';
import PlacementOperations from './pages/PlacementOperations';

function ProtectedRoute({ children }) {
  const { token } = useAuth();
  if (!token) return <Navigate to="/login" replace />;
  return children;
}

function IndexRoute() {
  const { roles = [] } = useAuth();
  if (roles.includes('STUDENT')) return <Dashboard />;
  if (roles.includes('PLACEMENT_CELL')) return <Navigate to="/placement" replace />;
  if (roles.includes('FACULTY_MENTOR')) return <Navigate to="/placement" replace />; // or another mentor page
  return <Navigate to="/login" replace />;
}

export default function App() {
  const { token } = useAuth();

  return (
    <Routes>
      <Route
        path="/login"
        element={token ? <Navigate to="/" replace /> : <Login />}
      />
      <Route
        path="/officials/login"
        element={token ? <Navigate to="/" replace /> : <OfficialsLogin />}
      />
      <Route
        path="/register"
        element={token ? <Navigate to="/" replace /> : <Register />}
      />
      <Route path="/auth/callback" element={<GithubCallback />} />
      <Route
        path="/"
        element={
          <ProtectedRoute>
            <Layout />
          </ProtectedRoute>
        }
      >
        <Route index element={<IndexRoute />} />
        <Route path="profile" element={<Profile />} />
        <Route path="progress" element={<Progress />} />
        <Route path="readiness" element={<Readiness />} />
        <Route path="applications" element={<Applications />} />
        <Route path="skills" element={<Skills />} />
        <Route path="placement" element={<PlacementOperations />} />
      </Route>
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  );
}
