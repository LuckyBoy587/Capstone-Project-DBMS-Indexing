import { useEffect, useState } from 'react';
import {
  Briefcase,
  ClipboardCheck,
  Eye,
  RefreshCw,
  ShieldCheck,
  Users,
  X,
} from 'lucide-react';
import { getPlacementDashboard } from '../api/placement';
import { createApplication, getApplications, getEligibleDrives, getApplicationRoundProgress } from '../api/student';
import { useAuth } from '../context/AuthContext';
import './PlacementOperations.css';

export default function StudentPlacement() {
  const { roles = [] } = useAuth();
  const [loading, setLoading] = useState(true);
  const [refreshing, setRefreshing] = useState(false);
  const [message, setMessage] = useState(null);

  const [stats, setStats] = useState(null);
  const [drives, setDrives] = useState([]);
  const [myApplications, setMyApplications] = useState([]);
  const [myRoundProgress, setMyRoundProgress] = useState({});
  const [applyingDriveId, setApplyingDriveId] = useState(null);
  const [selectedDrive, setSelectedDrive] = useState(null);

  useEffect(() => {
    fetchAll(true);
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  async function fetchAll(initialLoad = false) {
    if (initialLoad) setLoading(true);
    else setRefreshing(true);

    try {
      const [
        statsRes,
        myAppsRes,
        eligibleDrivesRes,
      ] = await Promise.allSettled([
        getPlacementDashboard(),
        getApplications(0, 100),
        getEligibleDrives(),
      ]);

      setStats(statsRes.status === 'fulfilled' ? statsRes.value.data : null);
      setMyApplications(
        myAppsRes.status === 'fulfilled'
          ? myAppsRes.value.data?.content || []
          : []
      );
      setDrives(normalizeArray(eligibleDrivesRes));

      const applications = myAppsRes.status === 'fulfilled'
        ? myAppsRes.value.data?.content || []
        : [];
      const roundEntries = await Promise.allSettled(
        applications.map(async (application) => {
          const response = await getApplicationRoundProgress(application.applicationId);
          return [application.applicationId, response.data || []];
        })
      );
      const roundMap = {};
      roundEntries.forEach((entry) => {
        if (entry.status === 'fulfilled') {
          const [applicationId, progress] = entry.value;
          roundMap[applicationId] = progress;
        }
      });
      setMyRoundProgress(roundMap);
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

  const handleStudentApply = async (driveId) => {
    if (!driveId) return;

    setApplyingDriveId(driveId);
    setMessage(null);
    try {
      await createApplication(driveId);
      setMessage({ type: 'success', text: 'Application submitted successfully.' });
      setSelectedDrive(null);
      fetchAll(false);
    } catch (err) {
      setMessage({ type: 'danger', text: extractError(err, 'Failed to apply for this drive.') });
    } finally {
      setApplyingDriveId(null);
    }
  };

  if (loading) {
    return (
      <div className="loading-container">
        <div className="spinner spinner-lg" />
        <span>Loading placement offers…</span>
      </div>
    );
  }

  const appliedDriveIds = new Set(myApplications.map((a) => a.driveId));

  return (
    <div className="placement-page">
      <div className="page-header placement-header">
        <div>
          <h1>Placement Drives</h1>
          <p>Browse available job roles and apply directly.</p>
        </div>
        <button className="btn btn-outline" onClick={handleRefresh} disabled={refreshing}>
          <RefreshCw size={16} className={refreshing ? 'spin-icon' : ''} />
          {refreshing ? 'Refreshing…' : 'Refresh'}
        </button>
      </div>

      {message && <div className={`alert alert-${message.type}`}>{message.text}</div>}

      <div className="stat-grid">
        <StatCard icon={Briefcase} label="Active Drives" value={drives.length} tone="blue" />
        <StatCard icon={ClipboardCheck} label="My Applications" value={myApplications.length} tone="green" />
        <StatCard icon={ShieldCheck} label="Placement Rate" value={stats?.totalDrives ? `${((stats.totalSelected / stats.totalApplications) * 100 || 0).toFixed(1)}%` : 'N/A'} tone="teal" />
        <StatCard icon={Users} label="Total Offers" value={stats?.totalSelected ?? 'N/A'} tone="orange" />
      </div>

      <section className="card">
        <div className="placement-card-header">
          <h3>Available Placement Drives</h3>
          <span className="badge badge-info">Student View</span>
        </div>
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Company</th>
                <th>Role</th>
                <th>Skills</th>
                <th>Stipend</th>
                <th>Location</th>
                <th>Deadline</th>
                <th>Match</th>
                <th>Status</th>
                <th>Action</th>
              </tr>
            </thead>
            <tbody>
              {drives.length ? (
                drives.map((item) => {
                  const skills = parseSkillList(item.requiredSkills ?? item.requiredSkillsCsv);
                  const score = Number.isFinite(item.matchScore) ? item.matchScore : 0;
                  return (
                    <tr key={item.driveId}>
                      <td>{item.companyName || 'N/A'}</td>
                      <td>{item.title || item.jobRole || 'N/A'}</td>
                      <td>
                        <div className="skill-pill-list">
                          {skills.length ? (
                            skills.slice(0, 3).map((skill) => (
                              <span key={`${item.driveId}-${skill}`} className="skill-pill">{skill}</span>
                            ))
                          ) : (
                            <span className="skill-pill skill-pill-muted">None</span>
                          )}
                          {skills.length > 3 && <span className="skill-pill skill-pill-muted">+{skills.length - 3}</span>}
                        </div>
                      </td>
                      <td>{item.stipendRange || 'N/A'}</td>
                      <td>{item.location || 'N/A'}</td>
                      <td>{formatDate(item.applicationDeadline)}</td>
                      <td>
                        <span className={`badge ${getMatchBadgeClass(score)}`}>{score}% match</span>
                      </td>
                      <td>
                        <span className="badge badge-neutral">{item.status || 'OPEN'}</span>
                      </td>
                      <td>
                        <button
                          className="btn btn-sm btn-outline"
                          onClick={() => setSelectedDrive(item)}
                        >
                          <Eye size={14} />
                          View
                        </button>
                      </td>
                    </tr>
                  );
                })
              ) : (
                <tr>
                  <td colSpan={9} className="text-muted">No placement drives available right now.</td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
      </section>

      <section className="card" style={{ marginTop: '1.25rem' }}>
        <div className="placement-card-header">
          <h3>My Applications</h3>
          <span className="badge badge-neutral">Round timeline</span>
        </div>
        <div className="apps-grid">
          {myApplications.length ? myApplications.map((application) => {
            const rounds = myRoundProgress[application.applicationId] || [];
            const latestRound = rounds[rounds.length - 1];
            return (
              <div key={application.applicationId} className="app-card card">
                <div className="app-card-header">
                  <div className="app-card-company">
                    <div className="app-card-icon">
                      <ClipboardCheck size={20} />
                    </div>
                    <div>
                      <h3>{application.companyName}</h3>
                      <span className="app-card-id">{application.driveTitle || 'Placement Drive'}</span>
                    </div>
                  </div>
                  <span className="badge badge-info">{application.status}</span>
                </div>
                <div className="app-card-body">
                  <div className="app-card-row">
                    <span className="app-card-label">Applied</span>
                    <span className="app-card-value">{formatDate(application.appliedAt)}</span>
                  </div>
                  <div className="app-card-row">
                    <span className="app-card-label">Last Updated</span>
                    <span className="app-card-value">{formatDate(application.updatedAt)}</span>
                  </div>
                  {latestRound ? (
                    <div className="app-notes-preview">
                      <p>Latest round: <strong>{latestRound.roundName}</strong> - {latestRound.status}</p>
                    </div>
                  ) : (
                    <div className="app-notes-preview">
                      <p>No round progress yet.</p>
                    </div>
                  )}
                </div>
              </div>
            );
          }) : (
            <div className="empty-state-small card" style={{ gridColumn: '1 / -1' }}>
              <p className="text-muted">You have no submitted applications yet.</p>
            </div>
          )}
        </div>
      </section>

      {selectedDrive && (
        <div className="modal-overlay" onClick={() => setSelectedDrive(null)}>
          <div className="modal placement-offer-modal" onClick={(e) => e.stopPropagation()}>
            <div className="modal-header">
              <h2>{selectedDrive.title || selectedDrive.jobRole || 'Placement Drive'}</h2>
              <span className={`badge ${getMatchBadgeClass(Number.isFinite(selectedDrive.matchScore) ? selectedDrive.matchScore : 0)}`}>
                {Number.isFinite(selectedDrive.matchScore) ? selectedDrive.matchScore : 0}% match
              </span>
              <button
                type="button"
                className="btn btn-ghost btn-sm"
                onClick={() => setSelectedDrive(null)}
                aria-label="Close drive details"
              >
                <X size={18} />
              </button>
            </div>

            <div className="modal-body">
              <div className="offer-layout">
                <aside className="offer-company-panel">
                  <div className="offer-company-avatar">
                    {(selectedDrive.companyName || '?').slice(0, 1).toUpperCase()}
                  </div>
                  <h3>{selectedDrive.companyName || 'N/A'}</h3>
                  <span className="badge badge-neutral">{selectedDrive.location || 'N/A'}</span>
                </aside>

                <section className="offer-details-panel">
                  <div className="offer-details-grid">
                    <div className="detail-row">
                      <span className="detail-label">Stipend</span>
                      <span className="detail-value">{selectedDrive.stipendRange || 'N/A'}</span>
                    </div>
                    <div className="detail-row">
                      <span className="detail-label">Deadline</span>
                      <span className="detail-value">{formatDate(selectedDrive.applicationDeadline)}</span>
                    </div>
                    <div className="detail-row">
                      <span className="detail-label">Readiness Required</span>
                      <span className="detail-value">{selectedDrive.minReadinessScore ?? 'N/A'}</span>
                    </div>
                    <div className="detail-row">
                      <span className="detail-label">Minimum CGPA</span>
                      <span className="detail-value">{selectedDrive.minCgpa ?? 'N/A'}</span>
                    </div>
                    <div className="detail-row">
                      <span className="detail-label">Graduation Year</span>
                      <span className="detail-value">{selectedDrive.graduationYear ?? 'N/A'}</span>
                    </div>
                  </div>

                  <div className="offer-skills">
                    <span className="detail-label">Skills Required</span>
                    <div className="skill-pill-list skill-pill-wrap">
                      {parseSkillList(selectedDrive.requiredSkills ?? selectedDrive.requiredSkillsCsv).length ? (
                        parseSkillList(selectedDrive.requiredSkills ?? selectedDrive.requiredSkillsCsv).map((skill) => (
                          <span key={`modal-${selectedDrive.driveId}-${skill}`} className="skill-pill">{skill}</span>
                        ))
                      ) : (
                        <span className="skill-pill skill-pill-muted">No required skills specified</span>
                      )}
                    </div>
                  </div>
                </section>

                <section className="offer-description-panel">
                  <span className="detail-label">Job Description</span>
                  <p className="detail-notes">
                    {selectedDrive.description || 'No detailed description provided yet.'}
                  </p>
                </section>
              </div>

              {myApplications.find((application) => application.driveId === selectedDrive.driveId) && (
                <div className="detail-section" style={{ marginTop: '1.25rem' }}>
                  <h3>My Application Progress</h3>
                  {(() => {
                    const application = myApplications.find((entry) => entry.driveId === selectedDrive.driveId);
                    const rounds = myRoundProgress[application?.applicationId] || [];
                    return rounds.length > 0 ? (
                      <div className="round-progress-list">
                        {rounds.map((round) => (
                          <div key={round.roundId} className="round-progress-item">
                            <div className="round-progress-top">
                              <strong>{round.roundName}</strong>
                              <span className={`badge ${round.status === 'cleared' ? 'badge-success' : round.status === 'rejected' ? 'badge-danger' : 'badge-warning'}`}>
                                {round.status}
                              </span>
                            </div>
                            <div className="round-progress-meta">
                              <span>{round.roundType}</span>
                              <span>{round.scheduledAt ? new Date(round.scheduledAt).toLocaleString() : 'TBA'}</span>
                            </div>
                            {round.notes && <p className="detail-notes">{round.notes}</p>}
                          </div>
                        ))}
                      </div>
                    ) : (
                      <p className="text-muted">No round progress recorded for this application yet.</p>
                    );
                  })()}
                </div>
              )}
            </div>

            <div className="modal-footer">
              <button
                type="button"
                className="btn btn-outline"
                onClick={() => setSelectedDrive(null)}
              >
                Close
              </button>
              <button
                type="button"
                className="btn btn-primary"
                onClick={() => handleStudentApply(selectedDrive.driveId)}
                disabled={
                  !selectedDrive.driveId
                  || appliedDriveIds.has(selectedDrive.driveId)
                  || applyingDriveId === selectedDrive.driveId
                }
              >
                {appliedDriveIds.has(selectedDrive.driveId)
                  ? 'Applied'
                  : applyingDriveId === selectedDrive.driveId
                    ? 'Applying...'
                    : 'Apply'}
              </button>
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

function normalizeArray(result) {
  if (result.status !== 'fulfilled') return [];
  const data = result.value.data;
  if (Array.isArray(data)) return data;
  if (Array.isArray(data?.content)) return data.content;
  return [];
}

function readValue(obj, key) {
  if (!obj || obj[key] === undefined || obj[key] === null || obj[key] === '') return 'N/A';
  if (Array.isArray(obj[key])) return obj[key].join(', ');
  return String(obj[key]);
}

function formatDate(value) {
  if (!value) return 'N/A';
  const parsed = new Date(value);
  if (Number.isNaN(parsed.getTime())) return String(value);
  return parsed.toLocaleString();
}

function formatSkills(value) {
  if (!value) return 'N/A';
  if (Array.isArray(value)) return value.join(', ');
  return String(value)
    .split(',')
    .map((skill) => skill.trim())
    .filter(Boolean)
    .join(', ') || 'N/A';
}

function parseSkillList(value) {
  if (!value) return [];
  if (Array.isArray(value)) {
    return value.map((skill) => String(skill).trim()).filter(Boolean);
  }
  return String(value)
    .split(',')
    .map((skill) => skill.trim())
    .filter(Boolean);
}

function getMatchBadgeClass(score) {
  if (score >= 70) return 'badge-success';
  if (score >= 40) return 'badge-warning';
  return 'badge-neutral';
}

function formatBoolean(value) {
  if (value === null || value === undefined) return 'N/A';
  return value ? 'Yes' : 'No';
}

function extractError(err, fallback) {
  return err?.response?.data?.message || err?.response?.data?.error || fallback;
}
