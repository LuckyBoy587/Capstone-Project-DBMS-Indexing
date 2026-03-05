import { NavLink } from 'react-router-dom';
import {
  LayoutDashboard,
  User,
  Code2,
  Gauge,
  Briefcase,
  ClipboardList,
  Wrench,
  LogOut,
  GraduationCap,
} from 'lucide-react';
import { useAuth } from '../../context/AuthContext';
import './Sidebar.css';

const navItems = [
  { to: '/',            icon: LayoutDashboard, label: 'Dashboard' },
  { to: '/profile',     icon: User,            label: 'Profile'   },
  { to: '/progress',    icon: Code2,           label: 'Progress'  },
  { to: '/readiness',   icon: Gauge,           label: 'Readiness' },
  { to: '/applications',icon: Briefcase,       label: 'Applications' },
  { to: '/placement',   icon: ClipboardList,   label: 'Placement' },
  { to: '/skills',      icon: Wrench,          label: 'Skills'    },
];

export default function Sidebar({ isOpen, onClose }) {
  const { student, logout } = useAuth();

  return (
    <>
      {isOpen && <div className="sidebar-overlay" onClick={onClose} />}
      <aside className={`sidebar ${isOpen ? 'sidebar--open' : ''}`}>
        {/* Brand */}
        <div className="sidebar-brand">
          <div className="sidebar-logo">
            <GraduationCap size={24} />
          </div>
          <div>
            <h1 className="sidebar-title">ITP System</h1>
            <p className="sidebar-subtitle">Training & Placement</p>
          </div>
        </div>

        {/* Navigation */}
        <nav className="sidebar-nav">
          {navItems.map((item) => (
            <NavLink
              key={item.to}
              to={item.to}
              end={item.to === '/'}
              className={({ isActive }) =>
                `sidebar-link ${isActive ? 'sidebar-link--active' : ''}`
              }
              onClick={onClose}
            >
              <item.icon size={20} />
              <span>{item.label}</span>
            </NavLink>
          ))}
        </nav>

        {/* User section */}
        <div className="sidebar-footer">
          <div className="sidebar-user">
            <div className="sidebar-avatar">
              {student?.fullName?.charAt(0) || 'S'}
            </div>
            <div className="sidebar-user-info">
              <span className="sidebar-user-name">{student?.fullName || 'Student'}</span>
              <span className="sidebar-user-dept">{student?.department || ''}</span>
            </div>
          </div>
          <button className="sidebar-logout" onClick={logout} title="Logout">
            <LogOut size={18} />
          </button>
        </div>
      </aside>
    </>
  );
}
