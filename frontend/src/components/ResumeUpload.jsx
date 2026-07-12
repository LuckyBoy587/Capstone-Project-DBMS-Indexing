import { useEffect, useState } from 'react';
import { ChevronRight, Download, FileText, Upload } from 'lucide-react';
import { downloadResume, uploadResume } from '../api/student';

const RESUME_META_KEY = 'itp_resume_meta';
const RESUME_SYNC_EVENT = 'itp-resume-updated';

const getEmbedUrl = (url) => {
  if (!url) return '';
  // Try to match google drive view URL: /file/d/ID/view...
  let match = url.match(/\/file\/d\/([a-zA-Z0-9_-]+)/);
  if (match && match[1]) {
    return `https://drive.google.com/file/d/${match[1]}/preview`;
  }
  // Try to match google drive open URL: ?id=ID
  match = url.match(/[?&]id=([a-zA-Z0-9_-]+)/);
  if (match && match[1]) {
    return `https://drive.google.com/file/d/${match[1]}/preview`;
  }
  // Try to match google docs: /document/d/ID/edit...
  match = url.match(/\/document\/d\/([a-zA-Z0-9_-]+)/);
  if (match && match[1]) {
    return `https://docs.google.com/document/d/${match[1]}/preview`;
  }
  return url;
};

