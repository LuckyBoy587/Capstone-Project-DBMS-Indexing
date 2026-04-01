import { useEffect, useMemo, useRef, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import {
  ArrowLeft,
  CalendarDays,
  Clock3,
  ChevronDown,
  Plus,
  Check,
  Users,
  X,
  Circle,
  CheckCircle2,
  AlertCircle,
  Building2,
  MapPin,
  Download,
  Megaphone,
} from 'lucide-react';
import {
  addDriveRound,
  getDriveApplicationRoundProgress,
  getPlacementDrive,
  getApplicationsByDrive,
  listDriveRounds,
  closePlacementDrive,
} from '../api/placement';
import { useAuth } from '../context/AuthContext';
import { formatDepartmentCsv, loadDepartmentCatalog } from '../utils/departments';
import './PlacementDriveDetails.css';

const ROUND_TYPES = [
  'APTITUDE',
  'CODING',
  'TECHNICAL_INTERVIEW',
  'HR_INTERVIEW',
  'GROUP_DISCUSSION',
  'OTHER',
];

function roundDisplay(type) {
  return String(type || '')
    .toLowerCase()
    .split('_')
    .map((part) => part.charAt(0).toUpperCase() + part.slice(1))
    .join(' ');
}

function formatStageLabel(status) {
  return String(status || '')
    .replace('_', ' ')
    .replace(/\b\w/g, (ch) => ch.toUpperCase());
}

export default function PlacementDriveDetails() {
  const { id } = useParams();
  const navigate = useNavigate();
  const { roles = [] } = useAuth();

  const [loading, setLoading] = useState(true);
  const [drive, setDrive] = useState(null);
  const [rounds, setRounds] = useState([]);
  const [roundProgressRows, setRoundProgressRows] = useState([]);
  const [appStats, setAppStats] = useState({ total: 0, applied: 0, shortlisted: 0, interviewed: 0, selected: 0 });
  const [error, setError] = useState('');
  const [showAddRound, setShowAddRound] = useState(false);
  const [savingRound, setSavingRound] = useState(false);
  const [closingDrive, setClosingDrive] = useState(false);
  const [departmentCatalog, setDepartmentCatalog] = useState({
    departments: [],
    byCode: new Map(),
    byLookupKey: new Map(),
  });
  const [form, setForm] = useState({
    roundName: '',
    roundType: 'APTITUDE',
    venueOrLink: '',
    scheduledDate: '',
    scheduledTime: '',
    roundOrder: '',
    instructions: '',
    notifyStudents: true,
  });

  useEffect(() => {
    if (!roles.includes('PLACEMENT_CELL')) {
      navigate('/placement');
      return;
    }

    let active = true;

    async function load() {
      setLoading(true);
      setError('');
      try {
        const [driveRes, roundsRes, progressRes, totalRes, appliedRes, shortlistedRes, interviewedRes, selectedRes] = await Promise.all([
          getPlacementDrive(id),
          listDriveRounds(id),
          getDriveApplicationRoundProgress(id),
          getApplicationsByDrive(id, undefined, 0, 1),
          getApplicationsByDrive(id, 'applied', 0, 1),
          getApplicationsByDrive(id, 'shortlisted', 0, 1),
          getApplicationsByDrive(id, 'interviewed', 0, 1),
          getApplicationsByDrive(id, 'selected', 0, 1),
        ]);

        if (!active) return;

        setDrive(driveRes.data);
        setRounds((roundsRes.data || []).slice().sort((a, b) => (a.roundOrder ?? 0) - (b.roundOrder ?? 0)));
        setRoundProgressRows(progressRes.data || []);

        const total = Number(totalRes.data?.totalElements || 0);
        setAppStats({
          total,
          applied: Number(appliedRes.data?.totalElements || 0),
          shortlisted: Number(shortlistedRes.data?.totalElements || 0),
          interviewed: Number(interviewedRes.data?.totalElements || 0),
          selected: Number(selectedRes.data?.totalElements || 0),
        });
      } catch (err) {
        if (!active) return;
        setError(err?.response?.data?.message || 'Failed to load drive details.');
      } finally {
        if (active) setLoading(false);
      }
    }

    load();
    return () => {
      active = false;
    };
  }, [id, navigate, roles]);

  useEffect(() => {
    let isMounted = true;

    async function fetchDepartmentCatalog() {
      try {
        const catalog = await loadDepartmentCatalog();
        if (!isMounted) return;
        setDepartmentCatalog(catalog);
      } catch (err) {
        console.error(err);
      }
    }

    fetchDepartmentCatalog();
    return () => {
      isMounted = false;
    };
  }, []);

  const roundMetaById = useMemo(() => {
    const map = new Map();
    roundProgressRows.forEach((row) => {
      (row.rounds || []).forEach((r) => {
        const key = r.roundId;
        if (!map.has(key)) {
          map.set(key, {
            total: 0,
            cleared: 0,
            rejected: 0,
            in_review: 0,
          });
        }
        const item = map.get(key);
        item.total += 1;
        const normalized = String(r.status || 'in_review').toLowerCase();
        if (normalized === 'cleared') item.cleared += 1;
        else if (normalized === 'rejected') item.rejected += 1;
        else item.in_review += 1;
      });
    });
    return map;
  }, [roundProgressRows]);

  const avgReadiness = useMemo(() => {
    const values = (roundProgressRows || [])
      .map((row) => Number(row.application?.readinessScoreAtApplication || 0))
      .filter((v) => Number.isFinite(v));
    if (!values.length) return '0.0';
    const sum = values.reduce((acc, v) => acc + v, 0);
    return (sum / values.length).toFixed(1);
  }, [roundProgressRows]);

  const conversion = useMemo(() => {
    if (!appStats.total) return '0';
    return ((appStats.selected / appStats.total) * 100).toFixed(0);
  }, [appStats]);

  async function handleAddRound(e) {
    e.preventDefault();
    setSavingRound(true);
    try {
      const scheduledAt =
        form.scheduledDate && form.scheduledTime
          ? `${form.scheduledDate}T${form.scheduledTime}:00`
          : null;

      await addDriveRound(id, {
        roundName: form.roundName,
        roundType: form.roundType,
        roundOrder: form.roundOrder ? Number(form.roundOrder) : null,
        scheduledAt,
        venueOrLink: form.venueOrLink || null,
        instructions: form.instructions || null,
      });

      const roundsRes = await listDriveRounds(id);
      setRounds((roundsRes.data || []).slice().sort((a, b) => (a.roundOrder ?? 0) - (b.roundOrder ?? 0)));
      setShowAddRound(false);
      setForm({
        roundName: '',
        roundType: 'APTITUDE',
        venueOrLink: '',
        scheduledDate: '',
        scheduledTime: '',
        roundOrder: '',
        instructions: '',
        notifyStudents: true,
      });
    } catch (err) {
      setError(err?.response?.data?.message || 'Failed to add round.');
    } finally {
      setSavingRound(false);
    }
  }

  async function handleCloseDrive() {
    setClosingDrive(true);
    try {
      const response = await closePlacementDrive(id);
      setDrive(response.data);
    } catch (err) {
      setError(err?.response?.data?.message || 'Failed to close drive.');
    } finally {
      setClosingDrive(false);
    }
  }

  if (loading) {
    return (
      <div className="loading-container">
        <div className="spinner spinner-lg" />
        <span>Loading placement drive…</span>
      </div>
    );
  }

  if (!drive) {
    return (
      <div className="card">
        <h2>Drive Not Found</h2>
        <p className="text-muted" style={{ marginTop: '0.5rem' }}>{error || 'This drive is unavailable.'}</p>
        <button className="btn btn-outline" style={{ marginTop: '1rem' }} onClick={() => navigate('/placement')}>
          Back to Placement
        </button>
      </div>
    );
  }

  return (
    <div className="drive-details-page">
      <div className="drive-details-topbar">
        <button className="btn btn-ghost btn-sm" onClick={() => navigate('/placement')}>
          <ArrowLeft size={16} /> Back
        </button>
        {error && <span className="text-muted">{error}</span>}
      </div>

      <section className="drive-hero card">
        <div className="drive-hero-main">
          <div className="drive-breadcrumb">Placement &gt; Drives &gt; {drive.companyName}</div>
          <h1>{drive.title || drive.jobRole || 'Placement Drive'}</h1>
          <div className="drive-hero-meta">
            <span><CalendarDays size={14} /> {formatDate(drive.applicationDeadline)}</span>
            <span><Building2 size={14} /> {drive.stipendRange || 'N/A'}</span>
            <span><Users size={14} /> {appStats.total} Candidates</span>
            <span className={`badge ${String(drive.status || '').toLowerCase() === 'published' ? 'badge-success' : 'badge-neutral'}`}>{drive.status}</span>
          </div>
          <p className="text-muted" style={{ marginTop: '0.5rem' }}>
            Allowed Departments: {formatDepartmentCsv(drive.allowedDepartmentsCsv, departmentCatalog)}
          </p>
        </div>

        <div className="drive-hero-actions">
          <button className="btn btn-outline btn-sm" onClick={() => setShowAddRound(true)}>
            <Plus size={14} /> Add Round
          </button>
          <button className="btn btn-danger btn-sm" onClick={handleCloseDrive} disabled={closingDrive}>
            {closingDrive ? 'Closing…' : 'Close Drive'}
          </button>
        </div>
      </section>

      <section className="drive-layout">
        <div className="drive-main card-flat">
          <div className="drive-section-head">
            <h2>Selection Rounds Timeline</h2>
            <button className="btn btn-ghost btn-sm">
              <Clock3 size={14} /> View Activity Log
            </button>
          </div>

          {rounds.length > 0 ? (
            <div className="round-timeline">
              {rounds.map((round, idx) => {
                const meta = roundMetaById.get(round.roundId) || { total: 0, cleared: 0, rejected: 0, in_review: 0 };
                const status = meta.in_review > 0 ? 'ongoing' : meta.total > 0 ? 'completed' : 'upcoming';
                return (
                  <article key={round.roundId} className="round-item">
                    <div className="round-track">
                      <span className={`round-dot ${status}`}>
                        {status === 'completed' ? <CheckCircle2 size={14} /> : status === 'ongoing' ? <AlertCircle size={14} /> : <Circle size={10} />}
                      </span>
                      {idx < rounds.length - 1 && <span className="round-line" />}
                    </div>

                    <div className={`round-card ${status}`}>
                      <div className="round-top">
                        <div>
                          <div className="round-header-tags">
                            <span className={`round-state ${status}`}>{formatStageLabel(status)}</span>
                            <span className="round-tag">Round {round.roundOrder ?? idx + 1}</span>
                          </div>
                          <h3>{round.roundName}</h3>
                        </div>
                      </div>

                      <div className="round-meta">
                        <span>{roundDisplay(round.roundType)}</span>
                        <span><Clock3 size={13} /> {formatDateTime(round.scheduledAt) || 'TBA'}</span>
                        <span><MapPin size={13} /> {round.venueOrLink || 'TBA'}</span>
                      </div>

                      {round.instructions && <p className="round-notes">{round.instructions}</p>}

                      {status === 'ongoing' && (
                        <div className="round-actions-row">
                          <label className="round-action-check">
                            <input type="checkbox" checked readOnly />
                            <span>Notify Students</span>
                          </label>
                          <button type="button" className="btn btn-primary btn-sm" disabled>
                            <Check size={13} /> Mark as Completed
                          </button>
                        </div>
                      )}

                      <div className="round-foot">
                        <span>Scheduled for {formatDate(round.scheduledAt)} • Progress: {meta.cleared} cleared • {meta.in_review} in review • {meta.rejected} rejected</span>
                      </div>
                    </div>
                  </article>
                );
              })}
              <button type="button" className="round-add-inline" onClick={() => setShowAddRound(true)}>
                <Plus size={14} /> Add Round
              </button>
            </div>
          ) : (
            <div className="empty-rounds">
              <p>No rounds added yet for this drive.</p>
              <button className="btn btn-primary btn-sm" onClick={() => setShowAddRound(true)}>
                <Plus size={14} /> Add First Round
              </button>
            </div>
          )}
        </div>

        <aside className="drive-sidebar">
          <div className="card-flat side-block">
            <h3>Applicants</h3>
            <div className="side-kpis">
              <KpiRow label="Applied" value={appStats.applied} tone="neutral" />
              <KpiRow label="Shortlisted" value={appStats.shortlisted} tone="info" />
              <KpiRow label="Interviewed" value={appStats.interviewed} tone="warning" />
              <KpiRow label="Selected" value={appStats.selected} tone="success" />
            </div>
            <Link to="/applications" className="btn btn-outline btn-sm" style={{ width: '100%', marginTop: '0.75rem' }}>
              View All Applicants
            </Link>
          </div>

          <div className="card-flat side-block">
            <h4>Quick Actions</h4>
            <button className="btn btn-ghost btn-sm side-action"><Users size={14} /> Shortlist Students</button>
            <button className="btn btn-ghost btn-sm side-action"><Download size={14} /> Export Applications</button>
            <button className="btn btn-ghost btn-sm side-action"><Megaphone size={14} /> Send Bulk Notification</button>
          </div>

          <div className="insights-panel">
            <h4>Drive Insights</h4>
            <div className="insight-value">{avgReadiness}</div>
            <div className="insight-label">Avg Readiness Score</div>
            <div className="insight-sep" />
            <div className="insight-value secondary">{conversion}%</div>
            <div className="insight-label">Eligible vs Applied</div>
          </div>
        </aside>
      </section>

      {showAddRound && (
        <div className="modal-overlay" onClick={() => setShowAddRound(false)}>
          <div className="modal round-modal" onClick={(e) => e.stopPropagation()}>
            <div className="modal-header">
              <h2>Add New Round</h2>
              <button className="btn btn-ghost btn-sm" onClick={() => setShowAddRound(false)}>
                <X size={18} />
              </button>
            </div>

            <form onSubmit={handleAddRound}>
              <div className="modal-body">
                <div className="form-group">
                  <label className="form-label">Round Name</label>
                  <input
                    className="form-input"
                    value={form.roundName}
                    onChange={(e) => setForm((prev) => ({ ...prev, roundName: e.target.value }))}
                    placeholder="e.g. Technical Interview Round 2"
                    required
                  />
                </div>

                <div className="round-form-grid">
                  <div className="form-group">
                    <label className="form-label">Round Type</label>
                    <ModernSelect
                      value={form.roundType}
                      onChange={(value) => setForm((prev) => ({ ...prev, roundType: value }))}
                      options={ROUND_TYPES.map((type) => ({ value: type, label: roundDisplay(type) }))}
                    />
                  </div>

                  <div className="form-group">
                    <label className="form-label">Platform / Venue</label>
                    <input
                      className="form-input"
                      value={form.venueOrLink}
                      onChange={(e) => setForm((prev) => ({ ...prev, venueOrLink: e.target.value }))}
                      placeholder="Zoom, Lab 4, Google Meet"
                    />
                  </div>

                  <div className="form-group">
                    <label className="form-label">Scheduled Date</label>
                    <input
                      type="date"
                      className="form-input"
                      value={form.scheduledDate}
                      onChange={(e) => setForm((prev) => ({ ...prev, scheduledDate: e.target.value }))}
                    />
                  </div>

                  <div className="form-group">
                    <label className="form-label">Scheduled Time</label>
                    <input
                      type="time"
                      className="form-input"
                      value={form.scheduledTime}
                      onChange={(e) => setForm((prev) => ({ ...prev, scheduledTime: e.target.value }))}
                    />
                  </div>

                  <div className="form-group">
                    <label className="form-label">Round Order</label>
                    <input
                      type="number"
                      min="1"
                      className="form-input"
                      value={form.roundOrder}
                      onChange={(e) => setForm((prev) => ({ ...prev, roundOrder: e.target.value }))}
                      placeholder="e.g. 4"
                    />
                  </div>
                </div>

                <div className="form-group">
                  <label className="form-label">Description / Instructions</label>
                  <textarea
                    className="form-input"
                    rows="4"
                    value={form.instructions}
                    onChange={(e) => setForm((prev) => ({ ...prev, instructions: e.target.value }))}
                    placeholder="Enter round-specific instructions for students..."
                  />
                </div>

                <label className="notify-row">
                  <input
                    type="checkbox"
                    checked={form.notifyStudents}
                    onChange={(e) => setForm((prev) => ({ ...prev, notifyStudents: e.target.checked }))}
                  />
                  <span>Notify students after creating this round</span>
                </label>
              </div>

              <div className="modal-footer">
                <button type="button" className="btn btn-outline" onClick={() => setShowAddRound(false)}>
                  Cancel
                </button>
                <button type="submit" className="btn btn-primary" disabled={savingRound}>
                  {savingRound ? 'Adding…' : 'Add Round'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}

function KpiRow({ label, value, tone }) {
  return (
    <div className={`kpi-row ${tone}`}>
      <span>{label}</span>
      <strong>{value}</strong>
    </div>
  );
}

function formatDate(value) {
  if (!value) return 'N/A';
  const parsed = new Date(value);
  if (Number.isNaN(parsed.getTime())) return String(value);
  return parsed.toLocaleDateString();
}

function formatDateTime(value) {
  if (!value) return '';
  const parsed = new Date(value);
  if (Number.isNaN(parsed.getTime())) return String(value);
  return parsed.toLocaleString();
}

function ModernSelect({ value, onChange, options }) {
  const [open, setOpen] = useState(false);
  const rootRef = useRef(null);

  useEffect(() => {
    const handleOutsideClick = (event) => {
      if (!rootRef.current?.contains(event.target)) {
        setOpen(false);
      }
    };

    document.addEventListener('mousedown', handleOutsideClick);
    return () => document.removeEventListener('mousedown', handleOutsideClick);
  }, []);

  const selected = options.find((option) => option.value === value) || options[0];

  return (
    <div className={`pd-modern-select ${open ? 'open' : ''}`} ref={rootRef}>
      <button type="button" className="pd-modern-select-trigger" onClick={() => setOpen((prev) => !prev)}>
        <span className="pd-modern-select-value">{selected?.label || 'Select'}</span>
        <ChevronDown size={16} className="pd-modern-select-chevron" />
      </button>

      <div className="pd-modern-select-menu" role="listbox">
        {options.map((option) => {
          const isActive = option.value === value;
          return (
            <button
              key={option.value}
              type="button"
              className={`pd-modern-select-option ${isActive ? 'active' : ''}`}
              onClick={() => {
                onChange(option.value);
                setOpen(false);
              }}
            >
              {option.label}
            </button>
          );
        })}
      </div>
    </div>
  );
}
