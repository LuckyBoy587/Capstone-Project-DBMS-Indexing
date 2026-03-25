import { useEffect, useRef, useState } from 'react';
import { ChevronRight, Download, FileText, Upload } from 'lucide-react';
import { downloadResume, uploadResume } from '../api/student';

const MAX_RESUME_SIZE = 1.5 * 1024 * 1024;
const ALLOWED_EXTENSIONS = ['pdf', 'doc', 'docx'];
const RESUME_META_KEY = 'itp_resume_meta';
const RESUME_SYNC_EVENT = 'itp-resume-updated';

export default function ResumeUpload({
  view = 'controls',
  previewOpen = false,
  onTogglePreview = () => {},
  onClosePreview = () => {},
}) {
  const fileInputRef = useRef(null);
  const previewUrlRef = useRef(null);
  const [uploading, setUploading] = useState(false);
  const [downloading, setDownloading] = useState(false);
  const [message, setMessage] = useState(null);
  const [resumeMeta, setResumeMeta] = useState(null);
  const [hasResume, setHasResume] = useState(false);
  const [previewUrl, setPreviewUrl] = useState('');

  const showControls = view === 'controls';
  const showPreview = view === 'preview';
  const previewSrc = previewUrl
    ? `${previewUrl}#toolbar=0&navpanes=0&scrollbar=0&statusbar=0&messages=0&view=FitH&zoom=page-fit`
    : '';

  useEffect(() => {
    const cachedMeta = localStorage.getItem(RESUME_META_KEY);
    let cachedFileName = '';

    if (cachedMeta) {
      try {
        const parsed = JSON.parse(cachedMeta);
        if (parsed?.fileName) {
          setResumeMeta(parsed);
          cachedFileName = parsed.fileName;
        }
      } catch {
        localStorage.removeItem(RESUME_META_KEY);
      }
    }

    checkResumeAvailability(cachedFileName);

    const handleResumeSync = () => {
      const refreshedMeta = localStorage.getItem(RESUME_META_KEY);
      let refreshedFileName = '';
      if (refreshedMeta) {
        try {
          const parsed = JSON.parse(refreshedMeta);
          if (parsed?.fileName) {
            setResumeMeta(parsed);
            refreshedFileName = parsed.fileName;
          }
        } catch {
          localStorage.removeItem(RESUME_META_KEY);
        }
      }
      checkResumeAvailability(refreshedFileName);
    };

    window.addEventListener(RESUME_SYNC_EVENT, handleResumeSync);

    return () => {
      window.removeEventListener(RESUME_SYNC_EVENT, handleResumeSync);
      if (previewUrlRef.current) {
        window.URL.revokeObjectURL(previewUrlRef.current);
      }
    };
  }, []);

  const resolveExtension = (fileName = '') =>
    fileName.split('.').pop()?.toLowerCase() || '';

  const isPreviewablePdf = (fileName = '', mimeType = '') => {
    const extension = resolveExtension(fileName);
    if (extension) {
      return extension === 'pdf';
    }
    return mimeType === 'application/pdf';
  };

  const updatePreview = (blob, fileName = '') => {
    if (!isPreviewablePdf(fileName, blob?.type || '')) {
      if (previewUrlRef.current) {
        window.URL.revokeObjectURL(previewUrlRef.current);
        previewUrlRef.current = null;
      }
      setPreviewUrl('');
      return;
    }

    const nextPreviewUrl = window.URL.createObjectURL(blob);
    if (previewUrlRef.current) {
      window.URL.revokeObjectURL(previewUrlRef.current);
    }
    previewUrlRef.current = nextPreviewUrl;
    setPreviewUrl(nextPreviewUrl);
  };

  const checkResumeAvailability = async (fileNameHint = '') => {
    try {
      const blob = await downloadResume();
      if (blob && blob.size > 0) {
        setHasResume(true);
        updatePreview(blob, fileNameHint);
      }
    } catch (err) {
      if (err.response?.status === 404) {
        setHasResume(false);
        return;
      }
      setMessage({
        type: 'danger',
        text: err.response?.data?.message || 'Unable to fetch resume details right now.',
      });
    }
  };

  const handlePickFile = () => {
    setMessage(null);
    fileInputRef.current?.click();
  };

  const handleFileChange = async (event) => {
    const selectedFile = event.target.files?.[0];
    event.target.value = '';

    if (!selectedFile) {
      return;
    }

    const extension = selectedFile.name.split('.').pop()?.toLowerCase();
    if (!extension || !ALLOWED_EXTENSIONS.includes(extension)) {
      setMessage({
        type: 'danger',
        text: 'Only .pdf, .doc, and .docx files are allowed.',
      });
      return;
    }

    if (selectedFile.size > MAX_RESUME_SIZE) {
      setMessage({
        type: 'danger',
        text: 'File size must be 1.5MB or smaller.',
      });
      return;
    }

    setUploading(true);
    setMessage(null);

    try {
      const { data } = await uploadResume(selectedFile);
      const nextMeta = {
        fileName: data?.fileName || selectedFile.name,
        uploadedAt: data?.uploadedAt || new Date().toISOString(),
      };

      setResumeMeta(nextMeta);
      setHasResume(true);
      localStorage.setItem(RESUME_META_KEY, JSON.stringify(nextMeta));
      window.dispatchEvent(new Event(RESUME_SYNC_EVENT));
      updatePreview(selectedFile, nextMeta.fileName);

      setMessage({
        type: 'success',
        text: data?.message || 'Resume uploaded successfully.',
      });
    } catch (err) {
      setMessage({
        type: 'danger',
        text: err.response?.data?.message || 'Failed to upload resume. Please try again.',
      });
    } finally {
      setUploading(false);
    }
  };

  const handleDownload = async () => {
    setDownloading(true);
    setMessage(null);

    try {
      const blob = await downloadResume();
      const fileUrl = window.URL.createObjectURL(blob);
      const link = document.createElement('a');
      link.href = fileUrl;
      link.download = resumeMeta?.fileName || 'resume.pdf';
      document.body.appendChild(link);
      link.click();
      link.remove();
      window.URL.revokeObjectURL(fileUrl);
    } catch (err) {
      setMessage({
        type: 'danger',
        text: err.response?.data?.message || 'Failed to download resume.',
      });
    } finally {
      setDownloading(false);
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
              Upload a resume to see a quick preview here.
            </div>
          )}

          {hasResume && !previewUrl && (
            <div className="resume-preview-empty">
              Preview is available for PDF files. Use Download Resume for this file.
            </div>
          )}

          {hasResume && previewUrl && (
            <iframe
              title="Resume preview"
              src={previewSrc}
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
              disabled={uploading || downloading}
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
              <span className="profile-field-label">Current Resume</span>
              <span className="profile-field-value">
                {hasResume
                  ? resumeMeta?.fileName || 'Resume uploaded'
                  : 'No resume uploaded yet'}
              </span>
            </div>
          </div>

          {hasResume && (
            <div className="profile-field">
              <div className="profile-field-icon">
                <Upload size={18} />
              </div>
              <div className="profile-field-content">
                <span className="profile-field-label">Uploaded On</span>
                <span className="profile-field-value">
                  {resumeMeta?.uploadedAt
                    ? new Date(resumeMeta.uploadedAt).toLocaleString()
                    : 'Upload date unavailable'}
                </span>
              </div>
            </div>
          )}
        </div>

        <div className="resume-actions">
          {hasResume && (
            <button
              className="btn btn-outline"
              onClick={handleDownload}
              disabled={downloading || uploading}
              type="button"
            >
              <Download size={16} />
              {downloading ? 'Downloading...' : 'Download Resume'}
            </button>
          )}

          <button
            className="btn btn-primary"
            onClick={handlePickFile}
            disabled={uploading || downloading}
            type="button"
          >
            <Upload size={16} />
            {uploading ? 'Uploading...' : hasResume ? 'Replace Resume' : 'Upload Resume'}
          </button>
        </div>

        {message?.type === 'danger' && (
          <div className="form-error resume-feedback">
            {message.text}
          </div>
        )}

        {message?.type === 'success' && (
          <div className="alert alert-success resume-feedback">
            {message.text}
          </div>
        )}

        <input
          ref={fileInputRef}
          type="file"
          accept=".pdf,.doc,.docx"
          onChange={handleFileChange}
          style={{ display: 'none' }}
        />
      </div>
    );
  }

  return null;
}
