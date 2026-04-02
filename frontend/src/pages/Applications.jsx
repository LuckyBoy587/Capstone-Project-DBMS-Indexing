import { useState, useEffect, useCallback } from 'react';
import {
  Briefcase,
  Plus,
  ChevronLeft,
  ChevronRight,
  Building2,
  CheckCircle2,
  XCircle,
  AlertCircle,
  Send,
  Eye,
  X,
} from 'lucide-react';
import { useNavigate } from 'react-router-dom';
import { getApplications, createApplication, getApplicationRoundProgress } from '../api/student';
import { useAuth } from '../context/AuthContext';
import CellApplications from './CellApplications';
import MentorApplications from './MentorApplications';
import './Applications.css';

const STATUS_CONFIG = {
  pending_mentor_approval: { label: 'Awaiting Mentor', badge: 'badge-warning', icon: AlertCircle },
  approved_by_mentor: { label: 'Mentor Approved', badge: 'badge-success', icon: CheckCircle2 },
  applied:      { label: 'Applied',      badge: 'badge-info',    icon: Send },
  shortlisted:  { label: 'Shortlisted',  badge: 'badge-warning', icon: AlertCircle },
  interviewed:  { label: 'Interviewed',  badge: 'badge-primary', icon: Eye },
  selected:     { label: 'Selected',     badge: 'badge-success', icon: CheckCircle2 },
  rejected:     { label: 'Rejected',     badge: 'badge-danger',  icon: XCircle },
};

export default function Applications() {
  const { roles = [] } = useAuth();
  
  if (roles.includes('PLACEMENT_CELL')) {
    return <CellApplications />;
  }

  if (roles.includes('FACULTY_MENTOR')) {
    return <MentorApplications />;
  }

  return <StudentApplications />;
}

