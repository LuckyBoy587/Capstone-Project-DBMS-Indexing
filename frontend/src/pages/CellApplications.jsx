import { useState, useEffect, useCallback, useMemo, useRef } from 'react';
import {
  Search,
  ChevronLeft,
  ChevronRight,
  ChevronDown,
  Building2,
  CheckCircle2,
  XCircle,
  AlertCircle,
  Eye,
  RefreshCw,
  Filter,
} from 'lucide-react';
import { listPlacementDrives, getApplicationsByDrive, getDriveApplicationRoundProgress } from '../api/placement';
import './Applications.css';

const STATUS_CONFIG = {
  pending_mentor_approval: { label: 'Awaiting Mentor', badge: 'badge-warning', icon: RefreshCw, color: '#f59e0b' },
  approved_by_mentor: { label: 'Mentor Approved', badge: 'badge-success', icon: CheckCircle2, color: '#10b981' },
  applied:      { label: 'Applied',      badge: 'badge-info',    icon: RefreshCw, color: '#3b82f6' },
  shortlisted:  { label: 'Shortlisted',  badge: 'badge-warning', icon: AlertCircle, color: '#f59e0b' },
  interviewed:  { label: 'Interviewed',  badge: 'badge-primary', icon: Eye, color: '#6366f1' },
  placed:       { label: 'Placed',       badge: 'badge-success', icon: CheckCircle2, color: '#10b981' },
  rejected:     { label: 'Rejected',     badge: 'badge-danger',  icon: XCircle, color: '#ef4444' },
};

const STAT_TYPES = ['ALL', 'PENDING_MENTOR_APPROVAL', 'APPROVED_BY_MENTOR', 'APPLIED', 'SHORTLISTED', 'INTERVIEWED', 'PLACED', 'REJECTED'];

const EMPTY_COUNTS = {
  ALL: 0,
  PENDING_MENTOR_APPROVAL: 0,
  APPROVED_BY_MENTOR: 0,
  APPLIED: 0,
  SHORTLISTED: 0,
  INTERVIEWED: 0,
  SELECTED: 0,
  REJECTED: 0,
};

const SORT_OPTIONS = [
  { value: 'appliedAt,desc', label: 'Latest Applied' },
  { value: 'appliedAt,asc', label: 'Oldest Applied' },
  { value: 'readinessScoreAtApplication,desc', label: 'Highest Readiness' },
  { value: 'readinessScoreAtApplication,asc', label: 'Lowest Readiness' },
];

const DEPARTMENT_OPTIONS = [
  { value: '', label: 'All Departments' },
  { value: 'CSE', label: 'CSE' },
  { value: 'IT', label: 'IT' },
  { value: 'ECE', label: 'ECE' },
  { value: 'EEE', label: 'EEE' },
];

const GRAD_YEAR_OPTIONS = [
  { value: '', label: 'Any Year' },
  { value: '2024', label: '2024' },
  { value: '2025', label: '2025' },
  { value: '2026', label: '2026' },
];

const extractPayload = (response) => response?.data?.data ?? response?.data ?? {};

const extractTotalElements = (payload) => {
  if (typeof payload?.totalElements === 'number') return payload.totalElements;
  if (typeof payload?.page?.totalElements === 'number') return payload.page.totalElements;
  if (Array.isArray(payload?.content)) return payload.content.length;
  return 0;
};

