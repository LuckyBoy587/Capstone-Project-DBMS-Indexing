import { useEffect, useMemo, useRef, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import {
  ArrowLeft,
  ArrowRight,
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
  TrendingUp,
  Layers,
} from 'lucide-react';
import {
  addDriveRound,
  bulkShortlistRound,
  getDriveApplicationRoundProgress,
  getPlacementDrive,
  getApplicationsByDrive,
  listDriveRounds,
  publishPlacementDrive,
} from '../api/placement';
import ShortlistWorkspaceModal from '../components/ShortlistWorkspaceModal';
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

const ROUND_PENDING_STATUSES = new Set(['pending', 'in_review', 'shortlisted']);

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

function normalizeStatus(status) {
  return String(status || '').trim().toLowerCase();
}

function isRoundPending(status) {
  return ROUND_PENDING_STATUSES.has(normalizeStatus(status));
}

export default function PlacementDriveDetails() {
  const { id } = useParams();
  const navigate = useNavigate();
  const { roles = [] } = useAuth();

  const [loading, setLoading] = useState(true);
  const [drive, setDrive] = useState(null);
  const [rounds, setRounds] = useState([]);
  const [roundProgressRows, setRoundProgressRows] = useState([]);
  const [appStats, setAppStats] = useState({ total: 0, applied: 0, shortlisted: 0, interviewed: 0, placed: 0 });
  const [error, setError] = useState('');
  const [showAddRound, setShowAddRound] = useState(false);
  const [savingRound, setSavingRound] = useState(false);
  const [publishing, setPublishing] = useState(false);
const [showShortlistWorkspace, setShowShortlistWorkspace] = useState(false);
  const [shortlistRoundId, setShortlistRoundId] = useState(null);
  const [shortlistSearch, setShortlistSearch] = useState('');
  const [shortlistNotes, setShortlistNotes] = useState('');
  const [shortlistedIds, setShortlistedIds] = useState([]);
  const [savingShortlist, setSavingShortlist] = useState(false);
  const [shortlistNudge, setShortlistNudge] = useState(null);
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
    instructions: '',
    notifyStudents: true,
  });

  async function fetchDriveSnapshot() {
    const [driveRes, roundsRes, progressRes, totalRes, appliedRes, shortlistedRes, interviewedRes, placedRes] = await Promise.all([
      getPlacementDrive(id),
      listDriveRounds(id),
      getDriveApplicationRoundProgress(id),
      getApplicationsByDrive(id, undefined, 0, 1),
      getApplicationsByDrive(id, 'applied', 0, 1),
      getApplicationsByDrive(id, 'shortlisted', 0, 1),
      getApplicationsByDrive(id, 'interviewed', 0, 1),
      getApplicationsByDrive(id, 'placed', 0, 1),
    ]);

    const sortedRounds = (roundsRes.data || []).slice().sort((a, b) => (a.roundOrder ?? 0) - (b.roundOrder ?? 0));
    const total = Number(totalRes.data?.totalElements || 0);

    return {
      drive: driveRes.data,
      rounds: sortedRounds,
      roundProgressRows: progressRes.data || [],
      appStats: {
        total,
        applied: Number(appliedRes.data?.totalElements || 0),
        shortlisted: Number(shortlistedRes.data?.totalElements || 0),
        interviewed: Number(interviewedRes.data?.totalElements || 0),
        placed: Number(placedRes.data?.totalElements || 0),
      },
    };
  }

  function applyDriveSnapshot(snapshot) {
    setDrive(snapshot.drive);
    setRounds(snapshot.rounds);
    setRoundProgressRows(snapshot.roundProgressRows);
    setAppStats(snapshot.appStats);
  }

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
        const snapshot = await fetchDriveSnapshot();

        if (!active) return;

        applyDriveSnapshot(snapshot);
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

  const roundById = useMemo(() => {
    const map = new Map();
    rounds.forEach((round, idx) => {
      map.set(round.roundId, { ...round, idx });
    });
    return map;
  }, [rounds]);

  const unresolvedByRoundId = useMemo(() => {
    const map = new Map();
    roundProgressRows.forEach((row) => {
      (row.rounds || []).forEach((entry) => {
        if (!isRoundPending(entry.status)) {
          return;
        }
        if (!map.has(entry.roundId)) {
          map.set(entry.roundId, []);
        }
        map.get(entry.roundId).push({
          application: row.application,
          roundEntry: entry,
        });
      });
    });
    return map;
  }, [roundProgressRows]);

  const suggestedShortlistRoundId = useMemo(() => {
    for (let idx = rounds.length - 1; idx >= 0; idx -= 1) {
      const round = rounds[idx];
      const unresolved = unresolvedByRoundId.get(round.roundId) || [];
      if (unresolved.length > 0) {
        return round.roundId;
      }
    }
    return null;
  }, [rounds, unresolvedByRoundId]);

  const shortlistContext = useMemo(() => {
    if (!shortlistRoundId) {
      return null;
    }

    const sourceRound = roundById.get(shortlistRoundId);
    if (!sourceRound) {
      return null;
    }

    const targetRound = rounds[sourceRound.idx + 1] || null;
    const allCandidates = unresolvedByRoundId.get(shortlistRoundId) || [];
    const normalizedQuery = shortlistSearch.trim().toLowerCase();
    const filteredCandidates = normalizedQuery
      ? allCandidates.filter(({ application }) => {
          const fullName = String(application?.studentName || '').toLowerCase();
          const rollNo = String(application?.studentRollNo || '').toLowerCase();
          const department = String(application?.department || '').toLowerCase();
          return fullName.includes(normalizedQuery) || rollNo.includes(normalizedQuery) || department.includes(normalizedQuery);
        })
      : allCandidates;

    const candidateIds = allCandidates.map(({ application }) => application?.applicationId).filter(Boolean);
    const validShortlistedIds = shortlistedIds.filter((candidateId) => candidateIds.includes(candidateId));
    const selectedSet = new Set(validShortlistedIds);
    const rejectedIds = candidateIds.filter((candidateId) => !selectedSet.has(candidateId));

    return {
      sourceRound,
      targetRound,
      allCandidates,
      filteredCandidates,
      candidateIds,
      shortlistedIds: validShortlistedIds,
      selectedSet,
      rejectedIds,
    };
  }, [shortlistRoundId, roundById, rounds, unresolvedByRoundId, shortlistSearch, shortlistedIds]);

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
    return ((appStats.placed / appStats.total) * 100).toFixed(0);
  }, [appStats]);

  async function handlePublishDrive() {
    if (!window.confirm('Publish this drive? Students will be able to see and apply for it.')) return;
    setPublishing(true);
    setError('');
    try {
      await publishPlacementDrive(id);
      const snapshot = await fetchDriveSnapshot();
      applyDriveSnapshot(snapshot);
    } catch (err) {
      setError(err?.response?.data?.message || 'Failed to publish drive.');
    } finally {
      setPublishing(false);
    }
  }

  async function handleAddRound(e) {
    e.preventDefault();
    setSavingRound(true);
    try {
      const scheduledAt =
        form.scheduledDate && form.scheduledTime
          ? `${form.scheduledDate}T${form.scheduledTime}:00`
          : null;

      const addRoundResponse = await addDriveRound(id, {
        roundName: form.roundName,
        roundType: form.roundType,
        scheduledAt,
        venueOrLink: form.venueOrLink || null,
        instructions: form.instructions || null,
      });

      const snapshot = await fetchDriveSnapshot();
      applyDriveSnapshot(snapshot);

      const createdRoundId = addRoundResponse?.data?.roundId;
      const createdRoundIndex = snapshot.rounds.findIndex((round) => round.roundId === createdRoundId);
      const previousRound = createdRoundIndex > 0 ? snapshot.rounds[createdRoundIndex - 1] : null;
      if (previousRound) {
        setShortlistNudge({
          sourceRoundId: previousRound.roundId,
          targetRoundId: createdRoundId,
        });
      }

      setShowAddRound(false);
      setError('');
      setForm({
        roundName: '',
        roundType: 'APTITUDE',
        venueOrLink: '',
        scheduledDate: '',
        scheduledTime: '',
        instructions: '',
        notifyStudents: true,
      });
    } catch (err) {
      setError(err?.response?.data?.message || 'Failed to add round.');
    } finally {
      setSavingRound(false);
    }
  }

  function openShortlistWorkspace(roundId) {
    if (!roundId) {
      setError('No active round is ready for shortlisting.');
      return;
    }

    const candidates = unresolvedByRoundId.get(roundId) || [];
    if (!candidates.length) {
      setError('No pending candidates found for this round.');
      return;
    }

    const defaultShortlisted = candidates
      .filter(({ roundEntry }) => normalizeStatus(roundEntry.status) === 'shortlisted')
      .map(({ application }) => application?.applicationId)
      .filter(Boolean);

    setShortlistRoundId(roundId);
    setShortlistedIds(defaultShortlisted);
    setShortlistSearch('');
    setShortlistNotes('');
    setShowShortlistWorkspace(true);
    setError('');
  }

  function closeShortlistWorkspace() {
    setShowShortlistWorkspace(false);
    setShortlistRoundId(null);
    setShortlistedIds([]);
    setShortlistSearch('');
    setShortlistNotes('');
  }

  function toggleShortlistCandidate(applicationId) {
    setShortlistedIds((prev) => {
      if (prev.includes(applicationId)) {
        return prev.filter((idValue) => idValue !== applicationId);
      }
      return [...prev, applicationId];
    });
  }

  function toggleSelectAllVisible() {
    if (!shortlistContext) {
      return;
    }

    const visibleIds = shortlistContext.filteredCandidates
      .map(({ application }) => application?.applicationId)
      .filter(Boolean);
    if (!visibleIds.length) {
      return;
    }

    const allVisibleSelected = visibleIds.every((idValue) => shortlistContext.selectedSet.has(idValue));
    if (allVisibleSelected) {
      setShortlistedIds((prev) => prev.filter((idValue) => !visibleIds.includes(idValue)));
      return;
    }

    setShortlistedIds((prev) => {
      const merged = new Set(prev);
      visibleIds.forEach((idValue) => merged.add(idValue));
      return Array.from(merged);
    });
  }

  async function handleSubmitShortlist(e) {
    e.preventDefault();

    if (!shortlistContext?.sourceRound?.roundId) {
      setError('Unable to resolve round. Refresh and try again.');
      return;
    }

    const isFinalRound = !shortlistContext.targetRound;

    if (!shortlistContext.shortlistedIds.length) {
      setError(isFinalRound ? 'Select at least one candidate to finalize selection.' : 'Select at least one candidate to move to the next round.');
      return;
    }

    setSavingShortlist(true);
    setError('');
    try {
      await bulkShortlistRound(id, shortlistContext.sourceRound.roundId, {
        shortlistedApplicationIds: shortlistContext.shortlistedIds,
        rejectedApplicationIds: shortlistContext.rejectedIds,
        notes: shortlistNotes.trim() || null,
      });

      const snapshot = await fetchDriveSnapshot();
      applyDriveSnapshot(snapshot);
      setShortlistNudge(null);
      closeShortlistWorkspace();
    } catch (err) {
      setError(err?.response?.data?.message || 'Failed to finalize shortlist decisions.');
    } finally {
      setSavingShortlist(false);
    }
  }

  const nudgeSourceRound = shortlistNudge ? roundById.get(shortlistNudge.sourceRoundId) : null;
  const nudgeTargetRound = shortlistNudge ? roundById.get(shortlistNudge.targetRoundId) : null;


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

  const driveStatusNormalized = String(drive.status || '').toLowerCase();
  const driveIsActive = driveStatusNormalized === 'published' || driveStatusNormalized === 'in_progress';
  const companyInitial = (drive.companyName || 'C').charAt(0).toUpperCase();

  return (
    <div className="drive-details-page">

      {/* ── Topbar ── */}
      <div className="drive-details-topbar">
        <button className="btn btn-ghost btn-sm" onClick={() => navigate('/placement')}>
          <ArrowLeft size={16} /> Back to Placement
        </button>
        {error && (
          <div className="drive-error-banner">
            <AlertCircle size={14} />
            <span>{error}</span>
          </div>
        )}
      </div>

      {/* ── Hero ── */}
      <section className="drive-hero card">
        <div className="drive-hero-body">
          <div className="drive-company-mark">{companyInitial}</div>

          <div className="drive-hero-text">
            <span className="drive-breadcrumb">Placement / Drives / {drive.companyName}</span>
            <div className="drive-hero-title-row">
              <h1>{drive.title || drive.jobRole || 'Placement Drive'}</h1>
              <span className={`drive-status-pill ${driveStatusNormalized === 'published' ? 'drive-status-pill--active' : 'drive-status-pill--closed'}`}>
                {drive.status}
              </span>
            </div>
            <p className="drive-company-name">{drive.companyName}</p>

            <div className="drive-hero-chips">
              <span className="drive-chip">
                <CalendarDays size={12} />
                {formatDate(drive.applicationDeadline)}
              </span>
              <span className="drive-chip">
                <Building2 size={12} />
                {drive.stipendRange || 'Not specified'}
              </span>
              <span className="drive-chip">
                <Users size={12} />
                {appStats.total} applicants
              </span>
            </div>

            <p className="drive-dept-line">
              <MapPin size={12} />
              <span className="drive-dept-label">Eligible:</span>
              {formatDepartmentCsv(drive.allowedDepartmentsCsv, departmentCatalog)}
            </p>
          </div>
        </div>

        {driveIsActive && (
          <div className="drive-hero-actions">
            <button className="btn btn-outline btn-sm" onClick={() => setShowAddRound(true)}>
              <Plus size={14} /> Add Round
            </button>
          </div>
        )}
        {driveStatusNormalized === 'draft' && (
          <div className="drive-hero-actions">
            <button
              className="btn btn-primary btn-sm"
              onClick={handlePublishDrive}
              disabled={publishing}
            >
              <Megaphone size={14} />
              {publishing ? 'Publishing…' : 'Publish Drive'}
            </button>
          </div>
        )}
      </section>

      

      {/* ── Shortlist Nudge ── */}
      {shortlistNudge && nudgeSourceRound && nudgeTargetRound && (
        <section className="shortlist-nudge">
          <div className="shortlist-nudge-icon">
            <Users size={18} />
          </div>
          <div className="shortlist-nudge-content">
            <span className="shortlist-nudge-kicker">Action Required</span>
            <h3>
              Finalize <strong>{nudgeSourceRound.roundName}</strong>
              <ArrowRight size={14} />
              Move candidates to <strong>{nudgeTargetRound.roundName}</strong>
            </h3>
            <p>
              Select who advances. Remaining pending candidates will be marked as rejected.
            </p>
          </div>
          <div className="shortlist-nudge-actions">
            <button type="button" className="btn btn-primary btn-sm" onClick={() => openShortlistWorkspace(nudgeSourceRound.roundId)}>
              <Users size={14} /> Open Workspace
            </button>
            <button type="button" className="btn btn-ghost btn-sm" onClick={() => setShortlistNudge(null)}>
              Dismiss
            </button>
          </div>
        </section>
      )}

      {/* ── Main Layout ── */}
      <section className="drive-layout">

        {/* ── Timeline ── */}
        <div className="drive-main card-flat">
          <div className="drive-section-head">
            <div className="drive-section-head-left">
              <Layers size={16} className="drive-section-icon" />
              <h2>Selection Pipeline</h2>
              {rounds.length > 0 && (
                <span className="drive-section-count">{rounds.length} round{rounds.length !== 1 ? 's' : ''}</span>
              )}
            </div>
            <button className="btn btn-ghost btn-sm">
              <Clock3 size={14} /> Activity Log
            </button>
          </div>

          {rounds.length > 0 ? (
            <div className="round-timeline">
              {rounds.map((round, idx) => {
                const meta = roundMetaById.get(round.roundId) || { total: 0, cleared: 0, rejected: 0, in_review: 0 };
                const status = meta.in_review > 0 ? 'ongoing' : meta.total > 0 ? 'completed' : 'upcoming';
                const hasNextRound = idx < rounds.length - 1;
                const unresolvedCount = (unresolvedByRoundId.get(round.roundId) || []).length;

                return (
                  <article key={round.roundId} className="round-item">
                    {/* Track */}
                    <div className="round-track">
                      <span className={`round-dot ${status}`}>
                        {status === 'completed' ? (
                          <CheckCircle2 size={14} />
                        ) : status === 'ongoing' ? (
                          <AlertCircle size={14} />
                        ) : (
                          <Circle size={10} />
                        )}
                      </span>
                      {idx < rounds.length - 1 && <span className="round-line" />}
                    </div>

                    {/* Card */}
                    <div className={`round-card ${status}`}>
                      <div className="round-card-header">
                        <div className="round-header-left">
                          <div className="round-header-tags">
                            <span className={`round-state ${status}`}>{formatStageLabel(status)}</span>
                            <span className="round-order-tag">Round {round.roundOrder ?? idx + 1}</span>
                          </div>
                          <h3 className="round-name">{round.roundName}</h3>
                        </div>

                        {status === 'completed' && meta.total > 0 && (
                          <div className="round-completion-badge">
                            <CheckCircle2 size={12} />
                            {meta.cleared} cleared
                          </div>
                        )}
                      </div>

                      <div className="round-meta">
                        <span className="round-meta-item">
                          <Layers size={12} />
                          {roundDisplay(round.roundType)}
                        </span>
                        <span className="round-meta-item">
                          <Clock3 size={12} />
                          {formatDateTime(round.scheduledAt) || 'TBA'}
                        </span>
                        <span className="round-meta-item">
                          <MapPin size={12} />
                          {round.venueOrLink || 'TBA'}
                        </span>
                      </div>

                      {round.instructions && (
                        <p className="round-notes">{round.instructions}</p>
                      )}

                      {status === 'ongoing' && (
                        <div className="round-action-banner">
                          <div className="round-action-info">
                            <span className="round-action-count">{unresolvedCount}</span>
                            <div className="round-action-text">
                              <strong>candidates awaiting decision</strong>
                              <span>
                                {hasNextRound
                                  ? 'Shortlisted candidates move to the next round. All others are rejected.'
                                  : 'This is the final round. Selected candidates will be placed and the drive will be marked as completed.'}
                              </span>
                            </div>
                          </div>
                          <button
                            type="button"
                            className="btn btn-primary btn-sm"
                            onClick={() => openShortlistWorkspace(round.roundId)}
                            disabled={unresolvedCount === 0}
                          >
                            <Check size={13} />
                            {hasNextRound
                              ? `Finalize → Round ${rounds[idx + 1].roundOrder ?? idx + 2}`
                              : 'Finalize Selection'}
                          </button>
                        </div>
                      )}

                      {meta.total > 0 && (
                        <div className="round-progress-foot">
                          <span className="round-prog-item round-prog-cleared">
                            <span className="round-prog-dot" />
                            {meta.cleared} cleared
                          </span>
                          <span className="round-prog-item round-prog-review">
                            <span className="round-prog-dot" />
                            {meta.in_review} in review
                          </span>
                          <span className="round-prog-item round-prog-rejected">
                            <span className="round-prog-dot" />
                            {meta.rejected} rejected
                          </span>
                        </div>
                      )}

                      {meta.total === 0 && (
                        <div className="round-foot">
                          Scheduled for {formatDate(round.scheduledAt)}
                        </div>
                      )}
                    </div>
                  </article>
                );
              })}

              {driveIsActive && (
                <button type="button" className="round-add-inline" onClick={() => setShowAddRound(true)}>
                  <Plus size={14} /> Add Next Round
                </button>
              )}
            </div>
          ) : (
            <div className="empty-rounds">
              <div className="empty-rounds-icon">
                <Layers size={28} />
              </div>
              <p>No rounds added yet</p>
              <span>Start building the selection pipeline by adding the first round.</span>
              {driveIsActive && (
                <button className="btn btn-primary btn-sm" onClick={() => setShowAddRound(true)}>
                  <Plus size={14} /> Add First Round
                </button>
              )}
            </div>
          )}
        </div>

        {/* ── Sidebar ── */}
        <aside className="drive-sidebar">

          <div className="card-flat side-block">
            <h4 className="side-block-title">Quick Actions</h4>
            <div className="side-actions">
              <button
                className="side-action-btn"
                onClick={() => openShortlistWorkspace(suggestedShortlistRoundId)}
                disabled={!suggestedShortlistRoundId}
              >
                <span className="side-action-icon side-action-icon--primary">
                  <Users size={15} />
                </span>
                <span className="side-action-text">
                  <strong>Shortlist Students</strong>
                  <span>{suggestedShortlistRoundId ? 'Pending decisions available' : 'No pending decisions'}</span>
                </span>
                <ArrowRight size={14} className="side-action-arrow" />
              </button>

              <button className="side-action-btn">
                <span className="side-action-icon">
                  <Download size={15} />
                </span>
                <span className="side-action-text">
                  <strong>Export Applications</strong>
                  <span>Download as CSV</span>
                </span>
                <ArrowRight size={14} className="side-action-arrow" />
              </button>

              <button className="side-action-btn">
                <span className="side-action-icon">
                  <Megaphone size={15} />
                </span>
                <span className="side-action-text">
                  <strong>Bulk Notification</strong>
                  <span>Notify all applicants</span>
                </span>
                <ArrowRight size={14} className="side-action-arrow" />
              </button>

              <Link to="/applications" className="side-action-btn">
                <span className="side-action-icon">
                  <Users size={15} />
                </span>
                <span className="side-action-text">
                  <strong>View All Applicants</strong>
                  <span>{appStats.total} total</span>
                </span>
                <ArrowRight size={14} className="side-action-arrow" />
              </Link>
            </div>
          </div>

          <div className="insights-panel">
            <div className="insights-panel-header">
              <TrendingUp size={15} />
              <h4>Drive Insights</h4>
            </div>
            <div className="insights-grid">
              <div className="insight-item">
                <span className="insight-value">{avgReadiness}</span>
                <span className="insight-label">Avg Readiness Score</span>
              </div>
              <div className="insight-divider" />
              <div className="insight-item">
                <span className="insight-value">{conversion}%</span>
                <span className="insight-label">Conversion Rate</span>
              </div>
            </div>
            {appStats.total > 0 && (
              <div className="insights-bar-wrap">
                <div className="insights-bar">
                  <div
                    className="insights-bar-fill"
                    style={{ width: `${Math.min((appStats.placed / appStats.total) * 100, 100)}%` }}
                  />
                </div>
                <span className="insights-bar-label">
                  {appStats.placed} placed out of {appStats.total}
                </span>
              </div>
            )}
          </div>

        </aside>
      </section>

      {/* ── Add Round Modal ── */}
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

      <ShortlistWorkspaceModal
        isOpen={showShortlistWorkspace}
        shortlistContext={shortlistContext}
        shortlistSearch={shortlistSearch}
        shortlistNotes={shortlistNotes}
        savingShortlist={savingShortlist}
        onClose={closeShortlistWorkspace}
        onSubmit={handleSubmitShortlist}
        onSearchChange={setShortlistSearch}
        onNotesChange={setShortlistNotes}
        onToggleSelectAllVisible={toggleSelectAllVisible}
        onToggleShortlistCandidate={toggleShortlistCandidate}
      />
    </div>
  );
}

function PipelineStat({ label, value, tone }) {
  return (
    <div className={`pipeline-stat pipeline-stat--${tone}`}>
      <span className="pipeline-stat-value">{value}</span>
      <span className="pipeline-stat-label">{label}</span>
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
