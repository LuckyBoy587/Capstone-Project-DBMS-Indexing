import { useCallback, useEffect, useMemo, useState } from 'react';
import { CheckCircle2, ClipboardList, Eye, MessageSquare, RefreshCw, XCircle } from 'lucide-react';
import { getPendingApprovals, getApprovalDetail, updateApproval } from '../api/placement';
import './Applications.css';

export default function MentorApplications() {
  const [loading, setLoading] = useState(true);
  const [refreshing, setRefreshing] = useState(false);
  const [pending, setPending] = useState([]);
  const [selected, setSelected] = useState(null);
  const [remarks, setRemarks] = useState('');
  const [submittingDecision, setSubmittingDecision] = useState(false);
  const [msg, setMsg] = useState(null);

  const fetchPendingApprovals = useCallback(async (isRefresh = false) => {
    if (isRefresh) {
      setRefreshing(true);
    } else {
      setLoading(true);
    }

    try {
      const { data } = await getPendingApprovals();
      setPending(Array.isArray(data) ? data : []);
    } catch (err) {
      setMsg({ type: 'danger', text: err.response?.data?.message || 'Failed to load pending approvals.' });
    } finally {
      setLoading(false);
      setRefreshing(false);
    }
  }, []);

  useEffect(() => {
    fetchPendingApprovals(false);
  }, [fetchPendingApprovals]);

  const counts = useMemo(() => ({
    pending: pending.length,
  }), [pending]);

  const openApproval = async (applicationId) => {
    try {
      const { data } = await getApprovalDetail(applicationId);
      setSelected(data);
      setRemarks('');
    } catch (err) {
      setMsg({ type: 'danger', text: err.response?.data?.message || 'Failed to load approval details.' });
    }
  };

  const submitDecision = async (decision) => {
    if (!selected?.applicationId) return;

    if (decision === 'reject' && !remarks.trim()) {
      setMsg({ type: 'danger', text: 'Remarks are required to reject an application.' });
      return;
    }

    setSubmittingDecision(true);
    setMsg(null);
    try {
      await updateApproval(selected.applicationId, {
        decision,
        remarks: remarks.trim() || null,
      });

      setMsg({
        type: 'success',
        text: decision === 'approve'
          ? 'Application approved and moved to recruiter pipeline.'
          : 'Application rejected with remarks.',
      });
      setSelected(null);
      setRemarks('');
      fetchPendingApprovals(true);
    } catch (err) {
      setMsg({ type: 'danger', text: err.response?.data?.message || 'Failed to submit mentor decision.' });
    } finally {
      setSubmittingDecision(false);
    }
  };

  if (loading) {
    return (
      <div className="loading-container">
        <div className="spinner spinner-lg" />
        <span>Loading mentor approvals...</span>
      </div>
    );
  }

  return (
    <div className="applications-page">
      <div className="page-header" style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', gap: '1rem' }}>
        <div>
          <h1>Mentor Approvals</h1>
          <p>Review pending student applications for your department.</p>
        </div>
        <button className="btn btn-outline" onClick={() => fetchPendingApprovals(true)} disabled={refreshing}>
          <RefreshCw size={16} className={refreshing ? 'spin-icon' : ''} />
          {refreshing ? 'Refreshing...' : 'Refresh'}
        </button>
      </div>

      <div className="stats-row" style={{ marginBottom: '1rem' }}>
        <div className="stat-card active">
          <div className="stat-icon" style={{ backgroundColor: 'rgba(59,130,246,0.12)', color: '#3b82f6' }}>
            <ClipboardList size={20} />
          </div>
          <div className="stat-info">
            <span className="stat-value">{counts.pending}</span>
            <span className="stat-label">Pending Approvals</span>
          </div>
        </div>
      </div>

      {msg && <div className={`alert alert-${msg.type}`}>{msg.text}</div>}

      {pending.length > 0 ? (
        <div className="apps-grid">
          {pending.map((app) => (
            <div key={app.applicationId} className="app-card card">
              <div className="app-card-header">
                <div className="app-card-company">
                  <div className="app-card-icon">
                    <ClipboardList size={20} />
                  </div>
                  <div>
                    <h3>{app.studentName}</h3>
                    <span className="app-card-id">{app.department || 'Department not available'}</span>
                  </div>
                </div>
                <span className="badge badge-warning">Awaiting Mentor Approval</span>
              </div>

              <div className="app-card-body">
                <div className="app-card-row">
                  <span className="app-card-label">Drive</span>
                  <span className="app-card-value">{app.driveTitle || 'Placement Drive'}</span>
                </div>
                <div className="app-card-row">
                  <span className="app-card-label">Company</span>
                  <span className="app-card-value">{app.companyName}</span>
                </div>
                <div className="app-card-row">
                  <span className="app-card-label">CGPA</span>
                  <span className="app-card-value">{app.cgpa ?? 'N/A'}</span>
                </div>
                <div className="app-card-row">
                  <span className="app-card-label">Readiness</span>
                  <span className="app-card-value">{Number(app.readinessScoreAtApplication || 0).toFixed(1)}</span>
                </div>
              </div>

              <div className="app-card-footer">
                <div />
                <button className="btn btn-ghost btn-sm" onClick={() => openApproval(app.applicationId)}>
                  <Eye size={14} />
                  Review
                </button>
              </div>
            </div>
          ))}
        </div>
      ) : (
        <div className="card">
          <div className="empty-state">
            <ClipboardList />
            <h3>No pending approvals</h3>
            <p>All department applications are already reviewed.</p>
          </div>
        </div>
      )}

      {selected && (
        <div className="modal-overlay" onClick={() => setSelected(null)}>
          <div className="modal modal-lg" onClick={(e) => e.stopPropagation()}>
            <div className="modal-header">
              <h2>Review Application #{selected.applicationId}</h2>
              <button className="btn btn-ghost btn-sm" onClick={() => setSelected(null)}>X</button>
            </div>
            <div className="modal-body" style={{ display: 'grid', gap: '1rem' }}>
              <div className="detail-grid-cols">
                <DetailRow label="Student" value={selected.studentName} />
                <DetailRow label="Department" value={selected.department || 'N/A'} />
                <DetailRow label="Drive" value={selected.driveTitle || 'Placement Drive'} />
                <DetailRow label="Company" value={selected.companyName || 'N/A'} />
                <DetailRow label="CGPA" value={selected.cgpa ?? 'N/A'} />
                <DetailRow label="Readiness" value={Number(selected.readinessScoreAtApplication || 0).toFixed(1)} />
              </div>

              <div className="form-group">
                <label className="form-label">
                  <MessageSquare size={14} /> Remarks
                </label>
                <textarea
                  className="form-input"
                  rows={4}
                  placeholder="Add context for your approval or rejection"
                  value={remarks}
                  onChange={(e) => setRemarks(e.target.value)}
                />
              </div>
            </div>
            <div className="modal-footer" style={{ display: 'flex', justifyContent: 'space-between', gap: '0.75rem' }}>
              <button className="btn btn-outline" onClick={() => setSelected(null)} disabled={submittingDecision}>
                Close
              </button>
              <div style={{ display: 'flex', gap: '0.75rem' }}>
                <button
                  className="btn btn-danger"
                  onClick={() => submitDecision('reject')}
                  disabled={submittingDecision}
                >
                  <XCircle size={16} /> Reject
                </button>
                <button
                  className="btn btn-success"
                  onClick={() => submitDecision('approve')}
                  disabled={submittingDecision}
                >
                  <CheckCircle2 size={16} /> Approve
                </button>
              </div>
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