export default function CellApplications() {
  const [loading, setLoading] = useState(true);
  const [drives, setDrives] = useState([]);
  const [drivesLoaded, setDrivesLoaded] = useState(false);
  const [selectedDriveId, setSelectedDriveId] = useState('');
  const [page, setPage] = useState(0);
  const [appsData, setAppsData] = useState(null);
  
  // New State for Enhanced UI
  const [activeStatus, setActiveStatus] = useState('ALL');
  const [searchTerm, setSearchTerm] = useState('');
  const [debouncedSearch, setDebouncedSearch] = useState('');
  const [showFilters, setShowFilters] = useState(false);
  const [filters, setFilters] = useState({
    department: '',
    graduationYear: '',
    minCgpa: '',
    minScore: '',
  });
  const [sortBy, setSortBy] = useState('appliedAt,desc');
  const [counts, setCounts] = useState(EMPTY_COUNTS);
  const [driveRoundProgress, setDriveRoundProgress] = useState([]);

  // Handle Search Debounce
  useEffect(() => {
    const timer = setTimeout(() => {
      setDebouncedSearch(searchTerm);
      setPage(0);
    }, 100);
    return () => clearTimeout(timer);
  }, [searchTerm]);

  // Fetch counts for summary stats
  const fetchCounts = useCallback(async (driveId) => {
    try {
      const targetDriveIds = driveId ? [driveId] : drives.map(d => d.driveId);
      if (targetDriveIds.length === 0) {
        setCounts(EMPTY_COUNTS);
        return;
      }

      const results = await Promise.all(
        STAT_TYPES.map(async (status) => {
          const statusParam = status === 'ALL' ? undefined : status.toLowerCase();
          const driveStatusResults = await Promise.allSettled(
            targetDriveIds.map(id => getApplicationsByDrive(id, statusParam, 0, 1))
          );

          return driveStatusResults.reduce((sum, result) => {
            if (result.status !== 'fulfilled') return sum;
            const payload = extractPayload(result.value);
            return sum + extractTotalElements(payload);
          }, 0);
        })
      );

      const newCounts = { ...EMPTY_COUNTS };
      STAT_TYPES.forEach((type, i) => {
        newCounts[type] = results[i] || 0;
      });
      setCounts(newCounts);
    } catch (err) {
      console.error('Failed to fetch summary counts', err);
      setCounts(EMPTY_COUNTS);
    }
  }, [drives]);

  // Fetch all drives for the dropdown
  useEffect(() => {
    const fetchDrives = async () => {
      try {
        const response = await listPlacementDrives();
        const payload = extractPayload(response);
        setDrives(payload.content || []);
      } catch (err) {
        console.error('Failed to fetch drives', err);
      } finally {
        setDrivesLoaded(true);
      }
    };
    fetchDrives();
  }, []);

  const fetchApps = useCallback(async (driveId, p = 0, status = 'ALL') => {
    setLoading(true);
    try {
      if (!driveId) {
        // Use drives state directly (assumed loaded via drivesLoaded check in effect)
        const results = await Promise.all(
          drives.map(async (d) => {
            const [appsResponse, progressResponse] = await Promise.all([
              getApplicationsByDrive(
                d.driveId,
                status === 'ALL' ? undefined : status.toLowerCase(),
                0,
                10
              ),
              getDriveApplicationRoundProgress(d.driveId),
            ]);
            const payload = extractPayload(appsResponse);
            const progressPayload = extractPayload(progressResponse);
            return {
              driveId: d.driveId,
              driveName: `${d.companyName} - ${d.title || d.jobRole}`,
              applications: payload.content || [],
              totalElements: extractTotalElements(payload),
              roundProgress: Array.isArray(progressPayload) ? progressPayload : [],
            };
          })
        );
        setAppsData({
          grouped: true,
          drives: results.map(({ roundProgress, ...driveData }) => driveData),
        });
        setDriveRoundProgress(results.flatMap((driveData) => driveData.roundProgress));
      } else {
        const [appsResponse, progressResponse] = await Promise.all([
          getApplicationsByDrive(
            driveId,
            status === 'ALL' ? undefined : status.toLowerCase(),
            p,
            12
          ),
          getDriveApplicationRoundProgress(driveId),
        ]);
        setAppsData(extractPayload(appsResponse));
        const progressPayload = extractPayload(progressResponse);
        setDriveRoundProgress(Array.isArray(progressPayload) ? progressPayload : []);
      }
    } catch (err) {
      console.error(err);
    } finally {
      setLoading(false);
    }
  }, [drives]);

  useEffect(() => {
    if (!selectedDriveId && !drivesLoaded) return;
    fetchApps(selectedDriveId, page, activeStatus);
  }, [selectedDriveId, page, activeStatus, fetchApps, drivesLoaded]);

  useEffect(() => {
    if (!selectedDriveId && !drivesLoaded) return;
    fetchCounts(selectedDriveId);
  }, [selectedDriveId, fetchCounts, drivesLoaded]);

  // Client-side filtering for search (since backend doesn't support it yet)
  const filteredRecords = (appsData?.content || []).filter(app => {
    if (!debouncedSearch) return true;
    const search = debouncedSearch.toLowerCase();
    return (
      app.studentName?.toLowerCase().includes(search) ||
      app.studentId?.toString().includes(search) ||
      app.companyName?.toLowerCase().includes(search)
    );
  });

  const records = appsData?.content || [];
  const progressByApplicationId = new Map(
    driveRoundProgress.map((entry) => [entry.application?.applicationId, entry.rounds || []])
  );

  const driveOptions = useMemo(
    () => [
      { value: '', label: 'All Drives' },
      ...drives.map((d) => ({ value: String(d.driveId), label: `${d.companyName} - ${d.title || d.jobRole}` })),
    ],
    [drives]
  );

  return (
    <div className="applications-page">
      <div className="page-header" style={{ marginBottom: 'var(--space-4)' }}>
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', flexWrap: 'wrap', gap: '1.5rem', width: '100%' }}>
          <div>
            <h1>Application Management</h1>
            <p>Review and verify student applications for placement drives.</p>
          </div>
        </div>
      </div>

      {/* Summary Stats Section */}
      <div className="stats-row">
        {STAT_TYPES.map(type => {
          const cfg = STATUS_CONFIG[type.toLowerCase()] || { label: 'Total', color: 'var(--color-primary)', icon: Building2 };
          const isActive = activeStatus === type;
          return (
            <div 
              key={type} 
              className={`stat-card ${isActive ? 'active' : ''}`}
              onClick={() => { setActiveStatus(type); setPage(0); }}
            >
              <div className="stat-icon" style={{ backgroundColor: `${cfg.color}15`, color: cfg.color }}>
                <cfg.icon size={20} />
              </div>
              <div className="stat-info">
                <span className="stat-value">{counts[type]}</span>
                <span className="stat-label">{cfg.label}</span>
              </div>
            </div>
          );
        })}
      </div>

      {/* Toolbar: Tabs, Search, Sort */}
      <div className="apps-toolbar">
        <div className="toolbar-top">
          <div className="status-tabs">
            {STAT_TYPES.map(type => (
              <button 
                key={type}
                className={`tab-btn ${activeStatus === type ? 'active' : ''}`}
                onClick={() => { setActiveStatus(type); setPage(0); }}
              >
                {type === 'ALL' ? 'All Applications' : STATUS_CONFIG[type.toLowerCase()]?.label}
              </button>
            ))}
          </div>
        </div>

        <div className="toolbar-actions">
          <div className="search-box">
            <Search size={18} />
            <input 
              type="text" 
              placeholder="Search by student name, ID..." 
              value={searchTerm}
              onChange={(e) => setSearchTerm(e.target.value)}
            />
          </div>

          <div className="action-group">
            <ModernSelect
              value={sortBy}
              onChange={setSortBy}
              options={SORT_OPTIONS}
              size="sm"
            />

            <ModernSelect
              value={selectedDriveId}
              onChange={(value) => {
                setSelectedDriveId(value);
                setPage(0);
                setActiveStatus('ALL');
              }}
              options={driveOptions}
              size="sm"
              minWidth={240}
            />

            <button 
              className={`btn btn-outline btn-sm ${showFilters ? 'active' : ''}`}
              onClick={() => setShowFilters(!showFilters)}
            >
              <Filter size={14} /> Filters
            </button>
          </div>
        </div>

        {showFilters && (
          <div className="advanced-filters card">
            <div className="filters-grid">
              <div className="filter-item">
                <label>Department</label>
                <ModernSelect
                  value={filters.department}
                  onChange={(value) => setFilters({ ...filters, department: value })}
                  options={DEPARTMENT_OPTIONS}
                />
              </div>
              <div className="filter-item">
                <label>Graduation Year</label>
                <ModernSelect
                  value={filters.graduationYear}
                  onChange={(value) => setFilters({ ...filters, graduationYear: value })}
                  options={GRAD_YEAR_OPTIONS}
                />
              </div>
              <div className="filter-item">
                <label>Min CGPA</label>
                <input 
                  type="number" step="0.1" min="0" max="10" placeholder="e.g. 7.5"
                  value={filters.minCgpa} onChange={(e) => setFilters({...filters, minCgpa: e.target.value})}
                />
              </div>
              <div className="filter-item">
                <label>Min Readiness Score</label>
                <input 
                  type="number" step="1" min="0" max="100" placeholder="e.g. 60"
                  value={filters.minScore} onChange={(e) => setFilters({...filters, minScore: e.target.value})}
                />
              </div>
            </div>
            <div className="filters-footer">
              <button className="btn btn-ghost btn-sm" onClick={() => setFilters({department:'', graduationYear:'', minCgpa:'', minScore:''})}>
                Clear All
              </button>
              <button className="btn btn-primary btn-sm" onClick={() => setShowFilters(false)}>
                Apply Filters
              </button>
            </div>
          </div>
        )}
      </div>

      {loading ? (
        <div className="loading-state">
          <div className="spinner" />
          <p>Fetching applications...</p>
        </div>
      ) : appsData?.grouped ? (
        <div className="all-drives-view">
          {appsData.drives.map(driveGroup => (
            <div key={driveGroup.driveId} className="drive-group-section" style={{ marginBottom: 'var(--space-8)' }}>
              <div className="section-header" style={{ borderBottom: '2px solid var(--color-border)', paddingBottom: 'var(--space-2)', marginBottom: 'var(--space-4)' }}>
                <h2 style={{ fontSize: '1.25rem', fontWeight: 700 }}>{driveGroup.driveName}</h2>
                {console.log('Drive Group:', driveGroup)}
                <span className="badge badge-neutral">{driveGroup.totalElements} Applications</span>
              </div>
              
              {driveGroup.applications.length > 0 ? (
                <div className="apps-grid">
                  {driveGroup.applications.map((app) => (
                    <ApplicationCard
                      key={app.applicationId}
                      app={app}
                      roundProgress={progressByApplicationId.get(app.applicationId) || []}
                    />
                  ))}
                </div>
              ) : (
                <div className="empty-state-small card">
                  <p className="text-muted">No applications for this drive.</p>
                </div>
              )}
            </div>
          ))}
        </div>
      ) : filteredRecords.length > 0 ? (
        <>
          <div className="apps-grid">
            {filteredRecords.map((app) => (
              <ApplicationCard
                key={app.applicationId}
                app={app}
                roundProgress={progressByApplicationId.get(app.applicationId) || []}
              />
            ))}
          </div>

          {appsData?.totalPages > 1 && (
            <div className="pagination">
              <button onClick={() => setPage(Math.max(0, page - 1))} disabled={page === 0}>
                <ChevronLeft size={16} />
              </button>
              <span className="pagination-info">Page {page + 1} of {appsData.totalPages}</span>
              <button onClick={() => setPage(Math.min(appsData.totalPages - 1, page + 1))} disabled={page >= appsData.totalPages - 1}>
                <ChevronRight size={16} />
              </button>
            </div>
          )}
        </>
      ) : (
        <div className="card">
          <div className="empty-state">
            <Search size={48} style={{ color: 'var(--color-text-muted)', marginBottom: '1rem' }} />
            <h3>No applications found</h3>
            <p>{selectedDriveId ? 'No students have applied for this drive yet.' : 'Select a drive to view applications.'}</p>
          </div>
        </div>
      )}

    </div>
  );
}

