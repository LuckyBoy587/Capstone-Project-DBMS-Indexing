import { NavLink } from 'react-router-dom';
import {
  LayoutDashboard,
  User,
  Code2,
  Gauge,
  Briefcase,
  ClipboardList,
  BookOpen,
  Wrench,
  LogOut,
  GraduationCap,
} from 'lucide-react';
import { useAuth } from '../../context/AuthContext';
import './Sidebar.css';

const studentNavItems = [
  { to: '/',            icon: LayoutDashboard, label: 'Dashboard' },
  { to: '/profile',     icon: User,            label: 'Profile'   },
  { to: '/progress',    icon: Code2,           label: 'Progress'  },
  { to: '/readiness',   icon: Gauge,           label: 'Readiness' },
  { to: '/applications',icon: Briefcase,       label: 'Applications' },
  { to: '/placement',   icon: ClipboardList,   label: 'Placement' },
  { to: '/academics',   icon: BookOpen,        label: 'Academics' },
  { to: '/skills',      icon: Wrench,          label: 'Skills'    },
];

const staffNavItems = [
  { to: '/',            icon: LayoutDashboard, label: 'Dashboard' },
  { to: '/applications',icon: Briefcase,       label: 'Applications' },
  { to: '/placement',   icon: ClipboardList,   label: 'Placement' },
  { to: '/academics',   icon: BookOpen,        label: 'Academics' },
];

const mentorNavItems = [
  { to: '/',            icon: LayoutDashboard, label: 'Dashboard' },
  { to: '/profile',     icon: User,            label: 'Profile'   },
  { to: '/applications',icon: Briefcase,       label: 'Approvals' },
  { to: '/academics',   icon: BookOpen,        label: 'Academics' },
];

export default function Sidebar({ isOpen, onClose }) {
  const { user, roles = [], logout } = useAuth();
  const items = roles.includes('STUDENT')
    ? studentNavItems
    : roles.includes('FACULTY_MENTOR')
      ? mentorNavItems
      : staffNavItems;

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
          {items.map((item) => (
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
              {user?.fullName?.charAt(0) || user?.name?.charAt(0) || 'U'}
            </div>
            <div className="sidebar-user-info">
              <span className="sidebar-user-name">{user?.fullName || user?.name || 'User'}</span>
              <span className="sidebar-user-dept">{user?.department || 'Student'}</span>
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
