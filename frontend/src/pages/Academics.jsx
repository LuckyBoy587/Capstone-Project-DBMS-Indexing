import { useEffect, useMemo, useState } from 'react';
import {
  BookOpen,
  ChevronLeft,
  ChevronRight,
  ClipboardList,
  Pencil,
  RefreshCw,
  Search,
  TrendingUp,
  Award,
  GraduationCap,
} from 'lucide-react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import {
  getMyAcademics,
  getMyAcademicSemester,
} from '../api/student';
import {
  getMentorAcademicMatrix,
  publishAllMentorSemesterAcademics,
  getPlacementCellStudentAcademicAggregate,
} from '../api/placement';
import './Academics.css';

function toNullableNumber(value) {
  if (value === '' || value === null || value === undefined) return null;
  const parsed = Number(value);
  return Number.isFinite(parsed) ? parsed : null;
}

function formatScore(value) {
  const num = Number(value || 0);
  return Number.isFinite(num) ? num.toFixed(2) : '0.00';
}

function statusBadgeClass(status) {
  const normalized = String(status || '').toLowerCase();
  if (normalized === 'published') return 'badge-success';
  if (normalized === 'locked') return 'badge-danger';
  return 'badge-warning';
}

function formatMentorMark(value, absent, max) {
  if (absent) return 'AB';
  if (value === null || value === undefined) return '-';

  const safeMax = toNullableNumber(max);
  if (safeMax !== null && safeMax > 0) {
    return `${formatScore(value)} / ${formatScore(safeMax)}`;
  }
  return formatScore(value);
}

function formatDateTime(value) {
  if (!value) return 'N/A';
  const parsed = new Date(value);
  if (Number.isNaN(parsed.getTime())) return value;
  return parsed.toLocaleString();
}

export default function Academics() {
  const { roles = [] } = useAuth();

  if (roles.includes('FACULTY_MENTOR')) {
    return <MentorAcademics />;
  }

  if (roles.includes('PLACEMENT_CELL')) {
    return <PlacementCellAcademics />;
  }

  return <StudentAcademics />;
}

