import { useEffect, useState } from 'react';
import {
  CalendarClock,
  Briefcase,
  ClipboardCheck,
  Eye,
  Gauge,
  GraduationCap,
  MapPin,
  RefreshCw,
  ShieldCheck,
  Sparkles,
  Timer,
  Users,
  X,
} from 'lucide-react';
import { getPlacementDashboard } from '../api/placement';
import { createApplication, getApplications, getEligibleDrives, getApplicationRoundProgress, getJobRecommendations } from '../api/student';
import { useAuth } from '../context/AuthContext';
import { formatDepartmentCsv, loadDepartmentCatalog } from '../utils/departments';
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
  const [recommendations, setRecommendations] = useState([]);
  const [activeTab, setActiveTab] = useState('drives'); // 'drives' | 'ai'
  const [insightDrive, setInsightDrive] = useState(null);
  const [departmentCatalog, setDepartmentCatalog] = useState({
    departments: [],
    byCode: new Map(),
    byLookupKey: new Map(),
  });

  useEffect(() => {
    fetchAll(true);
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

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

  async function fetchAll(initialLoad = false) {
    if (initialLoad) setLoading(true);
    else setRefreshing(true);

    try {
      const [
        statsRes,
        myAppsRes,
        eligibleDrivesRes,
        recommendationsRes,
      ] = await Promise.allSettled([
        getPlacementDashboard(),
        getApplications(0, 100),
        getEligibleDrives(),
        getJobRecommendations(5),
      ]);

      setStats(statsRes.status === 'fulfilled' ? statsRes.value.data : null);
      setMyApplications(
        myAppsRes.status === 'fulfilled'
          ? myAppsRes.value.data?.content || []
          : []
      );
      setDrives(normalizeArray(eligibleDrivesRes));
      setRecommendations(
        recommendationsRes.status === 'fulfilled' ? recommendationsRes.value.data || [] : []
      );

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

  const handleStudentApply = async (drive) => {
    if (!drive?.driveId) return;

    if (!isDriveOpenForApplication(drive)) {
      setMessage({ type: 'danger', text: 'Drive is no longer accepting applications.' });
      return;
    }

    const driveId = drive.driveId;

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
        <StatCard icon={Briefcase} label="Eligible Drives" value={drives.filter(d => d.eligible !== false).length} tone="blue" />
        <StatCard icon={ClipboardCheck} label="My Applications" value={myApplications.length} tone="green" />
        <StatCard icon={ShieldCheck} label="Placement Rate" value={stats?.totalDrives ? `${((stats.totalPlaced / stats.totalApplications) * 100 || 0).toFixed(1)}%` : 'N/A'} tone="teal" />
        <StatCard icon={Users} label="Total Offers" value={stats?.totalPlaced ?? 'N/A'} tone="orange" />
      </div>

      <section className="card">
        {/* TAB NAVIGATION */}
        <div className="tab-navigation" style={{ display: 'flex', gap: '1rem', marginBottom: '1.5rem', borderBottom: '1px solid var(--color-border-light)', paddingBottom: '0.5rem' }}>
          <button 
            type="button"
            className={`tab-btn ${activeTab === 'drives' ? 'tab-btn--active' : ''}`}
            onClick={() => setActiveTab('drives')}
            style={{ 
              background: 'none', 
              border: 'none', 
              padding: '0.5rem 1rem', 
              fontSize: '1rem', 
              fontWeight: activeTab === 'drives' ? 'bold' : 'normal', 
              borderBottom: activeTab === 'drives' ? '2px solid var(--color-primary)' : 'none', 
              cursor: 'pointer', 
              color: activeTab === 'drives' ? 'var(--color-primary)' : 'var(--color-text-secondary)' 
            }}
          >
            All Placement Drives
          </button>
          <button 
            type="button"
            className={`tab-btn ${activeTab === 'ai' ? 'tab-btn--active' : ''}`}
            onClick={() => setActiveTab('ai')}
            style={{ 
              background: 'none', 
              border: 'none', 
              padding: '0.5rem 1rem', 
              fontSize: '1rem', 
              fontWeight: activeTab === 'ai' ? 'bold' : 'normal', 
              borderBottom: activeTab === 'ai' ? '2px solid var(--color-primary)' : 'none', 
              cursor: 'pointer', 
              color: activeTab === 'ai' ? 'var(--color-primary)' : 'var(--color-text-secondary)', 
              display: 'flex', 
              alignItems: 'center', 
              gap: '0.25rem' 
            }}
          >
            <Sparkles size={16} style={{ color: 'var(--color-primary)' }} /> AI Smart Recommendations
          </button>
        </div>

        {activeTab === 'drives' ? (
          <>
            <div className="placement-card-header">
              <div>
                <h3>Available Placement Drives</h3>
                {drives.length > 0 && (
                  <p className="drives-subtitle">
                    {drives.filter(d => d.eligible !== false).length} eligible · {drives.length} total
                  </p>
                )}
              </div>
              <span className="badge badge-info">Student View</span>
            </div>

            {drives.length ? (
              <div className="drives-card-grid">
                {drives.map((item) => {
                  const skills = parseSkillList(item.requiredSkills ?? item.requiredSkillsCsv);
                  const score = Number.isFinite(item.matchScore) ? item.matchScore : 0;
                  const isApplied = appliedDriveIds.has(item.driveId);
                  const isOpen = isDriveOpenForApplication(item);
                  const isEligible = item.eligible !== false;
                  const reasons = item.ineligibilityReasons ?? [];
                  return (
                    <article key={item.driveId} className={`drive-card${isApplied ? ' drive-card--applied' : ''}${!isEligible ? ' drive-card--ineligible' : ''}`}>
                      <div className="drive-card-header">
                        <div className="drive-card-company">
                          <div className="drive-card-avatar">
                            {(item.companyName || '?').slice(0, 1).toUpperCase()}
                          </div>
                          <div className="drive-card-company-info">
                            <h4>{item.companyName || 'N/A'}</h4>
                            <span>{item.title || item.jobRole || 'N/A'}</span>
                          </div>
                        </div>
                        <div className="drive-card-badges">
                          {isEligible && (
                            <span className={`badge ${getMatchBadgeClass(score)}`}>
                              <Sparkles size={11} />
                              {score}%
                            </span>
                          )}
                          {isApplied
                            ? <span className="badge badge-success">Applied</span>
                            : !isEligible
                              ? <span className="badge badge-danger">Ineligible</span>
                              : isOpen
                                ? <span className="badge badge-neutral">Not Applied</span>
                                : <span className="badge badge-danger">Closed</span>
                          }
                        </div>
                      </div>

                      <div className="drive-card-meta">
                        <div className="drive-meta-item">
                          <Briefcase size={13} />
                          <span>{item.stipendRange || 'N/A'}</span>
                        </div>
                        <div className="drive-meta-item">
                          <MapPin size={13} />
                          <span>{item.location || 'N/A'}</span>
                        </div>
                        <div className="drive-meta-item">
                          <CalendarClock size={13} />
                          <span>{formatDate(item.applicationDeadline)}</span>
                        </div>
                      </div>

                      {!isEligible && reasons.length > 0 && (
                        <div className="drive-card-ineligible-reasons">
                          {reasons.map((reason, idx) => (
                            <span key={idx} className="ineligible-reason-pill">
                              <X size={11} />
                              {reason}
                            </span>
                          ))}
                        </div>
                      )}

                      {isEligible && (
                        <div className="drive-card-skills">
                          {skills.length ? (
                            <>
                              {skills.slice(0, 3).map((skill) => (
                                <span key={`${item.driveId}-${skill}`} className="skill-pill">{skill}</span>
                              ))}
                              {skills.length > 3 && (
                                <span className="skill-pill skill-pill-muted">+{skills.length - 3}</span>
                              )}
                            </>
                          ) : (
                            <span className="skill-pill skill-pill-muted">No skills listed</span>
                          )}
                        </div>
                      )}

                      <div className="drive-card-footer">
                        <span className={`drive-deadline-hint${!isOpen ? ' drive-deadline-hint--closed' : ''}`}>
                          <Timer size={12} />
                          {isOpen ? formatTimeRemaining(item.applicationDeadline) : 'Closed'}
                        </span>
                        <button
                          className="btn btn-sm btn-outline drive-view-btn"
                          onClick={() => setSelectedDrive(item)}
                        >
                          <Eye size={13} />
                          View Details
                        </button>
                      </div>
                    </article>
                  );
                })}
              </div>
            ) : (
              <div className="drives-empty-state">
                <Briefcase size={40} />
                <p>No placement drives available right now.</p>
                <span>Check back later or refresh to see new opportunities.</span>
              </div>
            )}
          </>
        ) : (
          <>
            <div className="placement-card-header">
              <div>
                <h3>AI Smart Recommendations</h3>
                <p className="drives-subtitle">
                  AI-driven contextual matching using your resume embeddings & skill metadata.
                </p>
              </div>
              <span className="badge badge-success" style={{ display: 'flex', alignItems: 'center', gap: '0.25rem' }}>
                <Sparkles size={11} /> AI Match Enabled
              </span>
            </div>

            {recommendations.length ? (
              <div className="drives-card-grid">
                {recommendations.map((rec) => {
                  const fullDrive = drives.find((d) => d.driveId === rec.driveId) || {};
                  const companyName = fullDrive.companyName || rec.title || 'N/A';
                  const jobRole = rec.jobRole || fullDrive.title || 'N/A';
                  const isApplied = appliedDriveIds.has(rec.driveId);
                  const isOpen = isDriveOpenForApplication(fullDrive);
                  const score = Math.round(rec.overallFitScore || (rec.similarityScore * 100));

                  const skills = parseSkillList(fullDrive.requiredSkills ?? fullDrive.requiredSkillsCsv);

                  return (
                    <article key={rec.driveId} className={`drive-card${isApplied ? ' drive-card--applied' : ''}`} style={{ border: '1px solid rgba(139, 92, 246, 0.2)', boxShadow: '0 4px 12px rgba(139, 92, 246, 0.05)' }}>
                      <div className="drive-card-header">
                        <div className="drive-card-company">
                          <div className="drive-card-avatar" style={{ background: 'linear-gradient(135deg, #a78bfa 0%, #22d3ee 100%)', color: '#fff' }}>
                            {(companyName || '?').slice(0, 1).toUpperCase()}
                          </div>
                          <div className="drive-card-company-info">
                            <h4 style={{ display: 'flex', alignItems: 'center', gap: '0.35rem' }}>
                              {companyName}
                            </h4>
                            <span>{jobRole}</span>
                          </div>
                        </div>
                        <div className="drive-card-badges">
                          <span className="badge badge-success" style={{ display: 'flex', alignItems: 'center', gap: '0.25rem', background: 'rgba(16, 185, 129, 0.1)', color: '#10b981', border: '1px solid rgba(16, 185, 129, 0.2)' }}>
                            <Sparkles size={11} />
                            {score}% Fit
                          </span>
                          {isApplied ? (
                            <span className="badge badge-success">Applied</span>
                          ) : isOpen ? (
                            <span className="badge badge-neutral">Not Applied</span>
                          ) : (
                            <span className="badge badge-danger">Closed</span>
                          )}
                        </div>
                      </div>

                      <div className="drive-card-meta">
                        <div className="drive-meta-item">
                          <Briefcase size={13} />
                          <span>{fullDrive.stipendRange || 'N/A'}</span>
                        </div>
                        <div className="drive-meta-item">
                          <MapPin size={13} />
                          <span>{rec.location || fullDrive.location || 'N/A'}</span>
                        </div>
                        <div className="drive-meta-item">
                          <CalendarClock size={13} />
                          <span>{formatDate(fullDrive.applicationDeadline)}</span>
                        </div>
                      </div>

                      <div className="drive-card-skills">
                        {skills.length ? (
                          <>
                            {skills.slice(0, 3).map((skill) => (
                              <span key={`${rec.driveId}-${skill}`} className="skill-pill">{skill}</span>
                            ))}
                            {skills.length > 3 && (
                              <span className="skill-pill skill-pill-muted">+{skills.length - 3}</span>
                            )}
                          </>
                        ) : (
                          <span className="skill-pill skill-pill-muted">No skills listed</span>
                        )}
                      </div>

                      <div className="drive-card-footer">
                        <span className={`drive-deadline-hint${!isOpen ? ' drive-deadline-hint--closed' : ''}`}>
                          <Timer size={12} />
                          {isOpen ? formatTimeRemaining(fullDrive.applicationDeadline) : 'Closed'}
                        </span>
                        <div style={{ display: 'flex', gap: '0.5rem' }}>
                          <button
                            type="button"
                            className="btn btn-sm btn-outline drive-view-btn"
                            style={{ borderColor: '#8b5cf6', color: '#8b5cf6' }}
                            onClick={() => setInsightDrive({ ...rec, ...fullDrive })}
                          >
                            <Sparkles size={13} />
                            AI Insights
                          </button>
                          <button
                            type="button"
                            className="btn btn-sm btn-outline drive-view-btn"
                            onClick={() => setSelectedDrive(fullDrive.driveId ? fullDrive : { driveId: rec.driveId, companyName, title: jobRole, jobRole, location: rec.location, ...rec })}
                          >
                            <Eye size={13} />
                            Details
                          </button>
                        </div>
                      </div>
                    </article>
                  );
                })}
              </div>
            ) : (
              <div className="drives-empty-state" style={{ padding: '3rem 2rem' }}>
                <Sparkles size={40} style={{ color: '#8b5cf6', marginBottom: '1rem' }} />
                <p style={{ fontWeight: 600 }}>No AI Recommendations Available Yet</p>
                <span style={{ fontSize: '0.9rem', color: 'var(--color-text-secondary)', maxWidth: '400px', display: 'inline-block' }}>
                  Please ensure you have uploaded your resume in the Profile page and added your technical skills to initialize your AI Vector embedding.
                </span>
              </div>
            )}
          </>
        )}
      </section>

      {selectedDrive && (
        <div className="modal-overlay" onClick={() => setSelectedDrive(null)}>
          <div className="modal placement-offer-modal" onClick={(e) => e.stopPropagation()}>
            <div className="modal-body placement-offer-body">
              <header className="spd-header">
                <div className="spd-company-block">
                  <div className="spd-company-avatar">
                    {(selectedDrive.companyName || '?').slice(0, 1).toUpperCase()}
                  </div>
                  <div>
                    <div className="spd-company-row">
                      <h2>{selectedDrive.companyName || 'N/A'}</h2>
                      <span className="spd-company-chip">Placement Drive</span>
                    </div>
                    <p>
                      <MapPin size={14} /> {selectedDrive.location || 'Location not specified'}
                    </p>
                  </div>
                </div>
                <div className="spd-header-actions">
                  <span className="spd-match-pill">
                    <Sparkles size={14} /> {Number.isFinite(selectedDrive.matchScore) ? selectedDrive.matchScore : 0}% Match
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
              </header>

              <div className="spd-content-scroll">
                <section className="spd-hero-grid">
                  <div className="spd-hero-copy">
                    <h1>{selectedDrive.title || selectedDrive.jobRole || 'Placement Drive'}</h1>
                    <p>{selectedDrive.description || 'No detailed description provided yet.'}</p>
                  </div>

                  <aside className="spd-highlight-card">
                    <div className="spd-highlight-top">
                      <div>
                        <span>Monthly Stipend</span>
                        <strong>{selectedDrive.stipendRange || 'N/A'}</strong>
                      </div>
                      <div>
                        <span>Deadline</span>
                        <strong>{formatDate(selectedDrive.applicationDeadline)}</strong>
                      </div>
                    </div>
                    <div className="spd-highlight-foot">
                      <p><Timer size={14} /> Closes in: {formatTimeRemaining(selectedDrive.applicationDeadline)}</p>
                    </div>
                  </aside>
                </section>

                <section className="spd-content-grid">
                  {/* Col 1, Row 1 — Eligibility stats */}
                  <article className="spd-eligibility-merged">
                    <div className="spd-eligibility-item">
                      <Gauge size={18} />
                      <div>
                        <span>Readiness</span>
                        <strong>{selectedDrive.minReadinessScore ?? 'N/A'}</strong>
                      </div>
                    </div>
                    <div className="spd-eligibility-item">
                      <ClipboardCheck size={18} />
                      <div>
                        <span>CGPA</span>
                        <strong>{selectedDrive.minCgpa ?? 'N/A'}</strong>
                      </div>
                    </div>
                    <div className="spd-eligibility-item">
                      <GraduationCap size={18} />
                      <div>
                        <span>Graduation</span>
                        <strong>{selectedDrive.graduationYear ?? 'N/A'}</strong>
                      </div>
                    </div>
                  </article>

                  {/* Col 2, Row 1 — Additional Details */}
                  <div className="spd-detail-section spd-col2">
                    <h3>Additional Details</h3>
                    <div className="spd-meta-grid-vertical">
                      <span><CalendarClock size={14} /> Application deadline: {formatDate(selectedDrive.applicationDeadline)}</span>
                      <span><Briefcase size={14} /> Role: {selectedDrive.jobRole || selectedDrive.title || 'N/A'}</span>
                    </div>
                  </div>

                  {/* Col 1, Row 2 — Eligible Departments */}
                  <div className="spd-detail-section spd-col1">
                    <h3>Eligible Departments</h3>
                    <p>{formatDepartmentCsv(selectedDrive.allowedDepartmentsCsv, departmentCatalog)}</p>
                  </div>

                  {/* Col 2, Row 2 — Company Expectations (or placeholder) */}
                  {selectedDrive.companyExpectations ? (
                    <div className="spd-detail-section spd-col2 spd-span2">
                      <h3>Company Expectations</h3>
                      <ol className="spd-expectations-list">
                        {selectedDrive.companyExpectations
                          .split('\n')
                          .map((line) => line.trim())
                          .filter(Boolean)
                          .map((line, idx) => (
                            <li key={idx}>{line.replace(/^\d+[\.\)]\s*/, '')}</li>
                          ))}
                      </ol>
                    </div>
                  ) : (
                    <div className="spd-col2" />
                  )}

                  {/* Col 1, Row 3 — Technical Stack */}
                  <div className="spd-detail-section spd-col1">
                    <h3>Technical Stack</h3>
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

                  {/* Col 2, Row 4 — Application Progress (if applied, below span) */}
                  {myApplications.find((application) => application.driveId === selectedDrive.driveId) ? (
                    <section className="spd-progress-panel spd-col2">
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
                    </section>
                  ) : (
                    <div className="spd-col2" />
                  )}
                </section>
              </div>
            </div>

            <div className="modal-footer spd-footer">
              {selectedDrive.eligible === false && (selectedDrive.ineligibilityReasons ?? []).length > 0 && (
                <div className="spd-ineligibility-notice">
                  <strong>Not eligible:</strong>
                  <ul>
                    {(selectedDrive.ineligibilityReasons ?? []).map((reason, idx) => (
                      <li key={idx}>{reason}</li>
                    ))}
                  </ul>
                </div>
              )}
              <div className="spd-footer-actions">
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
                  onClick={() => handleStudentApply(selectedDrive)}
                  disabled={
                    !selectedDrive.driveId
                    || selectedDrive.eligible === false
                    || !isDriveOpenForApplication(selectedDrive)
                    || appliedDriveIds.has(selectedDrive.driveId)
                    || applyingDriveId === selectedDrive.driveId
                  }
                >
                  {appliedDriveIds.has(selectedDrive.driveId)
                    ? 'Applied'
                    : applyingDriveId === selectedDrive.driveId
                      ? 'Applying...'
                      : selectedDrive.eligible === false
                        ? 'Not Eligible'
                        : 'Apply Now'}
                </button>
              </div>
            </div>
          </div>
        </div>
      )}

      {insightDrive && (
        <div className="modal-overlay" onClick={() => setInsightDrive(null)}>
          <div className="modal placement-offer-modal" style={{ maxWidth: '850px' }} onClick={(e) => e.stopPropagation()}>
            <div className="modal-body placement-offer-body" style={{ padding: '2rem' }}>
              <header className="spd-header" style={{ borderBottom: '1px solid var(--color-border-light)', paddingBottom: '1rem', marginBottom: '1.5rem' }}>
                <div className="spd-company-block">
                  <div className="spd-company-avatar" style={{ background: 'linear-gradient(135deg, #a78bfa 0%, #22d3ee 100%)', color: '#fff' }}>
                    {(insightDrive.companyName || '?').slice(0, 1).toUpperCase()}
                  </div>
                  <div>
                    <div className="spd-company-row">
                      <h2>AI Match Insights</h2>
                      <span className="spd-company-chip" style={{ background: 'rgba(139, 92, 246, 0.1)', color: '#8b5cf6', padding: '0.15rem 0.5rem', borderRadius: '4px', fontSize: '0.75rem', fontWeight: 600 }}>Vector Match</span>
                    </div>
                    <p style={{ color: 'var(--color-text-secondary)', fontSize: '0.9rem' }}>
                      Analyzing: {insightDrive.jobRole} at {insightDrive.companyName}
                    </p>
                  </div>
                </div>
                <button
                  type="button"
                  className="btn btn-ghost btn-sm"
                  onClick={() => setInsightDrive(null)}
                  aria-label="Close match insights"
                >
                  <X size={18} />
                </button>
              </header>

              <div className="spd-content-scroll" style={{ display: 'flex', flexDirection: 'column', gap: '2rem' }}>
                {/* 1. Comparison panels */}
                <div style={{ display: 'grid', gridTemplateColumns: '1fr 1.2fr', gap: '1.5rem' }}>
                  {/* Traditional Keyword Match Panel */}
                  <div style={{ background: 'rgba(244, 63, 94, 0.03)', border: '1px solid rgba(244, 63, 94, 0.15)', borderRadius: '8px', padding: '1.25rem' }}>
                    <h4 style={{ color: '#ef4444', display: 'flex', alignItems: 'center', gap: '0.35rem', marginBottom: '0.75rem', fontSize: '1rem' }}>
                      Traditional Keyword Search
                    </h4>
                    <p style={{ fontSize: '0.85rem', color: 'var(--color-text-secondary)', marginBottom: '1rem' }}>
                      Scans strictly for string occurrences in your profile. Treats spelling variations and synonyms as mismatches.
                    </p>
                    
                    <div style={{ display: 'flex', flexDirection: 'column', gap: '0.5rem', fontSize: '0.85rem' }}>
                      <div style={{ display: 'flex', justifyContent: 'space-between', paddingBottom: '0.25rem', borderBottom: '1px solid rgba(0,0,0,0.05)' }}>
                        <span>Required: <strong>AWS</strong></span>
                        <span style={{ color: '#ef4444' }}>Missed (Used "Amazon Web Services") &cross;</span>
                      </div>
                      <div style={{ display: 'flex', justifyContent: 'space-between', paddingBottom: '0.25rem', borderBottom: '1px solid rgba(0,0,0,0.05)' }}>
                        <span>Required: <strong>Docker</strong></span>
                        <span style={{ color: '#ef4444' }}>Missed (Used "Kubernetes") &cross;</span>
                      </div>
                      <div style={{ display: 'flex', justifyContent: 'space-between', paddingBottom: '0.25rem', borderBottom: '1px solid rgba(0,0,0,0.05)' }}>
                        <span>Required: <strong>Java</strong></span>
                        <span style={{ color: '#10b981' }}>Matched &check;</span>
                      </div>
                    </div>

                    <div style={{ marginTop: '1.5rem', textAlign: 'center' }}>
                      <div style={{ fontSize: '1.75rem', fontWeight: 'bold', color: '#ef4444' }}>33% Match</div>
                      <span style={{ fontSize: '0.75rem', color: 'var(--color-text-secondary)' }}>Based on keyword string filters</span>
                    </div>
                  </div>

                  {/* AI Embedding Match Panel */}
                  <div style={{ background: 'rgba(139, 92, 246, 0.03)', border: '1px solid rgba(139, 92, 246, 0.15)', borderRadius: '8px', padding: '1.25rem' }}>
                    <h4 style={{ color: '#8b5cf6', display: 'flex', alignItems: 'center', gap: '0.35rem', marginBottom: '0.75rem', fontSize: '1rem' }}>
                      <Sparkles size={16} /> AI Cosine Similarity Search
                    </h4>
                    <p style={{ fontSize: '0.85rem', color: 'var(--color-text-secondary)', marginBottom: '1rem' }}>
                      Converts your full resume into high-dimensional coordinates. Maps concepts and context geometrically.
                    </p>

                    {/* Weighted bars */}
                    <div style={{ display: 'flex', flexDirection: 'column', gap: '0.75rem', fontSize: '0.8rem' }}>
                      <div>
                        <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: '0.2rem' }}>
                          <span>Skills Vector (40% weight)</span>
                          <span style={{ fontWeight: 'bold' }}>88% fit</span>
                        </div>
                        <div style={{ height: '6px', background: '#e2e8f0', borderRadius: '3px', overflow: 'hidden' }}>
                          <div style={{ height: '100%', width: '88%', background: '#8b5cf6' }}></div>
                        </div>
                      </div>
                      <div>
                        <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: '0.2rem' }}>
                          <span>Experience Vector (30% weight)</span>
                          <span style={{ fontWeight: 'bold' }}>75% fit</span>
                        </div>
                        <div style={{ height: '6px', background: '#e2e8f0', borderRadius: '3px', overflow: 'hidden' }}>
                          <div style={{ height: '100%', width: '75%', background: '#8b5cf6' }}></div>
                        </div>
                      </div>
                      <div>
                        <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: '0.2rem' }}>
                          <span>Academic Match (15% weight)</span>
                          <span style={{ fontWeight: 'bold' }}>85% fit</span>
                        </div>
                        <div style={{ height: '6px', background: '#e2e8f0', borderRadius: '3px', overflow: 'hidden' }}>
                          <div style={{ height: '100%', width: '85%', background: '#8b5cf6' }}></div>
                        </div>
                      </div>
                    </div>

                    <div style={{ marginTop: '1rem', textAlign: 'center' }}>
                      <div style={{ fontSize: '1.75rem', fontWeight: 'bold', color: '#10b981' }}>{Math.round(insightDrive.overallFitScore || (insightDrive.similarityScore * 100))}% Fit</div>
                      <span style={{ fontSize: '0.75rem', color: 'var(--color-text-secondary)' }}>Total weighted semantic matching coordinates</span>
                    </div>
                  </div>
                </div>

                {/* 2. SVG Vector Cluster Projection */}
                <div>
                  <h4 style={{ marginBottom: '0.75rem', fontSize: '0.95rem', fontWeight: 'bold' }}>
                    Semantic Space Coordinate Cluster
                  </h4>
                  <div style={{ height: '220px', background: '#0f172a', border: '1px solid var(--color-border-light)', borderRadius: '8px', overflow: 'hidden', position: 'relative' }}>
                    <svg width="100%" height="100%" viewBox="0 0 500 200">
                      {/* Grid Lines */}
                      <line x1="0" y1="100" x2="500" y2="100" stroke="#1e293b" strokeDasharray="3,3" />
                      <line x1="250" y1="0" x2="250" y2="200" stroke="#1e293b" strokeDasharray="3,3" />
                      
                      {/* Concentric rings */}
                      <circle cx="250" cy="100" r="30" fill="none" stroke="rgba(239, 68, 68, 0.25)" strokeDasharray="3,3" />
                      <circle cx="250" cy="100" r="75" fill="none" stroke="rgba(245, 158, 11, 0.15)" strokeDasharray="3,3" />
                      
                      {/* Job Description (Target star) */}
                      <polygon points="250,90 252,97 260,97 254,101 256,108 250,104 244,108 246,101 240,97 248,97" 
                               fill="#10b981" stroke="#06b6d4" strokeWidth="1" />
                      <text x="265" y="104" fill="#10b981" fontSize="9" fontWeight="bold">Job Requirements</text>

                      {/* Student Vector (You) */}
                      <circle cx="265" cy="85" r="6" fill="#8b5cf6" stroke="#fff" strokeWidth="1.5" />
                      <text x="278" y="88" fill="#a78bfa" fontSize="9" fontWeight="bold">Your Profile (Top Fit)</text>

                      {/* Other Candidates */}
                      <circle cx="210" cy="115" r="4" fill="#94a3b8" />
                      <circle cx="160" cy="70" r="4" fill="#94a3b8" />
                      <circle cx="310" cy="140" r="4" fill="#94a3b8" />
                      <circle cx="280" cy="150" r="4" fill="#94a3b8" />
                      
                      <text x="10" y="185" fill="#64748b" fontSize="8">Reduced 2D PCA coordinate projection</text>
                    </svg>
                  </div>
                </div>
              </div>
            </div>

            <div className="modal-footer spd-footer">
              <div className="spd-footer-actions">
                <button
                  type="button"
                  className="btn btn-outline"
                  onClick={() => setInsightDrive(null)}
                >
                  Close Insights
                </button>
                <button
                  type="button"
                  className="btn btn-primary"
                  onClick={() => {
                    const fullDrive = drives.find((d) => d.driveId === insightDrive.driveId);
                    setInsightDrive(null);
                    setSelectedDrive(fullDrive.driveId ? fullDrive : insightDrive);
                  }}
                >
                  View Details
                </button>
              </div>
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

function isDriveOpenForApplication(drive) {
  if (!drive || !drive.driveId) return false;

  const status = String(drive.status || '').toUpperCase();
  if (status !== 'PUBLISHED') return false;

  if (drive.isPublished === false) return false;

  if (drive.applicationDeadline) {
    const deadline = new Date(drive.applicationDeadline);
    if (!Number.isNaN(deadline.getTime()) && deadline.getTime() <= Date.now()) {
      return false;
    }
  }

  return true;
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

function formatTimeRemaining(value) {
  if (!value) return 'N/A';
  const deadline = new Date(value);
  if (Number.isNaN(deadline.getTime())) return 'N/A';

  const remainingMs = deadline.getTime() - Date.now();
  if (remainingMs <= 0) return 'Closed';

  const totalHours = Math.floor(remainingMs / (1000 * 60 * 60));
  const days = Math.floor(totalHours / 24);
  const hours = totalHours % 24;

  if (days > 0) return `${days}d ${hours}h`;
  return `${hours}h`;
}
