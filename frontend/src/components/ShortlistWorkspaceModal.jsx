import { ArrowRight, CheckCircle2, ChevronRight, Star, Search, Users, X, XCircle } from 'lucide-react';

function formatStageLabel(status) {
  return String(status || '')
    .replace('_', ' ')
    .replace(/\b\w/g, (ch) => ch.toUpperCase());
}

function getInitials(name) {
  return String(name || 'S')
    .split(' ')
    .slice(0, 2)
    .map((w) => w[0])
    .join('')
    .toUpperCase();
}

function ReadinessScore({ value }) {
  const numeric = Number(value);
  if (!Number.isFinite(numeric) || numeric <= 0) {
    return <span className="sw-readiness sw-readiness--na">N/A</span>;
  }
  const score = numeric.toFixed(1);
  const cls = numeric >= 7 ? 'high' : numeric >= 4 ? 'mid' : 'low';
  return <span className={`sw-readiness sw-readiness--${cls}`}>{score}</span>;
}

export default function ShortlistWorkspaceModal({
  isOpen,
  shortlistContext,
  shortlistSearch,
  shortlistNotes,
  savingShortlist,
  onClose,
  onSubmit,
  onSearchChange,
  onNotesChange,
  onToggleSelectAllVisible,
  onToggleShortlistCandidate,
}) {
  if (!isOpen || !shortlistContext) return null;

  const {
    filteredCandidates,
    candidateIds,
    shortlistedIds,
    rejectedIds,
    selectedSet,
    sourceRound,
    targetRound,
  } = shortlistContext;

  const isFinalRound = !targetRound;

  const allVisibleSelected =
    filteredCandidates.length > 0 &&
    filteredCandidates.every(({ application }) => selectedSet.has(application.applicationId));

  const total = candidateIds.length;
  const shortlistedCount = shortlistedIds.length;
  const progressPct = total > 0 ? Math.round((shortlistedCount / total) * 100) : 0;

  return (
    <div className="modal-overlay" onClick={onClose}>
      <div className="modal sw-modal" onClick={(e) => e.stopPropagation()}>

        {/* ── Header ── */}
        <div className="sw-header">
          <div className="sw-header-left">
            <span className="sw-kicker">
              {isFinalRound ? 'Final Selection Workspace' : 'Round Finalization Workspace'}
            </span>
            <div className="sw-round-path">
              <span className="sw-round-badge sw-round-badge--source">{sourceRound.roundName}</span>
              <ChevronRight size={13} className="sw-round-arrow" />
              {isFinalRound ? (
                <span className="sw-round-badge sw-round-badge--final">
                  <Star size={11} /> Final Selection
                </span>
              ) : (
                <span className="sw-round-badge sw-round-badge--target">
                  {targetRound.roundName}
                </span>
              )}
            </div>
            <p className="sw-subtitle">
              {isFinalRound
                ? 'Select candidates to place. Unselected candidates will be rejected. The drive will be marked as completed.'
                : 'Select candidates to advance. Unselected candidates will be rejected from this round.'}
            </p>
          </div>
          <button className="btn btn-ghost btn-sm" onClick={onClose} aria-label="Close">
            <X size={18} />
          </button>
        </div>

        <form onSubmit={onSubmit} className="sw-form">
          <div className="sw-body">

            {/* ── Left Panel: Candidate List ── */}
            <div className="sw-panel-list">
              <div className="sw-toolbar">
                <label className="sw-search">
                  <Search size={14} />
                  <input
                    value={shortlistSearch}
                    onChange={(e) => onSearchChange(e.target.value)}
                    placeholder="Search name, roll no. or department…"
                  />
                </label>
                <button
                  type="button"
                  className="btn btn-outline btn-sm"
                  onClick={onToggleSelectAllVisible}
                >
                  {allVisibleSelected ? 'Clear visible' : 'Select visible'}
                </button>
              </div>

              <div className="sw-list" role="list">
                {filteredCandidates.length ? (
                  filteredCandidates.map(({ application, roundEntry }) => {
                    const applicationId = application?.applicationId;
                    const isSelected = selectedSet.has(applicationId);
                    return (
                      <label
                        key={applicationId}
                        className={`sw-item${isSelected ? ' sw-item--selected' : ''}`}
                      >
                        <input
                          type="checkbox"
                          className="sw-item-checkbox"
                          checked={isSelected}
                          onChange={() => onToggleShortlistCandidate(applicationId)}
                        />
                        <div className="sw-item-avatar" aria-hidden="true">
                          {getInitials(application?.studentName)}
                        </div>
                        <div className="sw-item-info">
                          <span className="sw-item-name">
                            {application?.studentName || 'Student'}
                          </span>
                          <span className="sw-item-meta">
                            {application?.studentRollNo || '—'}&nbsp;&middot;&nbsp;{application?.department || '—'}
                          </span>
                        </div>
                        <div className="sw-item-right">
                          <ReadinessScore value={application?.readinessScoreAtApplication} />
                          <span className="sw-item-status">
                            {formatStageLabel(roundEntry?.status)}
                          </span>
                        </div>
                      </label>
                    );
                  })
                ) : (
                  <div className="sw-empty">
                    <Search size={28} />
                    <span>No candidates match this search</span>
                  </div>
                )}
              </div>
            </div>

            {/* ── Right Panel: Summary + Notes ── */}
            <aside className="sw-panel-side">
              <div className="sw-stats-card">
                <h3 className="sw-stats-title">Selection Summary</h3>

                <div className="sw-progress-wrap">
                  <div className="sw-progress-bar">
                    <div className="sw-progress-fill" style={{ width: `${progressPct}%` }} />
                  </div>
                  <span className="sw-progress-label">{progressPct}% of pool advancing</span>
                </div>

                <div className="sw-stat-list">
                  <div className="sw-stat">
                    <div className="sw-stat-icon">
                      <Users size={14} />
                    </div>
                    <div className="sw-stat-body">
                      <span className="sw-stat-val">{total}</span>
                      <span className="sw-stat-lbl">Total Pool</span>
                    </div>
                  </div>
                  <div className="sw-stat sw-stat--success">
                    <div className="sw-stat-icon">
                      <CheckCircle2 size={14} />
                    </div>
                    <div className="sw-stat-body">
                      <span className="sw-stat-val">{shortlistedCount}</span>
                      <span className="sw-stat-lbl">{isFinalRound ? 'Selected' : 'Advancing'}</span>
                    </div>
                  </div>
                  <div className="sw-stat sw-stat--danger">
                    <div className="sw-stat-icon">
                      <XCircle size={14} />
                    </div>
                    <div className="sw-stat-body">
                      <span className="sw-stat-val">{rejectedIds.length}</span>
                      <span className="sw-stat-lbl">Rejected</span>
                    </div>
                  </div>
                </div>
              </div>

              <div className="sw-notes-group">
                <span className="form-label">Decision Notes</span>
                <span className="sw-notes-hint">Optional — visible to your team</span>
                <textarea
                  className="form-input sw-notes-input"
                  rows="6"
                  value={shortlistNotes}
                  onChange={(e) => onNotesChange(e.target.value)}
                  placeholder="Rationale, criteria used, or any notes for this round decision…"
                />
              </div>
            </aside>
          </div>

          {/* ── Footer ── */}
          <div className="sw-footer">
            <p className="sw-footer-note">
              {isFinalRound ? (
                <>
                  <strong>{shortlistedCount}</strong> will be placed&ensp;&middot;&ensp;
                  <strong>{rejectedIds.length}</strong> will be rejected&ensp;&middot;&ensp;drive will be completed
                </>
              ) : (
                <>
                  <strong>{shortlistedCount}</strong> advancing to{' '}
                  <em>{targetRound.roundName}</em>
                  &ensp;&middot;&ensp;
                  <strong>{rejectedIds.length}</strong> will be rejected
                </>
              )}
            </p>
            <div className="sw-footer-actions">
              <button type="button" className="btn btn-outline" onClick={onClose}>
                Cancel
              </button>
              <button
                type="submit"
                className="btn btn-primary"
                disabled={savingShortlist || shortlistedCount === 0}
              >
                {savingShortlist
                  ? 'Finalizing…'
                  : isFinalRound
                    ? 'Confirm Selection & Complete Drive'
                    : 'Finalize Shortlist'}
                {!savingShortlist && <ArrowRight size={15} />}
              </button>
            </div>
          </div>
        </form>
      </div>
    </div>
  );
}
