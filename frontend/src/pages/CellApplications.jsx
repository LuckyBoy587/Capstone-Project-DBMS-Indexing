import { useState, useEffect, useCallback } from 'react';
import {
  Search,
  ChevronLeft,
  ChevronRight,
  Building2,
  CheckCircle2,
  XCircle,
  AlertCircle,
  Eye,
  X,
  RefreshCw,
  Filter,
} from 'lucide-react';
import { listPlacementDrives, getApplicationsByDrive, updateApplicationStatus } from '../api/placement';
import './Applications.css';

const STATUS_CONFIG = {
  applied:      { label: 'Applied',      badge: 'badge-info',    icon: RefreshCw },
  shortlisted:  { label: 'Shortlisted',  badge: 'badge-warning', icon: AlertCircle },
  interviewed:  { label: 'Interviewed',  badge: 'badge-primary', icon: Eye },
  selected:     { label: 'Selected',     badge: 'badge-success', icon: CheckCircle2 },
  rejected:     { label: 'Rejected',     badge: 'badge-danger',  icon: XCircle },
};

export default function CellApplications() {
  const [loading, setLoading] = useState(true);
  const [drives, setDrives] = useState([]);
  const [selectedDriveId, setSelectedDriveId] = useState('');
  const [page, setPage] = useState(0);
  const [appsData, setAppsData] = useState(null);
  
  const [showDetail, setShowDetail] = useState(null);
  const [updating, setUpdating] = useState(false);
  const [msg, setMsg] = useState(null);

  // Fetch all drives for the dropdown
  useEffect(() => {
    const fetchDrives = async () => {
      try {
        const { data } = await listPlacementDrives();
        setDrives(data.content || []);
        if (data.content?.length > 0) {
          setSelectedDriveId(data.content[0].driveId);
        }
      } catch (err) {
        console.error('Failed to fetch drives', err);
      }
    };
    fetchDrives();
  }, []);

  const fetchApps = useCallback(async (driveId, p = 0) => {
    if (!driveId) return;
    setLoading(true);
    try {
      const { data } = await getApplicationsByDrive(driveId, null, p, 10);
      setAppsData(data);
    } catch (err) {
      console.error(err);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    if (selectedDriveId) {
      fetchApps(selectedDriveId, page);
    }
  }, [selectedDriveId, page, fetchApps]);

  const handleUpdateStatus = async (id, newStatus) => {
    setUpdating(true);
    setMsg(null);
    try {
      await updateApplicationStatus(id, newStatus, 'Status updated by Placement Cell');
      setMsg({ type: 'success', text: `Application ${newStatus} successfully.` });
      // Refresh current page
      fetchApps(selectedDriveId, page);
      setShowDetail(null);
    } catch (err) {
      setMsg({ type: 'danger', text: 'Failed to update status.' });
    } finally {
      setUpdating(false);
    }
  };

  if (!selectedDriveId && loading) {
    return (
      <div className="loading-container">
        <div className="spinner spinner-lg" />
        <span>Loading placement data…</span>
      </div>
    );
  }

  const records = appsData?.content || [];

  return (
    <div className="applications-page">
      <div className="page-header" style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: '1rem' }}>
        <div>
          <h1>Application Management</h1>
          <p>Review and verify student applications for placement drives.</p>
        </div>
        
        <div className="form-group" style={{ margin: 0, minWidth: '250px' }}>
          <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem', background: 'white', padding: '0.5rem', borderRadius: 'var(--radius-md)', border: '1px solid var(--color-border)' }}>
            <Filter size={18} style={{ color: 'var(--color-text-secondary)' }} />
            <select 
              value={selectedDriveId} 
              onChange={(e) => { setSelectedDriveId(e.target.value); setPage(0); }}
              style={{ border: 'none', outline: 'none', width: '100%', fontSize: 'var(--font-size-sm)', fontWeight: 600 }}
            >
              <option value="">Select a Drive</option>
              {drives.map(d => (
                <option key={d.driveId} value={d.driveId}>{d.companyName} - {d.title || d.jobRole}</option>
              ))}
            </select>
          </div>
        </div>
      </div>

      {msg && <div className={`alert alert-${msg.type}`}>{msg.text}</div>}

      {records.length > 0 ? (
        <>
          <div className="apps-grid">
            {records.map((app) => {
              const cfg = STATUS_CONFIG[app.status?.toLowerCase()] || STATUS_CONFIG.applied;
              const StatusIcon = cfg.icon;
              return (
                <div key={app.applicationId} className="app-card card">
                  <div className="app-card-header">
                    <div className="app-card-company">
                      <div className="app-card-icon">
                        <Building2 size={20} />
                      </div>
                      <div>
                        <h3>{app.studentName}</h3>
                        <span className="app-card-id">ID: {app.studentId}</span>
                      </div>
                    </div>
                    <span className={`badge ${cfg.badge}`}>
                      <StatusIcon size={12} />
                      {cfg.label}
                    </span>
                  </div>

                  <div className="app-card-body">
                    <div className="app-card-row">
                      <span className="app-card-label">Readiness Score</span>
                      <span className="app-card-value">{parseFloat(app.readinessScoreAtApplication).toFixed(1)}</span>
                    </div>
                    <div className="app-card-row">
                      <span className="app-card-label">Applied On</span>
                      <span className="app-card-value">{new Date(app.appliedAt).toLocaleDateString()}</span>
                    </div>
                    {app.notes && (
                      <div className="app-card-notes">
                        <span className="app-card-label">Notes</span>
                        <p>{app.notes}</p>
                      </div>
                    )}
                  </div>

                  <div className="app-card-footer" style={{ display: 'flex', gap: '0.5rem' }}>
                    <button className="btn btn-ghost btn-sm" onClick={() => setShowDetail(app)} style={{ flex: 1 }}>
                      <Eye size={14} /> View Details
                    </button>
                    {app.status === 'APPLIED' && (
                      <button 
                        className="btn btn-primary btn-sm" 
                        onClick={() => handleUpdateStatus(app.applicationId, 'SHORTLISTED')}
                        disabled={updating}
                      >
                        Shortlist
                      </button>
                    )}
                  </div>
                </div>
              );
            })}
          </div>

          {appsData?.totalPages > 1 && (
            <div className="pagination">
              <button onClick={() => setPage(Math.max(0, page - 1))} disabled={page === 0}>
                <ChevronLeft size={16} />
              </button>
              <span className="pagination-info">Page {page + 1} of {appsData.totalPages}</span>
              <button onClick={() => setPage(Math.min(appsData.totalPages - 1, page + 1))} disabled={page >= appsData.totalPages - 1}>
                <ChevronRight size={16} />
              </button>
            </div>
          )}
        </>
      ) : (
        <div className="card">
          <div className="empty-state">
            <Search size={48} style={{ color: 'var(--color-text-muted)', marginBottom: '1rem' }} />
            <h3>No applications found</h3>
            <p>{selectedDriveId ? 'No students have applied for this drive yet.' : 'Select a drive to view applications.'}</p>
          </div>
        </div>
      )}

      {showDetail && (
        <div className="modal-overlay" onClick={() => setShowDetail(null)}>
          <div className="modal" onClick={(e) => e.stopPropagation()}>
            <div className="modal-header">
              <h2>Application Review</h2>
              <button className="btn btn-ghost btn-sm" onClick={() => setShowDetail(null)}><X size={18} /></button>
            </div>
            <div className="modal-body">
              <div className="detail-grid">
                <DetailRow label="Student Name" value={showDetail.studentName} />
                <DetailRow label="Student ID" value={showDetail.studentId} />
                <DetailRow label="Drive" value={showDetail.driveTitle || 'Placement Drive'} />
                <DetailRow label="Company" value={showDetail.companyName} />
                <DetailRow label="Status" value={<span className={`badge ${STATUS_CONFIG[showDetail.status?.toLowerCase()]?.badge || 'badge-neutral'}`}>{showDetail.status}</span>} />
                <DetailRow label="Readiness Score" value={parseFloat(showDetail.readinessScoreAtApplication).toFixed(1)} />
                <DetailRow label="Applied At" value={new Date(showDetail.appliedAt).toLocaleString()} />
              </div>
              
              <div style={{ marginTop: '1.5rem' }}>
                <h4 style={{ marginBottom: '0.75rem', fontSize: 'var(--font-size-sm)' }}>Actions</h4>
                <div style={{ display: 'flex', gap: '0.75rem', flexWrap: 'wrap' }}>
                  <button 
                    className="btn btn-outline btn-sm" 
                    onClick={() => handleUpdateStatus(showDetail.applicationId, 'SHORTLISTED')}
                    disabled={updating || showDetail.status === 'SHORTLISTED'}
                  >
                    Shortlist
                  </button>
                  <button 
                    className="btn btn-primary btn-sm" 
                    onClick={() => handleUpdateStatus(showDetail.applicationId, 'SELECTED')}
                    disabled={updating || showDetail.status === 'SELECTED'}
                  >
                    Mark Selected
                  </button>
                  <button 
                    className="btn btn-danger btn-sm" 
                    onClick={() => handleUpdateStatus(showDetail.applicationId, 'REJECTED')}
                    disabled={updating || showDetail.status === 'REJECTED'}
                  >
                    Reject
                  </button>
                </div>
              </div>
            </div>
            <div className="modal-footer">
              <button className="btn btn-outline" onClick={() => setShowDetail(null)}>Close</button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}

function DetailRow({ label, value }) {
  return (
    <div className="detail-row">
      <span className="detail-label">{label}</span>
      <span className="detail-value">{value}</span>
    </div>
  );
}
