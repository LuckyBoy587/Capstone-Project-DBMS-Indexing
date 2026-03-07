import { useAuth } from '../context/AuthContext';
import StudentPlacement from './StudentPlacement';
import OfficialPlacement from './OfficialPlacement';

export default function PlacementOperations() {
  const { roles = [] } = useAuth();

  const isOfficial = roles.includes('PLACEMENT_CELL') ||
                     roles.includes('FACULTY_MENTOR') ||
                     roles.includes('RECRUITER');

  // If the user has any official role, show the official dashboard.
  // Otherwise, if they are just a student, show the student view.
  if (isOfficial) {
    return <OfficialPlacement />;
  }

  return <StudentPlacement />;
}
