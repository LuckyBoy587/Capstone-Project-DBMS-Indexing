import { useEffect, useMemo, useState } from 'react';
import {
  BookOpen,
  Calculator,
  ChevronLeft,
  ChevronRight,
  ClipboardList,
  Pencil,
  RefreshCw,
  Search,
} from 'lucide-react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import {
  getMyAcademics,
  getMyAcademicSemester,
} from '../api/student';
import {
  getMentorAcademicStudents,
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
  const [msg, setMsg] = useState(null);

  const semesters = overview?.semesters || [];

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
    try {
      const { data } = await getMyAcademicSemester(semesterNo, academicYear);
      setDetail(data);
    } catch (err) {
      setDetail(null);
      setMsg({ type: 'danger', text: err.response?.data?.message || 'Failed to load semester details.' });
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
    <div className="academics-page">
      <div className="page-header academics-header">
        <div>
          <h1>Academic Records</h1>
          <p>View semester marks entered by your mentor after they are published.</p>
        </div>
        <button className="btn btn-outline" onClick={fetchOverview}>
          <RefreshCw size={16} /> Refresh
        </button>
      </div>

      {msg && <div className={`alert alert-${msg.type}`}>{msg.text}</div>}

      <div className="stat-grid">
        <div className="stat-card">
          <div className="stat-icon teal"><Calculator size={20} /></div>
          <div className="stat-content">
            <div className="stat-label">Overall Academic Score</div>
            <div className="stat-value">{formatScore(overview?.overallAcademicScore)}</div>
          </div>
        </div>
        <div className="stat-card">
          <div className="stat-icon blue"><BookOpen size={20} /></div>
          <div className="stat-content">
            <div className="stat-label">Published Semesters</div>
            <div className="stat-value">{semesters.length}</div>
          </div>
        </div>
      </div>

      <div className="academics-grid">
        <section className="card">
          <h3>Semester Summary</h3>
          {semesters.length ? (
            <div className="table-wrap">
              <table>
                <thead>
                  <tr>
                    <th>Semester</th>
                    <th>Academic Year</th>
                    <th>Score</th>
                    <th>Status</th>
                    <th />
                  </tr>
                </thead>
                <tbody>
                  {semesters.map((sem) => {
                    const key = `${sem.semesterNo}-${sem.academicYear}`;
                    return (
                      <tr key={key} className={selectedKey === key ? 'row-selected' : ''}>
                        <td>{sem.semesterNo}</td>
                        <td>{sem.academicYear}</td>
                        <td>{formatScore(sem.academicScore)}</td>
                        <td><span className={`badge ${statusBadgeClass(sem.status)}`}>{sem.status}</span></td>
                        <td>
                          <button
                            className="btn btn-ghost btn-sm"
                            onClick={() => fetchSemester(sem.semesterNo, sem.academicYear)}
                          >
                            View
                          </button>
                        </td>
                      </tr>
                    );
                  })}
                </tbody>
              </table>
            </div>
          ) : (
            <p className="text-muted">No published records available yet. Ask your mentor to publish this semester's marks.</p>
          )}
        </section>

        <section className="card">
          <h3>Mentor Entered Semester Detail</h3>
          {detail ? (
            <>
              <div className="detail-grid-cols">
                <DetailRow label="Semester" value={detail.semester?.semesterNo} />
                <DetailRow label="Academic Year" value={detail.semester?.academicYear} />
                <DetailRow label="Regulation" value={detail.semester?.regulation || 'N/A'} />
                <DetailRow label="Scheme" value={detail.semester?.schemeName} />
                <DetailRow label="Status" value={detail.semester?.status || 'N/A'} />
                <DetailRow label="Published By" value={detail.semester?.publishedBy || 'N/A'} />
                <DetailRow label="Published At" value={formatDateTime(detail.semester?.publishedAt)} />
                <DetailRow label="Academic Score" value={formatScore(detail.semester?.academicScore)} />
                <DetailRow label="Total Marks" value={formatScore(detail.semester?.totalMarks)} />
              </div>

              <p className="student-mentor-note">
                Marks below are the latest published details entered by your mentor.
              </p>

              <div className="table-wrap">
                <table className="student-marks-table">
                  <thead>
                    <tr>
                      <th>Code</th>
                      <th>Name</th>
                      <th>Type</th>
                      <th>CIA1</th>
                      <th>CIA2</th>
                      <th>Practical</th>
                      <th>Final</th>
                      <th>Total</th>
                      <th>Mentor Remarks</th>
                    </tr>
                  </thead>
                  <tbody>
                    {(detail.subjects || []).map((sub) => (
                      <tr key={sub.subjectRecordId}>
                        <td>{sub.subjectCode}</td>
                        <td>{sub.subjectName}</td>
                        <td>{sub.subjectType}</td>
                        <td>{formatMentorMark(sub.cia1, sub.absentCia1, sub.cia1Max)}</td>
                        <td>{formatMentorMark(sub.cia2, sub.absentCia2, sub.cia2Max)}</td>
                        <td>{formatMentorMark(sub.practicalExam, sub.absentPractical, sub.practicalMax)}</td>
                        <td>{formatMentorMark(sub.finalExam, sub.absentFinal, sub.finalMax)}</td>
                        <td>{formatScore(sub.subjectTotal)}</td>
                        <td className="student-mentor-remarks">{sub.remarks || '-'}</td>
                      </tr>
                    ))}
                    {!(detail.subjects || []).length && (
                      <tr>
                        <td colSpan={10} className="text-muted" style={{ textAlign: 'center' }}>
                          No subject details are available for this semester.
                        </td>
                      </tr>
                    )}
                  </tbody>
                </table>
              </div>
            </>
          ) : (
            <p className="text-muted">Select a semester to view detailed subject marks.</p>
          )}
        </section>
      </div>
    </div>
  );
}