function StudentAcademics() {
  const [loading, setLoading] = useState(true);
  const [overview, setOverview] = useState(null);
  const [selectedKey, setSelectedKey] = useState(null);
  const [detail, setDetail] = useState(null);
  const [detailLoading, setDetailLoading] = useState(false);
  const [msg, setMsg] = useState(null);

  const semesters = overview?.semesters || [];
  const overallScore = Number(overview?.overallAcademicScore || 0);
  const bestScore = semesters.length
    ? Math.max(...semesters.map((s) => Number(s.academicScore || 0)))
    : 0;
  // clamp ring fill to 0–100 assuming score is already out of 100
  const ringPct = Math.min(100, Math.max(0, overallScore));

  useEffect(() => {
    fetchOverview();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  async function fetchOverview() {
    setLoading(true);
    setMsg(null);
    try {
      const { data } = await getMyAcademics();
      setOverview(data);
      if (data?.semesters?.length) {
        const first = data.semesters[0];
        fetchSemester(first.semesterNo, first.academicYear);
      }
    } catch (err) {
      setMsg({ type: 'danger', text: err.response?.data?.message || 'Failed to load academics.' });
    } finally {
      setLoading(false);
    }
  }

  async function fetchSemester(semesterNo, academicYear) {
    setSelectedKey(`${semesterNo}-${academicYear}`);
    setDetailLoading(true);
    try {
      const { data } = await getMyAcademicSemester(semesterNo, academicYear);
      setDetail(data);
    } catch (err) {
      setDetail(null);
      setMsg({ type: 'danger', text: err.response?.data?.message || 'Failed to load semester details.' });
    } finally {
      setDetailLoading(false);
    }
  }

  if (loading) {
    return (
      <div className="loading-container">
        <div className="spinner spinner-lg" />
        <span>Loading academics...</span>
      </div>
    );
  }

  return (
    <div className="sa-page">
      {/* ── Header ──────────────────────────────────────── */}
      <div className="sa-topbar">
        <div className="sa-topbar-text">
          <h1 className="sa-title">Academic Records</h1>
          <p className="sa-subtitle">Semester marks published by your mentor</p>
        </div>
        <button className="btn btn-outline sa-refresh-btn" onClick={fetchOverview}>
          <RefreshCw size={14} /> Refresh
        </button>
      </div>

      {msg && <div className={`alert alert-${msg.type}`}>{msg.text}</div>}

      {/* ── Score Hero ──────────────────────────────────── */}
      <div className="sa-hero">
        <div className="sa-hero-score-wrap">
          <div
            className="sa-score-ring"
            style={{ '--ring-pct': `${ringPct}%` }}
          >
            <div className="sa-score-ring-inner">
              <span className="sa-score-ring-value">{formatScore(overallScore)}</span>
              <span className="sa-score-ring-label">Overall Score</span>
            </div>
          </div>
        </div>

        <div className="sa-hero-divider" />

        <div className="sa-hero-stats">
          <div className="sa-hero-stat">
            <div className="sa-hero-stat-icon sa-icon-blue">
              <BookOpen size={16} />
            </div>
            <div>
              <div className="sa-hero-stat-value">{semesters.length}</div>
              <div className="sa-hero-stat-label">Published Semesters</div>
            </div>
          </div>
          {semesters.length > 0 && (
            <div className="sa-hero-stat">
              <div className="sa-hero-stat-icon sa-icon-green">
                <TrendingUp size={16} />
              </div>
              <div>
                <div className="sa-hero-stat-value">{formatScore(bestScore)}</div>
                <div className="sa-hero-stat-label">Best Semester</div>
              </div>
            </div>
          )}
          <div className="sa-hero-stat">
            <div className="sa-hero-stat-icon sa-icon-purple">
              <Award size={16} />
            </div>
            <div>
              <div className="sa-hero-stat-value">
                {semesters.filter((s) => String(s.status).toLowerCase() === 'published').length}
              </div>
              <div className="sa-hero-stat-label">Completed</div>
            </div>
          </div>
        </div>
      </div>

      {/* ── Body: Semester list + Detail ────────────────── */}
      <div className="sa-body">
        {/* Left: semester selector */}
        <aside className="sa-sem-panel">
          <div className="sa-sem-panel-header">
            <span>Semesters</span>
            <span className="sa-sem-panel-count">{semesters.length}</span>
          </div>

          {semesters.length ? (
            <div className="sa-sem-list">
              {semesters.map((sem) => {
                const key = `${sem.semesterNo}-${sem.academicYear}`;
                const score = Number(sem.academicScore || 0);
                const pct = Math.min(100, Math.max(0, score));
                const isActive = selectedKey === key;
                return (
                  <button
                    key={key}
                    className={`sa-sem-btn${isActive ? ' sa-sem-btn--active' : ''}`}
                    onClick={() => fetchSemester(sem.semesterNo, sem.academicYear)}
                  >
                    <div className="sa-sem-btn-row">
                      <div className="sa-sem-btn-num">
                        <GraduationCap size={13} />
                        Semester {sem.semesterNo}
                      </div>
                      <span className={`badge ${statusBadgeClass(sem.status)}`}>
                        {sem.status}
                      </span>
                    </div>
                    <div className="sa-sem-btn-meta">
                      <span className="sa-sem-btn-year">{sem.academicYear}</span>
                      <span className="sa-sem-btn-score">{formatScore(score)}</span>
                    </div>
                    <div className="sa-sem-bar">
                      <div className="sa-sem-bar-fill" style={{ width: `${pct}%` }} />
                    </div>
                  </button>
                );
              })}
            </div>
          ) : (
            <div className="sa-sem-empty">
              <BookOpen size={28} strokeWidth={1.5} />
              <p>No published semesters yet. Ask your mentor to publish marks.</p>
            </div>
          )}
        </aside>

        {/* Right: detail panel */}
        <main className="sa-detail-panel">
          {detailLoading && (
            <div className="sa-detail-loading">
              <div className="spinner" />
              <span>Loading semester details…</span>
            </div>
          )}

          {!detailLoading && detail && (
            <>
              {/* Meta chips row */}
              <div className="sa-meta-chips">
                <div className="sa-meta-chip sa-meta-chip--highlight">
                  <span className="sa-meta-chip-label">Academic Score</span>
                  <span className="sa-meta-chip-value">{formatScore(detail.semester?.academicScore)}</span>
                </div>
                <div className="sa-meta-chip">
                  <span className="sa-meta-chip-label">Semester</span>
                  <span className="sa-meta-chip-value">{detail.semester?.semesterNo}</span>
                </div>
                <div className="sa-meta-chip">
                  <span className="sa-meta-chip-label">Academic Year</span>
                  <span className="sa-meta-chip-value">{detail.semester?.academicYear}</span>
                </div>
                <div className="sa-meta-chip">
                  <span className="sa-meta-chip-label">Regulation</span>
                  <span className="sa-meta-chip-value">{detail.semester?.regulation || 'N/A'}</span>
                </div>
                <div className="sa-meta-chip">
                  <span className="sa-meta-chip-label">Scheme</span>
                  <span className="sa-meta-chip-value">{detail.semester?.schemeName || 'N/A'}</span>
                </div>
                <div className="sa-meta-chip">
                  <span className="sa-meta-chip-label">Total Marks</span>
                  <span className="sa-meta-chip-value">{formatScore(detail.semester?.totalMarks)}</span>
                </div>
                <div className="sa-meta-chip">
                  <span className="sa-meta-chip-label">Published By</span>
                  <span className="sa-meta-chip-value">{detail.semester?.publishedBy || 'N/A'}</span>
                </div>
                <div className="sa-meta-chip">
                  <span className="sa-meta-chip-label">Published At</span>
                  <span className="sa-meta-chip-value">{formatDateTime(detail.semester?.publishedAt)}</span>
                </div>
              </div>

              {/* Subjects section label */}
              <div className="sa-section-label">
                Subject Performance
                <span className="sa-section-label-count">{(detail.subjects || []).length} subjects</span>
              </div>

              {/* Subjects table */}
              <div className="sa-table-wrap">
                <table className="sa-subjects-table">
                  <thead>
                    <tr>
                      <th className="sa-th-subject">Subject</th>
                      <th>CIA 1</th>
                      <th>CIA 2</th>
                      <th>Practical</th>
                      <th>Final Exam</th>
                      <th>Total</th>
                      <th>Remarks</th>
                    </tr>
                  </thead>
                  <tbody>
                    {(detail.subjects || []).map((sub) => (
                      <tr key={sub.subjectRecordId}>
                        <td className="sa-td-subject">
                          <span className="sa-sub-code">{sub.subjectCode}</span>
                          <span className="sa-sub-name">{sub.subjectName}</span>
                          <span className={`sa-sub-type sa-sub-type--${String(sub.subjectType || '').toLowerCase()}`}>
                            {sub.subjectType}
                          </span>
                        </td>
                        <td className="sa-td-mark">
                          <MarkCell value={formatMentorMark(sub.cia1, sub.absentCia1, sub.cia1Max)} />
                        </td>
                        <td className="sa-td-mark">
                          <MarkCell value={formatMentorMark(sub.cia2, sub.absentCia2, sub.cia2Max)} />
                        </td>
                        <td className="sa-td-mark">
                          <MarkCell value={formatMentorMark(sub.practicalExam, sub.absentPractical, sub.practicalMax)} />
                        </td>
                        <td className="sa-td-mark">
                          <MarkCell value={formatMentorMark(sub.finalExam, sub.absentFinal, sub.finalMax)} />
                        </td>
                        <td className="sa-td-total">
                          {formatScore(sub.subjectTotal)}
                        </td>
                        <td className="sa-td-remarks">{sub.remarks || '—'}</td>
                      </tr>
                    ))}
                    {!(detail.subjects || []).length && (
                      <tr>
                        <td colSpan={7} className="sa-table-empty">
                          No subject details available for this semester.
                        </td>
                      </tr>
                    )}
                  </tbody>
                </table>
              </div>
            </>
          )}

          {!detailLoading && !detail && (
            <div className="sa-detail-placeholder">
              <div className="sa-detail-placeholder-icon">
                <BookOpen size={36} strokeWidth={1.5} />
              </div>
              <p className="sa-detail-placeholder-title">No semester selected</p>
              <p className="sa-detail-placeholder-sub">
                Pick a semester from the left panel to view detailed subject marks.
              </p>
            </div>
          )}
        </main>
      </div>
    </div>
  );
}

function MarkCell({ value }) {
  const isAbsent = value === 'AB';
  const isEmpty = value === '-';
  return (
    <span className={`sa-mark${isAbsent ? ' sa-mark--absent' : ''}${isEmpty ? ' sa-mark--empty' : ''}`}>
      {value}
    </span>
  );
}

function MentorAcademics() {
  const navigate = useNavigate();
  const [academicYear, setAcademicYear] = useState(2027);
  const [semesterNo, setSemesterNo] = useState(6);
  const [students, setStudents] = useState([]);
  const [page, setPage] = useState(0);
  const [size] = useState(10);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);
  const [hasLoaded, setHasLoaded] = useState(false);

  const [loadingStudents, setLoadingStudents] = useState(false);
  const [publishingAll, setPublishingAll] = useState(false);
  const [msg, setMsg] = useState(null);

  async function fetchStudents(targetPage = page, year = academicYear, sem = semesterNo) {
    setLoadingStudents(true);
    setMsg(null);
    try {
      const { data } = await getMentorAcademicMatrix({
        academicYear: year,
        semesterNo: sem,
        page: targetPage,
        size,
      });

      const normalized = data?.content || [];
      setStudents(normalized);
      setPage(data?.number ?? targetPage);
      setTotalPages(data?.totalPages ?? 0);
      setTotalElements(data?.totalElements ?? normalized.length);
      setHasLoaded(true);
    } catch (err) {
      setStudents([]);
      setTotalPages(0);
      setTotalElements(0);
      setHasLoaded(true);
      setMsg({ type: 'danger', text: err.response?.data?.message || 'Failed to load students.' });
    } finally {
      setLoadingStudents(false);
    }
  }

  useEffect(() => {
    fetchStudents(0, academicYear, semesterNo);
  }, [academicYear, semesterNo]);

  function onPageChange(nextPage) {
    if (nextPage < 0 || nextPage >= totalPages) return;
    fetchStudents(nextPage, academicYear, semesterNo);
  }

  function goToEdit(student) {
    navigate(`/academics/students/${student.studentId}?academicYear=${academicYear}&semesterNo=${semesterNo}`);
  }

  async function handlePublishAll() {
    if (
      !window.confirm(
        `Are you sure you want to publish marks for all students for Semester ${semesterNo} (Academic Year ${academicYear})? This will lock all saved marks and update their Placement Readiness Index (PRI) calculations.`
      )
    ) {
      return;
    }

    setPublishingAll(true);
    setMsg(null);
    try {
      await publishAllMentorSemesterAcademics({ academicYear, semesterNo });
      setMsg({
        type: 'success',
        text: `Successfully published marks and recalculated PRI scores for all students for Semester ${semesterNo}.`,
      });
      fetchStudents(0, academicYear, semesterNo);
    } catch (err) {
      setMsg({
        type: 'danger',
        text: err.response?.data?.message || 'Failed to publish results for all students. Please make sure all draft marks are complete.',
      });
    } finally {
      setPublishingAll(false);
    }
  }

  return (
    <div className="academics-page">
      <div className="page-header academics-header">
        <div>
          <h1>Mentor Academics</h1>
          <p>View, edit, and publish academic details for your assigned students.</p>
        </div>
      </div>

      {msg && <div className={`alert alert-${msg.type}`}>{msg.text}</div>}

      <section className="card">
        <div className="card-header-row" style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: '1rem', paddingBottom: '1rem', borderBottom: '1px solid var(--border-color)' }}>
          <h3 style={{ margin: 0 }}>Students ({totalElements})</h3>
          
          <div style={{ display: 'flex', gap: '1rem', alignItems: 'center', flexWrap: 'wrap' }}>
            <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
              <label style={{ fontSize: '0.85rem', fontWeight: '600', color: 'var(--text-secondary)' }}>Academic Year:</label>
              <select
                value={academicYear}
                onChange={(e) => setAcademicYear(Number(e.target.value))}
                className="form-input"
                style={{ padding: '0.4rem 0.6rem', borderRadius: '6px', border: '1px solid var(--border-color)', backgroundColor: 'var(--bg-input, transparent)', color: 'var(--text-color)' }}
              >
                <option value={2026}>2026</option>
                <option value={2027}>2027</option>
                <option value={2028}>2028</option>
                <option value={2029}>2029</option>
              </select>
            </div>
            
            <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
              <label style={{ fontSize: '0.85rem', fontWeight: '600', color: 'var(--text-secondary)' }}>Semester:</label>
              <select
                value={semesterNo}
                onChange={(e) => setSemesterNo(Number(e.target.value))}
                className="form-input"
                style={{ padding: '0.4rem 0.6rem', borderRadius: '6px', border: '1px solid var(--border-color)', backgroundColor: 'var(--bg-input, transparent)', color: 'var(--text-color)' }}
              >
                {[1, 2, 3, 4, 5, 6, 7, 8].map((num) => (
                  <option key={num} value={num}>Sem {num}</option>
                ))}
              </select>
            </div>

            {students.length > 0 && students.some((s) => String(s.semesterStatus || 'draft').toLowerCase() === 'draft') ? (
              <button
                className="btn btn-primary"
                onClick={handlePublishAll}
                disabled={publishingAll || loadingStudents}
                style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}
              >
                {publishingAll ? (
                  <span className="spinner" style={{ width: 14, height: 14, borderWidth: 2 }} />
                ) : (
                  <ClipboardList size={15} />
                )}
                {publishingAll ? 'Publishing...' : 'Publish Results'}
              </button>
            ) : students.length > 0 ? (
              <span className="badge badge-success" style={{ padding: '0.5rem 0.75rem', fontSize: '0.85rem' }}>
                All Published
              </span>
            ) : null}
          </div>
        </div>

        <div className="table-wrap" style={{ marginTop: '1rem' }}>
          <table>
            <thead>
              <tr>
                <th>Student</th>
                <th>Register No</th>
                <th>Department</th>
                <th>Graduation Year</th>
                <th>Status</th>
                <th>Action</th>
              </tr>
            </thead>
            <tbody>
              {students.map((student) => (
                <tr key={student.studentId}>
                  <td>{student.studentName}</td>
                  <td>{student.registerNumber || '-'}</td>
                  <td>{student.department || '-'}</td>
                  <td>{student.graduationYear || '-'}</td>
                  <td>
                    <span className={`badge ${statusBadgeClass(student.semesterStatus || 'draft')}`}>
                      {student.semesterStatus || 'draft'}
                    </span>
                  </td>
                  <td>
                    <button className="btn btn-primary btn-sm" onClick={() => goToEdit(student)}>
                      <Pencil size={14} /> Edit Marks
                    </button>
                  </td>
                </tr>
              ))}
              {!students.length && hasLoaded && (
                <tr>
                  <td colSpan={6} className="text-muted" style={{ textAlign: 'center', padding: '2rem' }}>
                    No students found for Semester {semesterNo} (Academic Year {academicYear}).
                  </td>
                </tr>
              )}
            </tbody>
          </table>
        </div>

        {totalPages > 1 && (
          <div className="pagination" style={{ marginTop: '1rem' }}>
            <button onClick={() => onPageChange(page - 1)} disabled={page === 0 || loadingStudents}>
              <ChevronLeft size={16} />
            </button>
            <span className="pagination-info">Page {page + 1} of {totalPages}</span>
            <button onClick={() => onPageChange(page + 1)} disabled={page >= totalPages - 1 || loadingStudents}>
              <ChevronRight size={16} />
            </button>
          </div>
        )}
      </section>
    </div>
  );
}

