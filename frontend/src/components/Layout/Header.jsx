import { Menu, Bell, Moon, Sun } from 'lucide-react';
import { useAuth } from '../../context/AuthContext';
import './Header.css';

export default function Header({ onMenuClick }) {
  const { user, theme, toggleTheme } = useAuth();

  return (
    <header className="topbar">
      <button className="topbar-menu" onClick={onMenuClick}>
        <Menu size={22} />
      </button>

      <div className="topbar-right">
        <button className="topbar-icon-btn" title="Notifications">
          <Bell size={20} />
        </button>
        <button
          className="topbar-icon-btn"
          title={theme === 'dark' ? 'Switch to light mode' : 'Switch to dark mode'}
          aria-label={theme === 'dark' ? 'Switch to light mode' : 'Switch to dark mode'}
          onClick={toggleTheme}
        >
          {theme === 'dark' ? <Sun size={20} /> : <Moon size={20} />}
        </button>
        <div className="topbar-profile">
          <div className="topbar-avatar">
            {user?.fullName?.charAt(0) || user?.name?.charAt(0) || 'U'}
          </div>
        </div>
      </div>
    </header>
  );
}
