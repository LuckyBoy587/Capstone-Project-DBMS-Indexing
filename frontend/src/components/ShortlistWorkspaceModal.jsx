import { ArrowRight, Search, X } from 'lucide-react';

function formatStageLabel(status) {
  return String(status || '')
    .replace('_', ' ')
    .replace(/\b\w/g, (ch) => ch.toUpperCase());
}

function formatReadiness(value) {
  const numeric = Number(value);
  if (!Number.isFinite(numeric) || numeric <= 0) return 'N/A';
  return numeric.toFixed(1);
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
  if (!isOpen || !shortlistContext) {
    return null;
  }

  const allVisibleSelected =
    shortlistContext.filteredCandidates.length > 0
      && shortlistContext.filteredCandidates.every(({ application }) => shortlistContext.selectedSet.has(application.applicationId));

  return (
    <div className="modal-overlay" onClick={onClose}>
      <div className="modal shortlist-modal" onClick={(e) => e.stopPropagation()}>
        <div className="modal-header shortlist-header">
          <div>
            <span className="shortlist-kicker">Round Finalization Workspace</span>
            <h2>
              {shortlistContext.sourceRound.roundName}
              <ArrowRight size={16} />
              {shortlistContext.targetRound?.roundName || 'Next Round'}
            </h2>
            <p>
              Choose candidates to advance. Everyone not shortlisted here will be rejected for this source round.
            </p>
          </div>
          <button className="btn btn-ghost btn-sm" onClick={onClose}>
            <X size={18} />
          </button>
        </div>

        <form onSubmit={onSubmit}>
          <div className="modal-body shortlist-body">
            <div className="shortlist-toolbar">
              <label className="shortlist-search">
                <Search size={15} />
                <input
                  value={shortlistSearch}
                  onChange={(e) => onSearchChange(e.target.value)}
                  placeholder="Search by name, roll number or department"
                />
              </label>
              <button type="button" className="btn btn-outline btn-sm" onClick={onToggleSelectAllVisible}>
                {allVisibleSelected ? 'Clear Visible' : 'Select Visible'}
              </button>
            </div>

            <div className="shortlist-stats">
              <span className="shortlist-chip">Pool: {shortlistContext.candidateIds.length}</span>
              <span className="shortlist-chip success">Shortlisted: {shortlistContext.shortlistedIds.length}</span>
              <span className="shortlist-chip danger">Auto Rejected: {shortlistContext.rejectedIds.length}</span>
            </div>

            <div className="shortlist-list" role="list">
              {shortlistContext.filteredCandidates.length ? (
                shortlistContext.filteredCandidates.map(({ application, roundEntry }) => {
                  const applicationId = application?.applicationId;
                  const isSelected = shortlistContext.selectedSet.has(applicationId);
                  return (
                    <label key={applicationId} className={`shortlist-item ${isSelected ? 'selected' : ''}`}>
                      <input
                        type="checkbox"
                        checked={isSelected}
                        onChange={() => onToggleShortlistCandidate(applicationId)}
                      />
                      <div className="shortlist-item-main">
                        <strong>{application?.studentName || 'Student'}</strong>
                        <span>
                          {application?.studentRollNo || 'N/A'} • {application?.department || 'N/A'}
                        </span>
                      </div>
                      <div className="shortlist-item-meta">
                        <span>Readiness {formatReadiness(application?.readinessScoreAtApplication)}</span>
                        <span className="shortlist-item-status">{formatStageLabel(roundEntry?.status)}</span>
                      </div>
                    </label>
                  );
                })
              ) : (
                <div className="shortlist-empty">No candidates match this search.</div>
              )}
            </div>

            <div className="form-group">
              <label className="form-label">Decision Notes (Optional)</label>
              <textarea
                className="form-input"
                rows="3"
                value={shortlistNotes}
                onChange={(e) => onNotesChange(e.target.value)}
                placeholder="Shared notes for this shortlist decision"
              />
            </div>
          </div>

          <div className="modal-footer shortlist-footer">
            <div className="shortlist-summary">
              <span>{shortlistContext.shortlistedIds.length} moving to next round</span>
              <span>{shortlistContext.rejectedIds.length} rejected in source round</span>
            </div>
            <div className="shortlist-footer-actions">
              <button type="button" className="btn btn-outline" onClick={onClose}>
                Cancel
              </button>
              <button
                type="submit"
                className="btn btn-primary"
                disabled={savingShortlist || shortlistContext.shortlistedIds.length === 0}
              >
                {savingShortlist ? 'Finalizing...' : 'Finalize Shortlist'}
              </button>
            </div>
          </div>
        </form>
      </div>
    </div>
  );
}