function StudentApplications() {
  const navigate = useNavigate();
  const [loading, setLoading] = useState(true);
  const [page, setPage] = useState(0);
  const [apps, setApps] = useState(null);
  const [showApply, setShowApply] = useState(false);
  const [roundProgressByApp, setRoundProgressByApp] = useState({});
  const [applyForm, setApplyForm] = useState({ driveId: '' });
  const [applying, setApplying] = useState(false);
  const [msg, setMsg] = useState(null);

  const fetchApps = useCallback(async (p = 0) => {
    setLoading(true);
    try {
      const { data } = await getApplications(p, 10);
      setApps(data);

      const applications = data?.content || [];
      const progressResults = await Promise.allSettled(
        applications.map(async (application) => {
          const progressResponse = await getApplicationRoundProgress(application.applicationId);
          return [application.applicationId, progressResponse.data || []];
        })
      );

      const progressMap = {};
      progressResults.forEach((result) => {
        if (result.status === 'fulfilled') {
          const [applicationId, progress] = result.value;
          progressMap[applicationId] = progress;
        }
      });
      setRoundProgressByApp(progressMap);
    } catch (err) {
      console.error(err);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    fetchApps(page);
  }, [page, fetchApps]);

  const handleApply = async (e) => {
    e.preventDefault();
    setApplying(true);
    setMsg(null);
    try {
      await createApplication(Number(applyForm.driveId));
      setMsg({ type: 'success', text: 'Application submitted successfully!' });
      setShowApply(false);
      setApplyForm({ driveId: '' });
      fetchApps(page);
    } catch (err) {
      const text =
        err.response?.data?.message ||
        'Failed to submit application. Check eligibility.';
      setMsg({ type: 'danger', text });
    } finally {
      setApplying(false);
    }
  };

  const handleViewDetail = (id) => {
    navigate(`/applications/${id}`);
  };

  if (loading && !apps) {
    return (
      <div className="loading-container">
        <div className="spinner spinner-lg" />
        <span>Loading applications…</span>
      </div>
    );
  }

  const records = apps?.content || [];

  return (
    <div className="applications-page">
      <div className="page-header" style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', flexWrap: 'wrap', gap: '1rem' }}>
        <div>
          <h1>My Applications</h1>
          <p>Track your job applications and status</p>
        </div>
        <button className="btn btn-primary" onClick={() => setShowApply(true)}>
          <Plus size={16} />
          Apply to Drive
        </button>
      </div>

      {msg && (
        <div className={`alert alert-${msg.type}`}>
          {msg.text}
        </div>
      )}

      {/* Applications Grid */}
      {records.length > 0 ? (
        <>
          <div className="staps-grid">
            {records.map((app) => {
              const cfg = STATUS_CONFIG[app.status?.toLowerCase()] || STATUS_CONFIG.applied;
              const StatusIcon = cfg.icon;
              return (
                <div key={app.applicationId} className="stapp-card card">
                  <div className="stapp-card-header">
                    <div className="stapp-card-company">
                      <div className="stapp-card-icon">
                        <Building2 size={20} />
                      </div>
                      <div>
                        <h3>{app.companyName}</h3>
                        <span className="stapp-card-id">{app.driveTitle || 'Placement Drive'}</span>
                      </div>
                    </div>
                  </div>

                  <div className="stapp-card-body">
                    <div className="stapp-card-row">
                      <span className="stapp-card-label">Readiness at Apply</span>
                      <span className="stapp-card-value">
                        {parseFloat(app.readinessScoreAtApplication).toFixed(1)}
                      </span>
                    </div>
                    <div className="stapp-card-row">
                      <span className="stapp-card-label">Applied</span>
                      <span className="stapp-card-value">
                        {new Date(app.appliedAt).toLocaleDateString()}
                      </span>
                    </div>
                    <div className="stapp-card-row">
                      <span className="stapp-card-label">Last Updated</span>
                      <span className="stapp-card-value">
                        {new Date(app.updatedAt).toLocaleDateString()}
                      </span>
                    </div>
                    {app.notes && (
                      <div className="stapp-card-notes">
                        <span className="stapp-card-label">Notes</span>
                        <p>{app.notes}</p>
                      </div>
                    )}

                    {roundProgressByApp[app.applicationId]?.length > 0 && (
                      <div className="stapp-card-notes">
                        <span className="stapp-card-label">Round Progress</span>
                        <div style={{ display: 'flex', flexDirection: 'column', gap: '0.5rem' }}>
                          {roundProgressByApp[app.applicationId].slice(0, 3).map((round) => (
                            <div key={round.roundId} style={{ display: 'flex', justifyContent: 'space-between', gap: '0.75rem', alignItems: 'center' }}>
                              <span>{round.roundName}</span>
                              <span
                                className={`badge ${round.status === 'cleared' ? 'badge-success' : round.status === 'rejected' ? 'badge-danger' : 'badge-warning'}`}
                              >
                                {round.status}
                              </span>
                            </div>
                          ))}
                        </div>
                      </div>
                    )}
                  </div>

                  <div className="stapp-card-footer">
                    <span className={`badge ${cfg.badge}`}>
                      <StatusIcon size={12} />
                      {cfg.label}
                    </span>
                    <button
                      className="btn btn-ghost btn-sm"
                      onClick={() => handleViewDetail(app.applicationId)}
                    >
                      <Eye size={14} />
                      View Details
                    </button>
                  </div>
                </div>
              );
            })}
          </div>

          {apps?.totalPages > 1 && (
            <div className="pagination">
              <button
                onClick={() => setPage(Math.max(0, page - 1))}
                disabled={page === 0}
              >
                <ChevronLeft size={16} />
              </button>
              <span className="pagination-info">
                Page {page + 1} of {apps.totalPages}
              </span>
              <button
                onClick={() => setPage(Math.min(apps.totalPages - 1, page + 1))}
                disabled={page >= apps.totalPages - 1}
              >
                <ChevronRight size={16} />
              </button>
            </div>
          )}
        </>
      ) : (
        <div className="card">
          <div className="empty-state">
            <Briefcase />
            <h3>No applications yet</h3>
            <p>Apply to companies to start your placement journey.</p>
            <button className="btn btn-primary" onClick={() => setShowApply(true)} style={{ marginTop: '1rem' }}>
              <Plus size={16} />
              Apply Now
            </button>
          </div>
        </div>
      )}

      {/* Apply Modal */}
      {showApply && (
        <div className="modal-overlay" onClick={() => setShowApply(false)}>
          <div className="modal" onClick={(e) => e.stopPropagation()}>
            <div className="modal-header">
              <h2>Apply to Placement Drive</h2>
              <button className="btn btn-ghost btn-sm" onClick={() => setShowApply(false)}>
                <X size={18} />
              </button>
            </div>
            <form onSubmit={handleApply}>
              <div className="modal-body">
                <div className="form-group">
                  <label className="form-label">Drive ID</label>
                  <input
                    type="number"
                    className="form-input"
                    placeholder="Enter drive ID (e.g., 1, 2, 3)"
                    value={applyForm.driveId}
                    onChange={(e) => setApplyForm({ driveId: e.target.value })}
                    required
                    min={1}
                  />
                  <span className="form-hint">
                    Check "Placement" tab for available drive IDs.
                  </span>
                </div>
              </div>
              <div className="modal-footer">
                <button
                  type="button"
                  className="btn btn-outline"
                  onClick={() => setShowApply(false)}
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  className="btn btn-primary"
                  disabled={applying || !applyForm.driveId}
                >
                  {applying ? (
                    <>
                      <span className="spinner" />
                      Applying…
                    </>
                  ) : (
                    <>
                      <Send size={16} />
                      Submit Application
                    </>
                  )}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
