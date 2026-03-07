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
import { getPlacementStats } from '../api/placement';
import { createApplication, getApplications, getEligibleOpportunities } from '../api/student';
import { useAuth } from '../context/AuthContext';
import './PlacementOperations.css';

export default function StudentPlacement() {
  const { roles = [] } = useAuth();
  const [loading, setLoading] = useState(true);
  const [refreshing, setRefreshing] = useState(false);
  const [message, setMessage] = useState(null);

  const [stats, setStats] = useState(null);
  const [opportunities, setOpportunities] = useState([]);
  const [myApplications, setMyApplications] = useState([]);
  const [applyingCompanyId, setApplyingCompanyId] = useState(null);
  const [selectedOpportunity, setSelectedOpportunity] = useState(null);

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
        eligibleOppRes,
      ] = await Promise.allSettled([
        getPlacementStats(),
        getApplications(0, 100),
        getEligibleOpportunities(),
      ]);

      setStats(statsRes.status === 'fulfilled' ? statsRes.value.data : null);
      setMyApplications(
        myAppsRes.status === 'fulfilled'
          ? myAppsRes.value.data?.content || []
          : []
      );
      setOpportunities(normalizeArray(eligibleOppRes));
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

  const handleStudentApply = async (companyId, opportunityId) => {
    if (!companyId || !opportunityId) return;

    setApplyingCompanyId(opportunityId);
    setMessage(null);
    try {
      await createApplication(companyId, opportunityId);
      setMessage({ type: 'success', text: 'Application submitted successfully.' });
      setSelectedOpportunity(null);
      fetchAll(false);
    } catch (err) {
      setMessage({ type: 'danger', text: extractError(err, 'Failed to apply for this opportunity.') });
    } finally {
      setApplyingCompanyId(null);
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

  const appliedOpportunityIds = new Set(myApplications.map((a) => a.opportunityId));

  return (
    <div className="placement-page">
      <div className="page-header placement-header">
        <div>
          <h1>Placement Offers</h1>
          <p>Browse available internship postings and apply directly.</p>
        </div>
        <button className="btn btn-outline" onClick={handleRefresh} disabled={refreshing}>
          <RefreshCw size={16} className={refreshing ? 'spin-icon' : ''} />
          {refreshing ? 'Refreshing…' : 'Refresh'}
        </button>
      </div>

      {message && <div className={`alert alert-${message.type}`}>{message.text}</div>}

      <div className="stat-grid">
        <StatCard icon={Briefcase} label="Open Opportunities" value={opportunities.length} tone="blue" />
        <StatCard icon={ClipboardCheck} label="My Applications" value={myApplications.length} tone="green" />
        <StatCard icon={ShieldCheck} label="Placement Rate" value={readValue(stats, 'placementRate')} tone="teal" />
        <StatCard icon={Users} label="Top Skills" value={readValue(stats, 'topSkills')} tone="orange" />
      </div>

      <section className="card">
        <div className="placement-card-header">
          <h3>Available Internship Postings</h3>
          <span className="badge badge-info">Student View</span>
        </div>
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Company</th>
                <th>Role</th>
                <th>Stipend</th>
                <th>Location</th>
                <th>Deadline</th>
                <th>Status</th>
                <th>Action</th>
              </tr>
            </thead>
            <tbody>
              {opportunities.length ? (
                opportunities.map((item) => {
                  const companyId = item.companyId;
                  return (
                    <tr key={item.opportunityId || `${companyId}-${item.title}`}>
                      <td>{item.companyName || 'N/A'}</td>
                      <td>{item.title || 'N/A'}</td>
                      <td>{item.stipendRange || 'N/A'}</td>
                      <td>{item.location || 'N/A'}</td>
                      <td>{formatDate(item.deadline)}</td>
                      <td>
                        <span className="badge badge-neutral">{item.status || 'OPEN'}</span>
                      </td>
                      <td>
                        <button
                          className="btn btn-sm btn-outline"
                          onClick={() => setSelectedOpportunity(item)}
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
                  <td colSpan={7} className="text-muted">No internship postings available right now.</td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
      </section>

      {selectedOpportunity && (
        <div className="modal-overlay" onClick={() => setSelectedOpportunity(null)}>
          <div className="modal placement-offer-modal" onClick={(e) => e.stopPropagation()}>
            <div className="modal-header">
              <h2>{selectedOpportunity.title || 'Internship Opportunity'}</h2>
              <button
                type="button"
                className="btn btn-ghost btn-sm"
                onClick={() => setSelectedOpportunity(null)}
                aria-label="Close offer details"
              >
                <X size={18} />
              </button>
            </div>

            <div className="modal-body">
              <div className="offer-layout">
                <aside className="offer-company-panel">
                  <div className="offer-company-avatar">
                    {(selectedOpportunity.companyName || '?').slice(0, 1).toUpperCase()}
                  </div>
                  <h3>{selectedOpportunity.companyName || 'N/A'}</h3>
                  <p>{selectedOpportunity.industry || 'N/A'}</p>
                  <span className="badge badge-neutral">{selectedOpportunity.location || 'N/A'}</span>
                </aside>

                <section className="offer-details-panel">
                  <div className="offer-details-grid">
                    <div className="detail-row">
                      <span className="detail-label">Stipend</span>
                      <span className="detail-value">{selectedOpportunity.stipendRange || 'N/A'}</span>
                    </div>
                    <div className="detail-row">
                      <span className="detail-label">Deadline</span>
                      <span className="detail-value">{formatDate(selectedOpportunity.deadline)}</span>
                    </div>
                    <div className="detail-row">
                      <span className="detail-label">Readiness Required</span>
                      <span className="detail-value">{selectedOpportunity.minReadinessScore ?? 'N/A'}</span>
                    </div>
                    <div className="detail-row">
                      <span className="detail-label">Minimum CGPA</span>
                      <span className="detail-value">{selectedOpportunity.minCgpa ?? 'N/A'}</span>
                    </div>
                    <div className="detail-row">
                      <span className="detail-label">PPO Eligible</span>
                      <span className="detail-value">{formatBoolean(selectedOpportunity.isPpoEligible)}</span>
                    </div>
                  </div>

                  <div className="offer-skills">
                    <span className="detail-label">Skills Required</span>
                    <p className="detail-value">{formatSkills(selectedOpportunity.requiredSkills)}</p>
                  </div>
                </section>

                <section className="offer-description-panel">
                  <span className="detail-label">Job Description</span>
                  <p className="detail-notes">
                    {selectedOpportunity.description || 'No detailed description provided yet.'}
                  </p>
                  {selectedOpportunity.websiteUrl && (
                    <div className="offer-website">
                      <span className="detail-label">Company Website</span>
                      <a
                        className="placement-link"
                        href={selectedOpportunity.websiteUrl}
                        target="_blank"
                        rel="noreferrer"
                      >
                        {selectedOpportunity.websiteUrl}
                      </a>
                    </div>
                  )}
                </section>
              </div>
            </div>

            <div className="modal-footer">
              <button
                type="button"
                className="btn btn-outline"
                onClick={() => setSelectedOpportunity(null)}
              >
                Close
              </button>
              <button
                type="button"
                className="btn btn-primary"
                onClick={() => handleStudentApply(selectedOpportunity.companyId, selectedOpportunity.opportunityId)}
                disabled={
                  !selectedOpportunity.opportunityId
                  || appliedOpportunityIds.has(selectedOpportunity.opportunityId)
                  || applyingCompanyId === selectedOpportunity.opportunityId
                }
              >
                {appliedOpportunityIds.has(selectedOpportunity.opportunityId)
                  ? 'Applied'
                  : applyingCompanyId === selectedOpportunity.opportunityId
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

function formatBoolean(value) {
  if (value === null || value === undefined) return 'N/A';
  return value ? 'Yes' : 'No';
}

function extractError(err, fallback) {
  return err?.response?.data?.message || err?.response?.data?.error || fallback;
}
