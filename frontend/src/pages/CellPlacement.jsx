import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import {
  Briefcase,
  Plus,
  Eye,
  RefreshCw,
  TrendingUp,
  Users,
  CheckCircle,
  X,
  Building,
} from 'lucide-react';
import {
  getPlacementDashboard,
  listPlacementDrives,
  createPlacementDrive,
} from '../api/placement';
import './PlacementOperations.css';

export default function CellPlacement() {
  const navigate = useNavigate();
  const [loading, setLoading] = useState(true);
  const [refreshing, setRefreshing] = useState(false);
  const [message, setMessage] = useState(null);

  const [stats, setStats] = useState(null);
  const [drives, setDrives] = useState([]);
  const [showCreateModal, setShowCreateModal] = useState(false);

  useEffect(() => {
    fetchAll(true);
  }, []);

  async function fetchAll(initialLoad = false) {
    if (initialLoad) setLoading(true);
    else setRefreshing(true);

    try {
      const [statsRes, drivesRes] = await Promise.allSettled([
        getPlacementDashboard(),
        listPlacementDrives(),
      ]);

      setStats(statsRes.status === 'fulfilled' ? statsRes.value.data : null);
      setDrives(
        drivesRes.status === 'fulfilled'
          ? drivesRes.value.data?.content || []
          : []
      );
    } catch (err) {
      console.error(err);
      setMessage({ type: 'danger', text: 'Failed to load placement data.' });
    } finally {
      setLoading(false);
      setRefreshing(false);
    }
  }

  const handleRefresh = () => {
    setMessage(null);
    fetchAll(false);
  };

  if (loading) {
    return (
      <div className="loading-container">
        <div className="spinner spinner-lg" />
        <span>Loading placement dashboard…</span>
      </div>
    );
  }

  return (
    <div className="placement-page">
      <div className="page-header placement-header">
        <div>
          <h1>Placement Dashboard</h1>
          <p>Manage drives, applications, and placement statistics.</p>
        </div>
        <div style={{ display: 'flex', gap: 'var(--space-3)' }}>
          <button className="btn btn-outline" onClick={handleRefresh} disabled={refreshing}>
            <RefreshCw size={16} className={refreshing ? 'spin-icon' : ''} />
            {refreshing ? 'Refreshing…' : 'Refresh'}
          </button>
          <button className="btn btn-primary" onClick={() => setShowCreateModal(true)}>
            <Plus size={16} />
            Create Drive
          </button>
        </div>
      </div>

      {message && <div className={`alert alert-${message.type}`}>{message.text}</div>}

      <div className="stat-grid">
        <StatCard icon={Briefcase} label="Total Drives" value={stats?.totalDrives || 0} tone="blue" />
        <StatCard icon={Users} label="Total Applications" value={stats?.totalApplications || 0} tone="orange" />
        <StatCard icon={CheckCircle} label="Placed Students" value={stats?.totalSelected || 0} tone="green" />
        <StatCard icon={TrendingUp} label="Placement Rate" value={stats?.totalApplications ? `${((stats.totalSelected / stats.totalApplications) * 100).toFixed(1)}%` : '0%'} tone="teal" />
      </div>

      <section className="card">
        <div className="placement-card-header">
          <h3>Active Placement Drives</h3>
          <span className="badge badge-primary">Cell View</span>
        </div>
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Company</th>
                <th>Role</th>
                <th>Stipend</th>
                <th>Deadline</th>
                <th>Status</th>
                <th>Apps</th>
                <th>Action</th>
              </tr>
            </thead>
            <tbody>
              {drives.length ? (
                drives.map((item) => (
                  <tr key={item.driveId}>
                    <td style={{ fontWeight: 600 }}>{item.companyName}</td>
                    <td>{item.title || item.jobRole}</td>
                    <td>{item.stipendRange}</td>
                    <td>{new Date(item.applicationDeadline).toLocaleDateString()}</td>
                    <td>
                      <span className={`badge ${item.isPublished ? 'badge-success' : 'badge-neutral'}`}>
                        {item.status}
                      </span>
                    </td>
                    <td>{item.applicationCount || 0}</td>
                    <td>
                      <button
                        className="btn btn-sm btn-ghost"
                        onClick={() => navigate(`/placement/${item.driveId}`)}
                      >
                        <Eye size={14} />
                        Details
                      </button>
                    </td>
                  </tr>
                ))
              ) : (
                <tr>
                  <td colSpan={7} className="text-muted">No placement drives found.</td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
      </section>

      {/* Placeholder for Create Modal */}
      {showCreateModal && (
        <div className="modal-overlay" onClick={() => setShowCreateModal(false)}>
          <div className="modal" onClick={(e) => e.stopPropagation()} style={{ maxWidth: '600px' }}>
            <div className="modal-header">
              <h2>Create New Placement Drive</h2>
              <button className="btn btn-ghost btn-sm" onClick={() => setShowCreateModal(false)}>
                <X size={18} />
              </button>
            </div>
            <div className="modal-body">
              <p>Drive creation form will be implemented here.</p>
            </div>
            <div className="modal-footer">
              <button className="btn btn-outline" onClick={() => setShowCreateModal(false)}>Cancel</button>
              <button className="btn btn-primary" onClick={() => setShowCreateModal(false)}>Create</button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}

function StatCard({ icon: Icon, label, value, tone }) {
  return (
    <div className="stat-card">
      <div className={`stat-icon ${tone}`}>
        <Icon size={22} />
      </div>
      <div className="stat-content">
        <div className="stat-label">{label}</div>
        <div className="stat-value">{value}</div>
      </div>
    </div>
  );
}
