import StudentPlacement from './StudentPlacement';
import CellPlacement from './CellPlacement';
import { useAuth } from '../context/AuthContext';

export default function PlacementOperations() {
  const { roles = [] } = useAuth();

  if (roles.includes('PLACEMENT_CELL')) {
    return <CellPlacement />;
  }

  return <StudentPlacement />;
}
