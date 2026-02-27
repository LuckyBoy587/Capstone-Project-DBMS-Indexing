import { Menu, Bell } from 'lucide-react';
import { useAuth } from '../../context/AuthContext';
import './Header.css';

export default function Header({ onMenuClick }) {
  const { student } = useAuth();

  return (
    <header className="topbar">
      <button className="topbar-menu" onClick={onMenuClick}>
        <Menu size={22} />
      </button>

      <div className="topbar-right">
        <button className="topbar-icon-btn" title="Notifications">
          <Bell size={20} />
        </button>
        <div className="topbar-profile">
          <div className="topbar-avatar">
            {student?.fullName?.charAt(0) || 'S'}
          </div>
        </div>
      </div>
    </header>
  );
}
