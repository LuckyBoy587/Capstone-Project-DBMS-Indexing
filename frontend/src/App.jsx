import { Routes, Route, Navigate } from 'react-router-dom';
import { useAuth } from './context/AuthContext';
import Layout from './components/Layout/Layout';
import Login from './pages/Login';
import Register from './pages/Register';
import GithubCallback from './pages/GithubCallback';
import Dashboard from './pages/Dashboard';
import Profile from './pages/Profile';
import Progress from './pages/Progress';
import Readiness from './pages/Readiness';
import Applications from './pages/Applications';
import StudentApplicationDetails from './pages/StudentApplicationDetails';
import Skills from './pages/Skills';
import Academics from './pages/Academics';
import MentorAcademicEdit from './pages/MentorAcademicEdit';
import PlacementOperations from './pages/PlacementOperations';
import PlacementDriveDetails from './pages/PlacementDriveDetails';

function ProtectedRoute({ children }) {
  const { token } = useAuth();
  if (!token) return <Navigate to="/login" replace />;
  return children;
}

function IndexRoute() {
  const { roles = [] } = useAuth();
  if (roles.includes('STUDENT')) return <Dashboard />;
  if (roles.includes('PLACEMENT_CELL')) return <Navigate to="/placement" replace />;
  if (roles.includes('FACULTY_MENTOR')) return <Navigate to="/applications" replace />; 
  
  // If we have a token but no known roles, don't just redirect to login (loop!)
  // Show a basic landing or profile, or handle the case where roles are still parsing
  return (
    <div className="loading-container">
      <div className="spinner" />
      <span>Redirecting based on your role...</span>
    </div>
  );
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
        <Route path="applications/:id" element={<StudentApplicationDetails />} />
        <Route path="skills" element={<Skills />} />
        <Route path="academics" element={<Academics />} />
        <Route path="academics/students/:studentId" element={<MentorAcademicEdit />} />
        <Route path="placement" element={<PlacementOperations />} />
        <Route path="placement/:id" element={<PlacementDriveDetails />} />
      </Route>
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  );
}