function MentorAcademics() {
  const navigate = useNavigate();
  const [academicYear, setAcademicYear] = useState(new Date().getFullYear());
  const [students, setStudents] = useState([]);
  const [page, setPage] = useState(0);
  const [size] = useState(10);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);
  const [hasLoaded, setHasLoaded] = useState(false);

  const [loadingStudents, setLoadingStudents] = useState(false);
  const [msg, setMsg] = useState(null);

  const canSubmit = useMemo(
    () => academicYear,
    [academicYear]
  );

  async function fetchStudents(targetPage = page) {
    if (!canSubmit) return;
    setLoadingStudents(true);
    setMsg(null);
    try {
      const { data } = await getMentorAcademicStudents({
        academicYear: Number(academicYear),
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

  function onPageChange(nextPage) {
    if (nextPage < 0 || nextPage >= totalPages) return;
    fetchStudents(nextPage);
  }

  function goToEdit(studentId) {
    navigate(`/academics/students/${studentId}?academicYear=${Number(academicYear)}&semesterNo=6`);
  }

  return (
    <div className="academics-page">
      <div className="page-header academics-header">
        <div>
          <h1>Mentor Academics</h1>
          <p>Filter students by academic year and open a dedicated edit screen for each student.</p>
        </div>
      </div>

      {msg && <div className={`alert alert-${msg.type}`}>{msg.text}</div>}

      <section className="card">
        <div className="academics-form-grid">
          <div className="form-group">
            <label className="form-label">Academic Year</label>
            <input className="form-input" type="number" value={academicYear} onChange={(e) => setAcademicYear(e.target.value)} />
          </div>
          <div className="form-group form-actions-inline">
            <button className="btn btn-outline" onClick={() => fetchStudents(0)} disabled={!canSubmit || loadingStudents}>
              <Search size={15} /> {loadingStudents ? 'Loading...' : 'Load Students'}
            </button>
          </div>
        </div>
      </section>

      <section className="card">
        <div className="card-header-row">
          <h3>Students ({totalElements})</h3>
        </div>

        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Student</th>
                <th>Register No</th>
                <th>Department</th>
                <th>Graduation Year</th>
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
                    <button className="btn btn-primary btn-sm" onClick={() => goToEdit(student.studentId)}>
                      <Pencil size={14} /> Edit Academic Details
                    </button>
                  </td>
                </tr>
              ))}
              {!students.length && hasLoaded && (
                <tr>
                  <td colSpan={5} className="text-muted" style={{ textAlign: 'center' }}>
                    No students found for the selected academic year.
                  </td>
                </tr>
              )}
            </tbody>
          </table>
        </div>

        {totalPages > 1 && (
          <div className="pagination">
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