function PlacementCellAcademics() {
  const [studentId, setStudentId] = useState('');
  const [loading, setLoading] = useState(false);
  const [summary, setSummary] = useState(null);
  const [msg, setMsg] = useState(null);

  async function fetchAggregate() {
    if (!studentId) return;
    setLoading(true);
    setMsg(null);
    try {
      const { data } = await getPlacementCellStudentAcademicAggregate(Number(studentId));
      setSummary(data);
    } catch (err) {
      setSummary(null);
      setMsg({ type: 'danger', text: err.response?.data?.message || 'Failed to load aggregate score.' });
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="academics-page">
      <div className="page-header academics-header">
        <div>
          <h1>Academic Score Aggregates</h1>
          <p>View score summaries for placement analytics without raw mark access.</p>
        </div>
      </div>

      {msg && <div className={`alert alert-${msg.type}`}>{msg.text}</div>}

      <section className="card">
        <div className="academics-form-grid">
          <div className="form-group">
            <label className="form-label">Student ID</label>
            <input className="form-input" type="number" value={studentId} onChange={(e) => setStudentId(e.target.value)} />
          </div>
          <div className="form-group form-actions-inline">
            <button className="btn btn-primary" onClick={fetchAggregate} disabled={!studentId || loading}>
              <ClipboardList size={15} /> {loading ? 'Loading...' : 'Fetch Aggregate'}
            </button>
          </div>
        </div>
      </section>

      {summary && (
        <section className="card">
          <div className="detail-grid-cols">
            <DetailRow label="Student" value={summary.studentName} />
            <DetailRow label="Department" value={summary.department || 'N/A'} />
            <DetailRow label="Graduation Year" value={summary.graduationYear || 'N/A'} />
            <DetailRow label="Latest Academic Score" value={formatScore(summary.latestAcademicScore)} />
            <DetailRow label="Overall Academic Score" value={formatScore(summary.overallAcademicScore)} />
          </div>

          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Semester</th>
                  <th>Academic Year</th>
                  <th>Score</th>
                  <th>Credits</th>
                  <th>Status</th>
                </tr>
              </thead>
              <tbody>
                {(summary.semesters || []).map((semester) => (
                  <tr key={`${semester.semesterNo}-${semester.academicYear}`}>
                    <td>{semester.semesterNo}</td>
                    <td>{semester.academicYear}</td>
                    <td>{formatScore(semester.academicScore)}</td>
                    <td>{semester.totalCredits}</td>
                    <td><span className={`badge ${statusBadgeClass(semester.status)}`}>{semester.status}</span></td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </section>
      )}
    </div>
  );
}

function DetailRow({ label, value }) {
  return (
    <div className="detail-row">
      <span className="detail-label">{label}</span>
      <span className="detail-value">{value}</span>
    </div>
  );
}