export default function ResumeUpload({
  view = 'controls',
  previewOpen = false,
  onTogglePreview = () => {},
  onClosePreview = () => {},
}) {
  const [uploading, setUploading] = useState(false);
  const [message, setMessage] = useState(null);
  const [resumeMeta, setResumeMeta] = useState(null);
  const [hasResume, setHasResume] = useState(false);
  const [previewUrl, setPreviewUrl] = useState('');
  const [showModal, setShowModal] = useState(false);
  const [driveUrlInput, setDriveUrlInput] = useState('');
  const [modalMessage, setModalMessage] = useState('');

  const showControls = view === 'controls';
  const showPreview = view === 'preview';

  useEffect(() => {
    const cachedMeta = localStorage.getItem(RESUME_META_KEY);
    if (cachedMeta) {
      try {
        const parsed = JSON.parse(cachedMeta);
        if (parsed?.resumeDriveUrl) {
          setResumeMeta(parsed);
          setHasResume(true);
          setPreviewUrl(getEmbedUrl(parsed.resumeDriveUrl));
        }
      } catch {
        localStorage.removeItem(RESUME_META_KEY);
      }
    }

    checkResumeAvailability();

    const handleResumeSync = () => {
      const refreshedMeta = localStorage.getItem(RESUME_META_KEY);
      if (refreshedMeta) {
        try {
          const parsed = JSON.parse(refreshedMeta);
          if (parsed?.resumeDriveUrl) {
            setResumeMeta(parsed);
            setHasResume(true);
            setPreviewUrl(getEmbedUrl(parsed.resumeDriveUrl));
            return;
          }
        } catch {
          localStorage.removeItem(RESUME_META_KEY);
        }
      }
      checkResumeAvailability();
    };

    window.addEventListener(RESUME_SYNC_EVENT, handleResumeSync);

    return () => {
      window.removeEventListener(RESUME_SYNC_EVENT, handleResumeSync);
    };
  }, []);

  const checkResumeAvailability = async () => {
    try {
      const data = await downloadResume();
      if (data && data.resumeDriveUrl) {
        setHasResume(true);
        const meta = {
          fileName: data.fileName || 'Google Drive Resume',
          uploadedAt: data.uploadedAt,
          resumeDriveUrl: data.resumeDriveUrl,
        };
        setResumeMeta(meta);
        localStorage.setItem(RESUME_META_KEY, JSON.stringify(meta));
        setPreviewUrl(getEmbedUrl(data.resumeDriveUrl));
      } else {
        setHasResume(false);
        setPreviewUrl('');
      }
    } catch (err) {
      if (err.response?.status === 404) {
        setHasResume(false);
        setPreviewUrl('');
        return;
      }
      setMessage({
        type: 'danger',
        text: err.response?.data?.message || 'Unable to fetch resume details right now.',
      });
    }
  };

  const handleOpenUploadModal = () => {
    setMessage(null);
    setModalMessage('');
    setDriveUrlInput(resumeMeta?.resumeDriveUrl || '');
    setShowModal(true);
  };

  const handleSaveUrl = async () => {
    setModalMessage('');
    const trimmedUrl = driveUrlInput.trim();
    if (!trimmedUrl) {
      setModalMessage('Please enter a valid URL.');
      return;
    }

    try {
      new URL(trimmedUrl);
    } catch (_) {
      setModalMessage('Please enter a valid absolute URL (e.g. starting with https://).');
      return;
    }

    setUploading(true);
    try {
      const { data } = await uploadResume(trimmedUrl);
      const nextMeta = {
        fileName: data?.fileName || 'Google Drive Resume',
        uploadedAt: data?.uploadedAt || new Date().toISOString(),
        resumeDriveUrl: trimmedUrl,
      };

      setResumeMeta(nextMeta);
      setHasResume(true);
      localStorage.setItem(RESUME_META_KEY, JSON.stringify(nextMeta));
      window.dispatchEvent(new Event(RESUME_SYNC_EVENT));
      setPreviewUrl(getEmbedUrl(trimmedUrl));

      setMessage({
        type: 'success',
        text: data?.message || 'Resume link updated successfully.',
      });
      setShowModal(false);
    } catch (err) {
      setModalMessage(
        err.response?.data?.message || 'Failed to update resume link. Please check the URL and try again.'
      );
    } finally {
      setUploading(false);
    }
  };

  const handleDownload = () => {
    if (resumeMeta?.resumeDriveUrl) {
      window.open(resumeMeta.resumeDriveUrl, '_blank', 'noopener,noreferrer');
    } else {
      setMessage({
        type: 'danger',
        text: 'No resume URL available to view/download.',
      });
    }
  };

  if (showPreview) {
    return (
      <div className="card resume-preview-panel">
        <div className="profile-section-header">
          <h4 className="profile-section-title">Resume Preview</h4>
          <button
            className="btn btn-ghost btn-sm"
            onClick={onClosePreview}
            type="button"
            aria-label="Close preview"
          >
            x
          </button>
        </div>
        <div className="resume-preview-frame resume-preview-panel-frame">
          {!hasResume && (
            <div className="resume-preview-empty">
              Provide a resume Drive URL to see a preview here.
            </div>
          )}

          {hasResume && !previewUrl && (
            <div className="resume-preview-empty">
              Preview is not available for this link format. Please view or download the link directly.
            </div>
          )}

          {hasResume && previewUrl && (
            <iframe
              title="Resume preview"
              src={previewUrl}
              width="100%"
              height="100%"
              className="resume-preview-iframe"
            />
          )}
        </div>
      </div>
    );
  }

  if (showControls) {
    return (
      <div className="card">
        <div className="profile-section-header">
          <h3 className="profile-section-title">Resume</h3>
          {hasResume && (
            <button
              className="btn btn-ghost btn-sm"
              onClick={onTogglePreview}
              disabled={uploading}
              type="button"
              aria-label={previewOpen ? 'Close preview' : 'Open preview'}
            >
              <ChevronRight
                size={16}
                style={{
                  transform: previewOpen ? 'rotate(180deg)' : 'rotate(0deg)',
                  transition: 'all 0.3s ease',
                }}
              />
            </button>
          )}
        </div>

        <div className="profile-fields">
          <div className="profile-field">
            <div className="profile-field-icon">
              <FileText size={18} />
            </div>
            <div className="profile-field-content">
              <span className="profile-field-label">Current Resume URL</span>
              <span className="profile-field-value" style={{ wordBreak: 'break-all' }}>
                {hasResume && resumeMeta?.resumeDriveUrl ? (
                  <a
                    href={resumeMeta.resumeDriveUrl}
                    target="_blank"
                    rel="noopener noreferrer"
                    className="text-primary hover:underline"
                    style={{ textDecoration: 'underline' }}
                  >
                    {resumeMeta.resumeDriveUrl}
                  </a>
                ) : (
                  'No resume URL set yet'
                )}
              </span>
            </div>
          </div>

          {hasResume && (
            <div className="profile-field">
              <div className="profile-field-icon">
                <Upload size={18} />
              </div>
              <div className="profile-field-content">
                <span className="profile-field-label">Linked On</span>
                <span className="profile-field-value">
                  {resumeMeta?.uploadedAt
                    ? new Date(resumeMeta.uploadedAt).toLocaleString()
                    : 'Link date unavailable'}
                </span>
              </div>
            </div>
          )}
        </div>

        <div className="resume-actions" style={{ display: 'flex', gap: '0.75rem', marginTop: '1rem' }}>
          {hasResume && (
            <button
              className="btn btn-outline"
              onClick={handleDownload}
              disabled={uploading}
              type="button"
              style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}
            >
              <Download size={16} />
              Open / View
            </button>
          )}

          <button
            className="btn btn-primary"
            onClick={handleOpenUploadModal}
            disabled={uploading}
            type="button"
            style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}
          >
            <Upload size={16} />
            {hasResume ? 'Replace Link' : 'Set Resume Link'}
          </button>
        </div>

        {message?.type === 'danger' && (
          <div className="form-error resume-feedback" style={{ marginTop: '1rem' }}>
            {message.text}
          </div>
        )}

        {message?.type === 'success' && (
          <div className="alert alert-success resume-feedback" style={{ marginTop: '1rem' }}>
            {message.text}
          </div>
        )}

        {showModal && (
          <div className="modal-overlay" onClick={() => setShowModal(false)}>
            <div className="modal" onClick={(e) => e.stopPropagation()}>
              <div className="modal-header">
                <h3>{hasResume ? 'Replace Resume Link' : 'Set Resume Link'}</h3>
                <button
                  className="btn btn-ghost btn-sm"
                  onClick={() => setShowModal(false)}
                  style={{ fontSize: '1.25rem', lineHeight: '1' }}
                >
                  ×
                </button>
              </div>
              <div className="modal-body" style={{ display: 'flex', flexDirection: 'column', gap: '1rem' }}>
                <p style={{ color: 'var(--text-secondary)', fontSize: '0.9rem', margin: 0 }}>
                  Provide a public link to your resume (e.g., from Google Drive, OneDrive, or Dropbox).
                </p>
                <div style={{ display: 'flex', flexDirection: 'column', gap: '0.5rem' }}>
                  <label htmlFor="resume-url-input" style={{ fontWeight: '500', fontSize: '0.875rem' }}>
                    Public URL
                  </label>
                  <input
                    id="resume-url-input"
                    type="url"
                    className="form-control"
                    placeholder="https://drive.google.com/file/d/..."
                    value={driveUrlInput}
                    onChange={(e) => setDriveUrlInput(e.target.value)}
                    style={{
                      width: '100%',
                      padding: '0.75rem',
                      borderRadius: '8px',
                      border: '1px solid var(--border-color)',
                      backgroundColor: 'var(--bg-input, transparent)',
                      color: 'var(--text-color)',
                      outline: 'none',
                    }}
                    required
                  />
                </div>
                <div
                  style={{
                    backgroundColor: 'rgba(59, 130, 246, 0.1)',
                    borderLeft: '4px solid #3b82f6',
                    padding: '0.75rem',
                    borderRadius: '4px',
                    fontSize: '0.8rem',
                    color: 'var(--text-secondary)',
                  }}
                >
                  <strong>Important:</strong> Set link visibility to <strong>"Anyone with the link can view"</strong> so recruiters and faculty mentors can review it.
                </div>
                {modalMessage && (
                  <div className="form-error" style={{ margin: 0 }}>
                    {modalMessage}
                  </div>
                )}
              </div>
              <div className="modal-footer" style={{ display: 'flex', justifyContent: 'flex-end', gap: '0.75rem' }}>
                <button
                  className="btn btn-outline"
                  onClick={() => setShowModal(false)}
                  disabled={uploading}
                  type="button"
                >
                  Cancel
                </button>
                <button
                  className="btn btn-primary"
                  onClick={handleSaveUrl}
                  disabled={uploading}
                  type="button"
                >
                  {uploading ? 'Saving...' : 'Save Link'}
                </button>
              </div>
            </div>
          </div>
        )}
      </div>
    );
  }

  return null;
}