const DEPT_ABBR = {
  'computer science engineering': 'CSE',
  'computer science': 'CSE',
  'information technology': 'IT',
  'electronics and communication engineering': 'ECE',
  'electronics and communication': 'ECE',
  'electrical and electronics engineering': 'EEE',
  'electrical engineering': 'EE',
  'mechanical engineering': 'ME',
  'civil engineering': 'CE',
  'artificial intelligence': 'AI',
  'artificial intelligence and machine learning': 'AIML',
  'data science': 'DS',
};

function abbreviateDept(dept) {
  if (!dept) return 'N/A';
  return DEPT_ABBR[dept.toLowerCase()] ?? dept;
}

function ApplicationCard({ app, roundProgress }) {
  const cfg = STATUS_CONFIG[app.status?.toLowerCase()] || STATUS_CONFIG.applied;
  const StatusIcon = cfg.icon;
  const readiness = parseFloat(app.readinessScoreAtApplication || 0);
  const readinessColor = readiness >= 75 ? '#10b981' : readiness >= 50 ? '#f59e0b' : '#ef4444';
  const latestRounds = roundProgress.slice(-3);

  return (
    <div className="app-card card" style={{ '--status-color': cfg.color }}>
      <div className="app-card-stripe" />
      <div className="app-card-inner">

        <div className="app-card-top">
          <div
            className="student-avatar"
            style={{ background: `${cfg.color}22`, color: cfg.color, border: `1.5px solid ${cfg.color}44` }}
          >
            {app.studentName?.charAt(0)}
          </div>
          <div className="student-info">
            <h3 className="student-name">{app.studentName}</h3>
            <p className="student-dept">{abbreviateDept(app.department)}</p>
          </div>
          <span className={`badge ${cfg.badge} student-status-badge`}>
            <StatusIcon size={9} />
            {cfg.label}
          </span>
        </div>

        <div className="app-card-metrics">
          <div className="app-metric">
            <span className="app-metric-value" style={{ color: readinessColor }}>
              {readiness.toFixed(1)}
            </span>
            <div className="app-metric-bar">
              <div
                className="app-metric-fill"
                style={{ width: `${Math.min(readiness, 100)}%`, background: readinessColor }}
              />
            </div>
            <span className="app-metric-label">Readiness</span>
          </div>
          <div className="app-metric-sep" />
          <div className="app-metric">
            <span className="app-metric-value">{app.cgpa ?? '—'}</span>
            <span className="app-metric-label">CGPA</span>
          </div>
          <div className="app-metric-sep" />
          <div className="app-metric">
            <span className="app-metric-value">
              {new Date(app.appliedAt).toLocaleDateString('en-IN', { day: '2-digit', month: 'short' })}
            </span>
            <span className="app-metric-label">Applied</span>
          </div>
        </div>

        {latestRounds.length > 0 && (
          <div className="app-rounds">
            {latestRounds.map((round) => (
              <span key={round.roundId} className="app-round-pill" data-status={round.status}>
                <span className="app-round-dot" />
                {round.roundName}
              </span>
            ))}
          </div>
        )}

      </div>
    </div>
  );
}

function ModernSelect({ value, onChange, options, size = 'md', minWidth }) {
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

  const selected = options.find((option) => String(option.value) === String(value)) || options[0];

  return (
    <div
      className={`modern-select ${size === 'sm' ? 'sm' : ''} ${open ? 'open' : ''}`}
      ref={rootRef}
      style={minWidth ? { minWidth: `${minWidth}px` } : undefined}
    >
      <button
        type="button"
        className="modern-select-trigger"
        onClick={() => setOpen((prev) => !prev)}
      >
        <span className="modern-select-value">{selected?.label || 'Select'}</span>
        <ChevronDown size={16} className="modern-select-chevron" />
      </button>

      <div className="modern-select-menu" role="listbox">
        {options.map((option) => {
          const isActive = String(option.value) === String(value);
          return (
            <button
              key={String(option.value)}
              type="button"
              className={`modern-select-option ${isActive ? 'active' : ''}`}
              onClick={() => {
                onChange(String(option.value));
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
