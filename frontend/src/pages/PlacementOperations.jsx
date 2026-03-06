import { useEffect, useMemo, useState } from 'react';
import {
  Briefcase,
  Building2,
  CheckCircle2,
  ClipboardCheck,
  Eye,
  Filter,
  Plus,
  RefreshCw,
  Send,
  ShieldCheck,
  Users,
  X,
} from 'lucide-react';
import {
  createOpportunity,
  getMySchedule,
  getPendingApprovals,
  getPlacementStats,
  getRecruiterStudents,
  listAllApplications,
  listOpportunities,
  scheduleInterview,
  updateApproval,
  updateRecruiterApplicationStatus,
  verifyApplication,
  listCompanies,
} from '../api/placement';
import { createApplication, getApplications, getEligibleOpportunities } from '../api/student';
import { useAuth } from '../context/AuthContext';
import './PlacementOperations.css';

const RECRUITER_STATUSES = ['applied', 'shortlisted', 'interviewed', 'selected', 'rejected'];

export default function PlacementOperations() {
  const { roles = [] } = useAuth();
  const canViewPlacementReadOnly = canPlacementReader(roles);
  const canPlacementCell = roles.includes('PLACEMENT_CELL');
  const canFacultyMentor = roles.includes('FACULTY_MENTOR');
  const canRecruiter = roles.includes('RECRUITER');
  const isStudentOnlyView = roles.includes('STUDENT') && !canPlacementCell && !canFacultyMentor && !canRecruiter;
  const canInterviews = true;

  const [loading, setLoading] = useState(true);
  const [refreshing, setRefreshing] = useState(false);
  const [message, setMessage] = useState(null);

  const [stats, setStats] = useState(null);
  const [opportunities, setOpportunities] = useState([]);
  const [allApplications, setAllApplications] = useState([]);
  const [pendingApprovals, setPendingApprovals] = useState([]);
  const [schedule, setSchedule] = useState([]);
  const [myApplications, setMyApplications] = useState([]);
  const [applyingCompanyId, setApplyingCompanyId] = useState(null);
  const [selectedOpportunity, setSelectedOpportunity] = useState(null);
  const [showCreateModal, setShowCreateModal] = useState(false);
  const [companies, setCompanies] = useState([]);

  const [createForm, setCreateForm] = useState({
    companyId: '',
    title: '',
    description: '',
    stipendRange: '',
    location: '',
    isPpoEligible: true,
    minCgpa: '7.5',
    minReadinessScore: '60',
    requiredSkills: '',
    deadline: '',
  });

  const [students, setStudents] = useState([]);
  const [studentsMeta, setStudentsMeta] = useState({ page: 0, totalPages: 1, totalElements: 0 });
  const [studentPage, setStudentPage] = useState(0);
  const [studentFilters, setStudentFilters] = useState({
    department: '',
    minScore: '',
    graduationYear: '',
    minCgpa: '',
  });

  const [verifyId, setVerifyId] = useState('');
  const [approvalId, setApprovalId] = useState('');
  const [recruiterForm, setRecruiterForm] = useState({
    applicationId: '',
    status: 'shortlisted',
    notes: '',
  });

  useEffect(() => {
    fetchAll(studentPage, true);
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  const studentSummary = useMemo(() => {
    if (!students.length) return { avgScore: 0, avgCgpa: 0 };
    const scoreTotal = students.reduce((sum, s) => sum + Number(s.latestTotalScore || 0), 0);
    const cgpaTotal = students.reduce((sum, s) => sum + Number(s.cgpa || 0), 0);
    return {
      avgScore: scoreTotal / students.length,
      avgCgpa: cgpaTotal / students.length,
    };
  }, [students]);

  async function fetchAll(page = 0, initialLoad = false) {
    if (initialLoad) setLoading(true);
    else setRefreshing(true);

    try {
      const [
        statsRes,
        opportunitiesRes,
        appsRes,
        approvalsRes,
        scheduleRes,
        studentsRes,
        myAppsRes,
        eligibleOppRes,
        companiesRes,
      ] = await Promise.allSettled([
        canViewPlacementReadOnly ? getPlacementStats() : Promise.resolve({ data: null }),
        canViewPlacementReadOnly && !isStudentOnlyView ? listOpportunities() : Promise.resolve({ data: [] }),
        canViewPlacementReadOnly ? listAllApplications() : Promise.resolve({ data: [] }),
        canFacultyMentor ? getPendingApprovals() : Promise.resolve({ data: [] }),
        canInterviews ? getMySchedule() : Promise.resolve({ data: [] }),
        canRecruiter
          ? getRecruiterStudents({ ...studentFilters, page, size: 20 })
          : Promise.resolve({ data: { content: [], number: 0, totalPages: 1, totalElements: 0 } }),
        isStudentOnlyView
          ? getApplications(0, 100)
          : Promise.resolve({ data: { content: [] } }),
        isStudentOnlyView
          ? getEligibleOpportunities()
          : Promise.resolve({ data: [] }),
        canPlacementCell
          ? listCompanies()
          : Promise.resolve({ data: [] }),
      ]);

      setStats(canViewPlacementReadOnly && statsRes.status === 'fulfilled' ? statsRes.value.data : null);
      setCompanies(canPlacementCell && companiesRes.status === 'fulfilled' ? companiesRes.value.data : []);

      if (isStudentOnlyView) {
        setOpportunities(normalizeArray(eligibleOppRes));
      } else {
        setOpportunities(canViewPlacementReadOnly ? normalizeArray(opportunitiesRes) : []);
      }

      setAllApplications(canViewPlacementReadOnly ? normalizeArray(appsRes) : []);
      setPendingApprovals(canFacultyMentor ? normalizeArray(approvalsRes) : []);
      setSchedule(canInterviews ? normalizeArray(scheduleRes) : []);
      setMyApplications(
        isStudentOnlyView && myAppsRes.status === 'fulfilled'
          ? myAppsRes.value.data?.content || []
          : []
      );

      if (canRecruiter && studentsRes.status === 'fulfilled') {
        const payload = studentsRes.value.data || {};
        setStudents(payload.content || []);
        setStudentsMeta({
          page: payload.number || page,
          totalPages: payload.totalPages || 1,
          totalElements: payload.totalElements || 0,
        });
      } else {
        setStudents([]);
        setStudentsMeta({ page, totalPages: 1, totalElements: 0 });
      }
    } catch (err) {
      console.error(err);
      setMessage({ type: 'danger', text: 'Failed to load placement operations data.' });
    } finally {
      setLoading(false);
      setRefreshing(false);
    }
  }

  const handleRefresh = () => {
    setMessage(null);
    fetchAll(studentPage, false);
  };

  const handleCreateOpportunity = async (e) => {
    e.preventDefault();
    if (!canPlacementCell) return;
    setMessage(null);
    setRefreshing(true);
    try {
      const payload = {
        ...createForm,
        companyId: Number(createForm.companyId),
        minCgpa: createForm.minCgpa ? Number(createForm.minCgpa) : null,
        minReadinessScore: createForm.minReadinessScore ? Number(createForm.minReadinessScore) : null,
        deadline: createForm.deadline ? new Date(createForm.deadline).toISOString() : null,
      };
      await createOpportunity(payload);
      setMessage({ type: 'success', text: 'Opportunity created successfully.' });
      setShowCreateModal(false);
      setCreateForm({
        companyId: '',
        title: '',
        description: '',
        stipendRange: '',
        location: '',
        isPpoEligible: true,
        minCgpa: '7.5',
        minReadinessScore: '60',
        requiredSkills: '',
        deadline: '',
      });
      fetchAll(studentPage, false);
    } catch (err) {
      setMessage({ type: 'danger', text: extractError(err, 'Failed to create opportunity.') });
    } finally {
      setRefreshing(false);
    }
  };

  const handleVerify = async (e) => {
    e.preventDefault();
    if (!canPlacementCell) return;
    if (!verifyId) return;

    setMessage(null);
    try {
      await verifyApplication(Number(verifyId));
      setMessage({ type: 'success', text: `Application #${verifyId} verified successfully.` });
      setVerifyId('');
      fetchAll(studentPage, false);
    } catch (err) {
      setMessage({ type: 'danger', text: extractError(err, 'Failed to verify application.') });
    }
  };

  const handleApproval = async (e) => {
    e.preventDefault();
    if (!canFacultyMentor) return;
    if (!approvalId) return;

    setMessage(null);
    try {
      await updateApproval(Number(approvalId));
      setMessage({ type: 'success', text: `Approval updated for request #${approvalId}.` });
      setApprovalId('');
      fetchAll(studentPage, false);
    } catch (err) {
      setMessage({ type: 'danger', text: extractError(err, 'Failed to update approval.') });
    }
  };

  const handleSchedule = async () => {
    if (!canInterviews) return;
    setMessage(null);
    try {
      await scheduleInterview();
      setMessage({ type: 'success', text: 'Interview scheduling action triggered.' });
      fetchAll(studentPage, false);
    } catch (err) {
      setMessage({ type: 'danger', text: extractError(err, 'Failed to schedule interview.') });
    }
  };

  const handleRecruiterUpdate = async (e) => {
    e.preventDefault();
    if (!canRecruiter) return;
    if (!recruiterForm.applicationId) return;

    setMessage(null);
    try {
      await updateRecruiterApplicationStatus(Number(recruiterForm.applicationId), {
        status: recruiterForm.status,
        notes: recruiterForm.notes,
      });
      setMessage({ type: 'success', text: `Updated application #${recruiterForm.applicationId}.` });
      setRecruiterForm({ applicationId: '', status: recruiterForm.status, notes: '' });
      fetchAll(studentPage, false);
    } catch (err) {
      setMessage({ type: 'danger', text: extractError(err, 'Failed to update application status.') });
    }
  };

  const handleStudentApply = async (companyId, opportunityId) => {
    if (!isStudentOnlyView || !companyId || !opportunityId) return;

    setApplyingCompanyId(opportunityId);
    setMessage(null);
    try {
      await createApplication(companyId, opportunityId);
      setMessage({ type: 'success', text: 'Application submitted successfully.' });
      setSelectedOpportunity(null);
      fetchAll(studentPage, false);
    } catch (err) {
      setMessage({ type: 'danger', text: extractError(err, 'Failed to apply for this opportunity.') });
    } finally {
      setApplyingCompanyId(null);
    }
  };

  const handleApplyFilters = (e) => {
    e.preventDefault();
    if (!canRecruiter) return;
    setStudentPage(0);
    fetchAll(0, false);
  };

  const goToStudentPage = (nextPage) => {
    const clamped = Math.max(0, Math.min(studentsMeta.totalPages - 1, nextPage));
    setStudentPage(clamped);
    fetchAll(clamped, false);
  };

  if (loading) {
    return (
      <div className="loading-container">
        <div className="spinner spinner-lg" />
        <span>Loading placement operations…</span>
      </div>
    );
  }

  if (isStudentOnlyView) {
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

  return (
    <div className="placement-page">
      <div className="page-header placement-header">
        <div>
          <h1>Placement Operations</h1>
          <p>Manage opportunities, approvals, interviews, and recruiter actions in one workspace.</p>
        </div>
        <button className="btn btn-outline" onClick={handleRefresh} disabled={refreshing}>
          <RefreshCw size={16} className={refreshing ? 'spin-icon' : ''} />
          {refreshing ? 'Refreshing…' : 'Refresh'}
        </button>
      </div>

      {message && <div className={`alert alert-${message.type}`}>{message.text}</div>}

      {!canViewPlacementReadOnly && !canFacultyMentor && !canRecruiter && (
        <div className="card">
          <h3 style={{ marginBottom: 'var(--space-2)' }}>Limited Access</h3>
          <p className="text-muted">
            Your account does not have Placement Cell, Faculty Mentor, or Recruiter role permissions.
            You can still view interview schedule endpoints available to authenticated users.
          </p>
        </div>
      )}

      <div className="stat-grid">
        <StatCard icon={Briefcase} label="Opportunities" value={countOrDash(opportunities)} tone="blue" />
        <StatCard icon={ClipboardCheck} label="Applications" value={countOrDash(allApplications)} tone="green" />
        <StatCard icon={Users} label="Recruiter View Students" value={studentsMeta.totalElements} tone="teal" />
        <StatCard icon={ShieldCheck} label="Pending Mentor Approvals" value={countOrDash(pendingApprovals)} tone="orange" />
      </div>

      {canViewPlacementReadOnly || canFacultyMentor ? (
      <div className="placement-grid-2">
        <section className="card">
          <div className="placement-card-header">
            <h3>Placement Cell</h3>
            <button className="btn btn-sm btn-primary" onClick={() => setShowCreateModal(true)} disabled={!canPlacementCell}>
              <Plus size={14} />
              Create Opportunity
            </button>
          </div>

          <div className="placement-kpi-list">
            <KpiRow label="Placement Rate" value={readValue(stats, 'placementRate')} />
            <KpiRow label="Average Stipend" value={readValue(stats, 'averageStipend')} />
            <KpiRow label="Top Skills" value={readValue(stats, 'topSkills')} />
          </div>

          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Opportunity</th>
                  <th>Status</th>
                </tr>
              </thead>
              <tbody>
                {opportunities.length ? (
                  opportunities.slice(0, 6).map((item, idx) => (
                    <tr key={item.id || item.opportunityId || idx}>
                      <td>{item.title || item.role || item.name || `Opportunity ${idx + 1}`}</td>
                      <td>
                        <span className="badge badge-info">
                          {(item.status || 'open').toString()}
                        </span>
                      </td>
                    </tr>
                  ))
                ) : (
                  <tr>
                    <td colSpan={2} className="text-muted">No opportunities returned yet.</td>
                  </tr>
                )}
              </tbody>
            </table>
          </div>

          <form className="inline-form" onSubmit={handleVerify}>
            <label className="form-label">Verify Application ID</label>
            <input
              className="form-input"
              type="number"
              min={1}
              placeholder="e.g. 1001"
              value={verifyId}
              onChange={(e) => setVerifyId(e.target.value)}
            />
            <button type="submit" className="btn btn-accent" disabled={!verifyId || !canPlacementCell}>
              <CheckCircle2 size={14} />
              Verify
            </button>
          </form>
        </section>

        <section className="card">
          <div className="placement-card-header">
            <h3>Faculty Mentor</h3>
            <span className="badge badge-warning">Approval Queue</span>
          </div>

          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Request</th>
                  <th>Student</th>
                  <th>Status</th>
                </tr>
              </thead>
              <tbody>
                {pendingApprovals.length ? (
                  pendingApprovals.slice(0, 6).map((item, idx) => (
                    <tr key={item.id || item.approvalId || idx}>
                      <td>#{item.id || item.approvalId || idx + 1}</td>
                      <td>{item.studentName || item.fullName || 'Pending student'}</td>
                      <td>
                        <span className="badge badge-neutral">{item.status || 'pending'}</span>
                      </td>
                    </tr>
                  ))
                ) : (
                  <tr>
                    <td colSpan={3} className="text-muted">No pending approvals returned yet.</td>
                  </tr>
                )}
              </tbody>
            </table>
          </div>

          <form className="inline-form" onSubmit={handleApproval}>
            <label className="form-label">Update Approval ID</label>
            <input
              className="form-input"
              type="number"
              min={1}
              placeholder="e.g. 204"
              value={approvalId}
              onChange={(e) => setApprovalId(e.target.value)}
            />
            <button type="submit" className="btn btn-primary" disabled={!approvalId || !canFacultyMentor}>
              <ClipboardCheck size={14} />
              Update
            </button>
          </form>
        </section>
      </div>
      ) : null}

      <div className="placement-grid-2">
        <section className="card">
          <div className="placement-card-header">
            <h3>Interview Schedule</h3>
            <button className="btn btn-sm btn-outline" onClick={handleSchedule} disabled={!canInterviews}>
              <Send size={14} />
              Schedule Interview
            </button>
          </div>

          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Interview</th>
                  <th>Date</th>
                  <th>Mode</th>
                </tr>
              </thead>
              <tbody>
                {schedule.length ? (
                  schedule.slice(0, 8).map((item, idx) => (
                    <tr key={item.interviewId || item.id || idx}>
                      <td>{item.title || item.companyName || `Interview ${idx + 1}`}</td>
                      <td>{formatDate(item.scheduledAt || item.date)}</td>
                      <td>{item.mode || 'N/A'}</td>
                    </tr>
                  ))
                ) : (
                  <tr>
                    <td colSpan={3} className="text-muted">No interview slots returned yet.</td>
                  </tr>
                )}
              </tbody>
            </table>
          </div>
        </section>

        {canRecruiter ? (
        <section className="card">
          <div className="placement-card-header">
            <h3>Recruiter Actions</h3>
            <span className="badge badge-primary">
              <Building2 size={10} />
              Hiring Pipeline
            </span>
          </div>

          <form className="recruiter-filter-grid" onSubmit={handleApplyFilters}>
            <div className="form-group">
              <label className="form-label">Department</label>
              <input
                className="form-input"
                value={studentFilters.department}
                onChange={(e) =>
                  setStudentFilters((prev) => ({ ...prev, department: e.target.value }))
                }
                placeholder="Computer Science"
              />
            </div>
            <div className="form-group">
              <label className="form-label">Min Score</label>
              <input
                className="form-input"
                type="number"
                min={0}
                max={100}
                value={studentFilters.minScore}
                onChange={(e) =>
                  setStudentFilters((prev) => ({ ...prev, minScore: e.target.value }))
                }
                placeholder="75"
              />
            </div>
            <div className="form-group">
              <label className="form-label">Graduation Year</label>
              <input
                className="form-input"
                type="number"
                min={2020}
                value={studentFilters.graduationYear}
                onChange={(e) =>
                  setStudentFilters((prev) => ({ ...prev, graduationYear: e.target.value }))
                }
                placeholder="2027"
              />
            </div>
            <div className="form-group">
              <label className="form-label">Min CGPA</label>
              <input
                className="form-input"
                type="number"
                step="0.01"
                min={0}
                max={10}
                value={studentFilters.minCgpa}
                onChange={(e) =>
                  setStudentFilters((prev) => ({ ...prev, minCgpa: e.target.value }))
                }
                placeholder="7.5"
              />
            </div>
            <button className="btn btn-outline recruiter-filter-btn" type="submit">
              <Filter size={14} />
              Apply Filters
            </button>
          </form>

          <div className="placement-mini-stats">
            <span>Students: {studentsMeta.totalElements}</span>
            <span>Avg Score: {studentSummary.avgScore.toFixed(1)}</span>
            <span>Avg CGPA: {studentSummary.avgCgpa.toFixed(2)}</span>
          </div>

          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Name</th>
                  <th>Department</th>
                  <th>CGPA</th>
                  <th>Readiness</th>
                </tr>
              </thead>
              <tbody>
                {students.length ? (
                  students.map((item) => (
                    <tr key={item.studentId}>
                      <td>{item.fullName}</td>
                      <td>{item.department || 'N/A'}</td>
                      <td>{item.cgpa ?? 'N/A'}</td>
                      <td>{item.latestTotalScore ?? 'N/A'}</td>
                    </tr>
                  ))
                ) : (
                  <tr>
                    <td colSpan={4} className="text-muted">No students found for the selected filters.</td>
                  </tr>
                )}
              </tbody>
            </table>
          </div>

          <div className="pagination placement-pagination">
            <button onClick={() => goToStudentPage(studentPage - 1)} disabled={studentPage === 0}>
              Previous
            </button>
            <span className="pagination-info">
              Page {studentsMeta.page + 1} of {Math.max(studentsMeta.totalPages, 1)}
            </span>
            <button
              onClick={() => goToStudentPage(studentPage + 1)}
              disabled={studentPage >= studentsMeta.totalPages - 1}
            >
              Next
            </button>
          </div>

          <form className="recruiter-update-form" onSubmit={handleRecruiterUpdate}>
            <div className="form-group">
              <label className="form-label">Application ID</label>
              <input
                className="form-input"
                type="number"
                min={1}
                value={recruiterForm.applicationId}
                onChange={(e) =>
                  setRecruiterForm((prev) => ({ ...prev, applicationId: e.target.value }))
                }
                placeholder="e.g. 3001"
                required
              />
            </div>

            <div className="form-group">
              <label className="form-label">Status</label>
              <select
                className="form-select"
                value={recruiterForm.status}
                onChange={(e) =>
                  setRecruiterForm((prev) => ({ ...prev, status: e.target.value }))
                }
              >
                {RECRUITER_STATUSES.map((status) => (
                  <option key={status} value={status}>
                    {status}
                  </option>
                ))}
              </select>
            </div>

            <div className="form-group recruiter-notes">
              <label className="form-label">Notes</label>
              <textarea
                className="form-input"
                rows={2}
                value={recruiterForm.notes}
                onChange={(e) =>
                  setRecruiterForm((prev) => ({ ...prev, notes: e.target.value }))
                }
                placeholder="Optional notes for application status update"
              />
            </div>

            <button className="btn btn-primary" type="submit">
              Update Application Status
            </button>
          </form>
        </section>
        ) : null}
      </div>

      {showCreateModal && (
        <div className="modal-overlay" onClick={() => setShowCreateModal(false)}>
          <div className="modal" onClick={(e) => e.stopPropagation()} style={{ maxWidth: '600px' }}>
            <div className="modal-header">
              <h2>Create New Opportunity</h2>
              <button
                type="button"
                className="btn btn-ghost btn-sm"
                onClick={() => setShowCreateModal(false)}
              >
                <X size={18} />
              </button>
            </div>

            <form onSubmit={handleCreateOpportunity}>
              <div className="modal-body">
                <div className="form-grid-2">
                  <div className="form-group">
                    <label className="form-label">Company</label>
                    <select
                      className="form-select"
                      value={createForm.companyId}
                      onChange={(e) => setCreateForm({ ...createForm, companyId: e.target.value })}
                      required
                    >
                      <option value="">Select Company</option>
                      {companies.map(c => (
                        <option key={c.companyId} value={c.companyId}>{c.companyName}</option>
                      ))}
                    </select>
                  </div>
                  <div className="form-group">
                    <label className="form-label">Title / Role</label>
                    <input
                      className="form-input"
                      value={createForm.title}
                      onChange={(e) => setCreateForm({ ...createForm, title: e.target.value })}
                      placeholder="e.g. SDE Intern"
                      required
                    />
                  </div>
                </div>

                <div className="form-group">
                  <label className="form-label">Description</label>
                  <textarea
                    className="form-input"
                    rows={3}
                    value={createForm.description}
                    onChange={(e) => setCreateForm({ ...createForm, description: e.target.value })}
                    placeholder="Brief job description..."
                  />
                </div>

                <div className="form-grid-2">
                  <div className="form-group">
                    <label className="form-label">Stipend Range</label>
                    <input
                      className="form-input"
                      value={createForm.stipendRange}
                      onChange={(e) => setCreateForm({ ...createForm, stipendRange: e.target.value })}
                      placeholder="e.g. 25k - 35k"
                    />
                  </div>
                  <div className="form-group">
                    <label className="form-label">Location</label>
                    <input
                      className="form-input"
                      value={createForm.location}
                      onChange={(e) => setCreateForm({ ...createForm, location: e.target.value })}
                      placeholder="e.g. Coimbatore / Remote"
                    />
                  </div>
                </div>

                <div className="form-grid-2">
                  <div className="form-group">
                    <label className="form-label">Min CGPA</label>
                    <input
                      className="form-input"
                      type="number"
                      step="0.01"
                      value={createForm.minCgpa}
                      onChange={(e) => setCreateForm({ ...createForm, minCgpa: e.target.value })}
                    />
                  </div>
                  <div className="form-group">
                    <label className="form-label">Min Readiness</label>
                    <input
                      className="form-input"
                      type="number"
                      value={createForm.minReadinessScore}
                      onChange={(e) => setCreateForm({ ...createForm, minReadinessScore: e.target.value })}
                    />
                  </div>
                </div>

                <div className="form-grid-2">
                  <div className="form-group">
                    <label className="form-label">Deadline</label>
                    <input
                      className="form-input"
                      type="datetime-local"
                      value={createForm.deadline}
                      onChange={(e) => setCreateForm({ ...createForm, deadline: e.target.value })}
                      required
                    />
                  </div>
                  <div className="form-group">
                    <label className="form-label">Required Skills (CSV)</label>
                    <input
                      className="form-input"
                      value={createForm.requiredSkills}
                      onChange={(e) => setCreateForm({ ...createForm, requiredSkills: e.target.value })}
                      placeholder="Java, React, SQL"
                    />
                  </div>
                </div>

                <div className="form-group checkbox-group">
                  <label className="checkbox-label">
                    <input
                      type="checkbox"
                      checked={createForm.isPpoEligible}
                      onChange={(e) => setCreateForm({ ...createForm, isPpoEligible: e.target.checked })}
                    />
                    <span>PPO Eligible</span>
                  </label>
                </div>
              </div>

              <div className="modal-footer">
                <button
                  type="button"
                  className="btn btn-outline"
                  onClick={() => setShowCreateModal(false)}
                >
                  Cancel
                </button>
                <button type="submit" className="btn btn-primary" disabled={refreshing}>
                  {refreshing ? 'Creating...' : 'Create Opportunity'}
                </button>
              </div>
            </form>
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

function KpiRow({ label, value }) {
  return (
    <div className="placement-kpi-row">
      <span className="placement-kpi-label">{label}</span>
      <span className="placement-kpi-value">{value}</span>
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

function countOrDash(list) {
  return Array.isArray(list) ? list.length : 'N/A';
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

function canPlacementReader(roles) {
  return roles.includes('PLACEMENT_CELL') || roles.includes('STUDENT');
}
