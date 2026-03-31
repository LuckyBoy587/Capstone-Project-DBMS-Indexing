import { useEffect, useMemo, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import {
  ArrowLeft,
  Building2,
  CalendarDays,
  CheckCircle2,
  Circle,
  Clock3,
  MapPin,
  XCircle,
} from 'lucide-react';
import { getApplication, getApplicationRoundProgress } from '../api/student';
import './StudentApplicationDetails.css';

const STATUS_STYLES = {
  pending_mentor_approval: 'badge-warning',
  approved_by_mentor: 'badge-success',
  applied: 'badge-neutral',
  shortlisted: 'badge-info',
  interviewed: 'badge-warning',
  selected: 'badge-success',
  rejected: 'badge-danger',
};

const ROUND_STATUS_STYLES = {
  cleared: 'timeline-dot done',
  rejected: 'timeline-dot rejected',
  in_review: 'timeline-dot review',
};

const ROUND_BADGE_STYLES = {
  cleared: 'round-state completed',
  rejected: 'round-state rejected',
  in_review: 'round-state ongoing',
};

function roundTypeLabel(value) {
  return String(value || 'ROUND')
    .toLowerCase()
    .split('_')
    .map((word) => word.charAt(0).toUpperCase() + word.slice(1))
    .join(' ');
}

function statusLabel(value) {
  return String(value || '')
    .replace('_', ' ')
    .replace(/\b\w/g, (ch) => ch.toUpperCase());
}

export default function StudentApplicationDetails() {
  const { id } = useParams();
  const navigate = useNavigate();

  const [loading, setLoading] = useState(true);
  const [application, setApplication] = useState(null);
  const [rounds, setRounds] = useState([]);
  const [error, setError] = useState('');

  useEffect(() => {
    let isMounted = true;

    async function fetchDetails() {
      setLoading(true);
      setError('');
      try {
        const [applicationRes, roundsRes] = await Promise.all([
          getApplication(id),
          getApplicationRoundProgress(id),
        ]);

        if (!isMounted) return;
        setApplication(applicationRes.data);
        setRounds(Array.isArray(roundsRes.data) ? roundsRes.data : []);
      } catch (err) {
        if (!isMounted) return;
        setError(err?.response?.data?.message || 'Failed to load application details.');
      } finally {
        if (isMounted) setLoading(false);
      }
    }

    fetchDetails();
    return () => {
      isMounted = false;
    };
  }, [id]);

  const readiness = useMemo(() => {
    const value = Number(application?.readinessScoreAtApplication || 0);
    return Number.isFinite(value) ? value.toFixed(1) : '0.0';
  }, [application]);

  if (loading) {
    return (
      <div className="loading-container">
        <div className="spinner spinner-lg" />
        <span>Loading application details…</span>
      </div>
    );
  }

  if (error || !application) {
    return (
      <div className="card">
        <h2 style={{ marginBottom: '0.5rem' }}>Application Not Available</h2>
        <p className="text-muted">{error || 'The application could not be found.'}</p>
        <button className="btn btn-outline" style={{ marginTop: '1rem' }} onClick={() => navigate('/applications')}>
          Back to Applications
        </button>
      </div>
    );
  }

  const statusKey = String(application.status || '').toLowerCase();

  return (
    <div className="student-app-details-page">
      <div className="details-topbar">
        <button className="btn btn-ghost btn-sm" onClick={() => navigate('/applications')}>
          <ArrowLeft size={16} /> Back to Applications
        </button>
      </div>

      <section className="details-hero card">
        <div className="hero-left">
          <div className="hero-breadcrumbs">Applications &gt; {application.companyName}</div>
          <h1>{application.driveTitle || 'Placement Drive'}</h1>
          <p className="hero-company"><Building2 size={15} /> {application.companyName}</p>
          <div className="hero-meta">
            <span className={`badge ${STATUS_STYLES[statusKey] || 'badge-neutral'}`}>{application.status}</span>
            <span>Applied on {formatDate(application.appliedAt)}</span>
          </div>
        </div>

        <div className="hero-score">
          <div className="score-label">Readiness Score</div>
          <div className="score-value">{readiness}<span>/100</span></div>
        </div>
      </section>

      <section className="details-layout">
        <div className="details-main">
          <div className="details-main-head">
            <h2>Selection Rounds Timeline</h2>
            <span className="timeline-hint">Track your progress across all stages</span>
          </div>
          {rounds.length > 0 ? (
            <div className="timeline-list">
              {rounds.map((round, index) => {
                const roundStatus = (round.status || 'in_review').toLowerCase();
                const dotClass = ROUND_STATUS_STYLES[roundStatus] || 'timeline-dot review';
                return (
                  <article className="timeline-item" key={round.roundId || `${round.roundName}-${index}`}>
                    <div className="timeline-track">
                      <span className={dotClass}>
                        {roundStatus === 'cleared' ? <CheckCircle2 size={14} /> : roundStatus === 'rejected' ? <XCircle size={14} /> : <Circle size={10} />}
                      </span>
                      {index < rounds.length - 1 && <span className="timeline-line" />}
                    </div>

                    <div className={`timeline-card ${roundStatus}`}>
                      <div className="timeline-card-header">
                        <div>
                          <div className="round-header-tags">
                            <span className={ROUND_BADGE_STYLES[roundStatus] || 'round-state ongoing'}>{statusLabel(roundStatus)}</span>
                            <span className="round-tag">Round {round.roundOrder || index + 1}</span>
                          </div>
                          <h3>{round.roundName}</h3>
                        </div>
                      </div>

                      <p className="timeline-subtext">{roundTypeLabel(round.roundType)} evaluation</p>

                      <div className="timeline-meta">
                        <span><CalendarDays size={13} /> {formatDate(round.scheduledAt) || 'Date TBA'}</span>
                        <span><Clock3 size={13} /> {formatTime(round.scheduledAt) || 'Time TBA'}</span>
                        <span><MapPin size={13} /> Online / Venue shared by placement cell</span>
                      </div>

                      {round.notes && <p className="timeline-note">{round.notes}</p>}
                    </div>
                  </article>
                );
              })}
            </div>
          ) : (
            <div className="card">
              <p className="text-muted">No round updates yet. You will see your timeline once the process starts.</p>
            </div>
          )}
        </div>

        <aside className="details-side">
          <div className="side-card card-flat">
            <h3>Application Snapshot</h3>
            <div className="snapshot-list">
              <SnapshotItem label="Application ID" value={`#${application.applicationId}`} />
              <SnapshotItem label="Student ID" value={`#${application.studentId}`} />
              <SnapshotItem label="Department" value={application.department || 'N/A'} />
              <SnapshotItem label="CGPA" value={application.cgpa ?? 'N/A'} />
              <SnapshotItem label="Applied At" value={formatDateTime(application.appliedAt)} />
              <SnapshotItem label="Last Updated" value={formatDateTime(application.updatedAt)} />
            </div>
          </div>

          {application.notes && (
            <div className="side-card card-flat">
              <h3>Notes</h3>
              <p className="notes-copy">{application.notes}</p>
            </div>
          )}

          <div className="side-card cta-panel">
            <h3>Need Clarification?</h3>
            <p>For any issue with this application process, contact your placement coordinator.</p>
            <Link to="/placement" className="btn btn-primary btn-sm">Go to Placement Desk</Link>
          </div>
        </aside>
      </section>
    </div>
  );
}

function SnapshotItem({ label, value }) {
  return (
    <div className="snapshot-item">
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

function formatTime(value) {
  if (!value) return '';
  const parsed = new Date(value);
  if (Number.isNaN(parsed.getTime())) return '';
  return parsed.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
}
