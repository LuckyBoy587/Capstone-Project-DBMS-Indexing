import { Navigate } from 'react-router-dom';
import StudentPlacement from './StudentPlacement';
import CellPlacement from './CellPlacement';
import { useAuth } from '../context/AuthContext';

export default function PlacementOperations() {
  const { roles = [] } = useAuth();

  if (roles.includes('PLACEMENT_CELL')) {
    return <CellPlacement />;
  }

  if (roles.includes('FACULTY_MENTOR')) {
    return <Navigate to="/applications" replace />;
  }

  return <StudentPlacement />;
}
