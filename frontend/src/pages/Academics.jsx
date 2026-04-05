import { useEffect, useMemo, useState } from 'react';
import {
  BookOpen,
  Calculator,
  ChevronLeft,
  ChevronRight,
  ClipboardList,
  RefreshCw,
  Save,
  Search,
} from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import {
  getMyAcademics,
  getMyAcademicSemester,
} from '../api/student';
import {
  getMentorAcademicMatrix,
  getPlacementCellStudentAcademicAggregate,
  updateMentorAcademicMatrixRow,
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
          <p>View your published semester marks and academic score breakdown.</p>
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
            <p className="text-muted">No published records available yet.</p>
          )}
        </section>

        <section className="card">
          <h3>Semester Detail</h3>
          {detail ? (
            <>
              <div className="detail-grid-cols">
                <DetailRow label="Semester" value={detail.semester?.semesterNo} />
                <DetailRow label="Academic Year" value={detail.semester?.academicYear} />
                <DetailRow label="Regulation" value={detail.semester?.regulation || 'N/A'} />
                <DetailRow label="Scheme" value={detail.semester?.schemeName} />
                <DetailRow label="Academic Score" value={formatScore(detail.semester?.academicScore)} />
                <DetailRow label="Total Marks" value={formatScore(detail.semester?.totalMarks)} />
              </div>

              <div className="table-wrap">
                <table>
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
                    </tr>
                  </thead>
                  <tbody>
                    {(detail.subjects || []).map((sub) => (
                      <tr key={sub.subjectRecordId}>
                        <td>{sub.subjectCode}</td>
                        <td>{sub.subjectName}</td>
                        <td>{sub.subjectType}</td>
                        <td>{sub.absentCia1 ? 'AB' : formatScore(sub.cia1)}</td>
                        <td>{sub.absentCia2 ? 'AB' : formatScore(sub.cia2)}</td>
                        <td>{sub.absentPractical ? 'AB' : sub.practicalExam == null ? '-' : formatScore(sub.practicalExam)}</td>
                        <td>{sub.absentFinal ? 'AB' : formatScore(sub.finalExam)}</td>
                        <td>{formatScore(sub.subjectTotal)}</td>
                      </tr>
                    ))}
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
  const [academicYear, setAcademicYear] = useState(new Date().getFullYear());
  const [semesterNo, setSemesterNo] = useState(6);

  const [rows, setRows] = useState([]);
  const [page, setPage] = useState(0);
  const [size] = useState(10);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);
  const [hasLoaded, setHasLoaded] = useState(false);

  const [loadingMatrix, setLoadingMatrix] = useState(false);
  const [savingRowKey, setSavingRowKey] = useState(null);
  const [msg, setMsg] = useState(null);

  const canSubmit = useMemo(
    () => academicYear && semesterNo,
    [academicYear, semesterNo]
  );

  async function fetchMatrix(targetPage = page) {
    if (!canSubmit) return;
    setLoadingMatrix(true);
    setMsg(null);
    try {
      const { data } = await getMentorAcademicMatrix({
        academicYear: Number(academicYear),
        semesterNo: Number(semesterNo),
        page: targetPage,
        size,
      });

      const normalized = (data?.content || []).map((row) => ({
        ...row,
        subjects: (row.subjects || []).map((subject) => ({
          ...subject,
          cia1: subject.cia1 ?? '',
          cia2: subject.cia2 ?? '',
          practicalExam: subject.practicalExam ?? '',
          finalExam: subject.finalExam ?? '',
          remarks: subject.remarks || '',
        })),
      }));

      setRows(normalized);
      setPage(data?.number ?? targetPage);
      setTotalPages(data?.totalPages ?? 0);
      setTotalElements(data?.totalElements ?? normalized.length);
      setHasLoaded(true);
    } catch (err) {
      setRows([]);
      setTotalPages(0);
      setTotalElements(0);
      setHasLoaded(true);
      setMsg({ type: 'danger', text: err.response?.data?.message || 'Failed to load student matrix.' });
    } finally {
      setLoadingMatrix(false);
    }
  }

  function updateRow(studentId, subjectCode, key, value) {
    setRows((prev) => prev.map((row) => (
      row.studentId !== studentId
        ? row
        : {
            ...row,
            subjects: (row.subjects || []).map((subject) => (
              subject.subjectCode === subjectCode
                ? { ...subject, [key]: value }
                : subject
            )),
          }
    )));
  }

  async function saveRow(student, subject) {
    const rowKey = `${student.studentId}-${subject.subjectCode}`;
    setSavingRowKey(rowKey);
    setMsg(null);
    try {
      const payload = {
        semesterNo: Number(semesterNo),
        academicYear: Number(academicYear),
        subjectCode: subject.subjectCode,
        cia1: toNullableNumber(subject.cia1),
        cia2: toNullableNumber(subject.cia2),
        practicalExam: subject.subjectType === 'THEORY' ? null : toNullableNumber(subject.practicalExam),
        finalExam: toNullableNumber(subject.finalExam),
        absentCia1: false,
        absentCia2: false,
        absentPractical: false,
        absentFinal: false,
        remarks: subject.remarks || null,
      };

      const { data } = await updateMentorAcademicMatrixRow(student.studentId, payload);
      setRows((prev) => prev.map((item) => (
        item.studentId === student.studentId
          ? {
              ...data,
              subjects: (data.subjects || []).map((nextSubject) => ({
                ...nextSubject,
                cia1: nextSubject.cia1 ?? '',
                cia2: nextSubject.cia2 ?? '',
                practicalExam: nextSubject.practicalExam ?? '',
                finalExam: nextSubject.finalExam ?? '',
                remarks: nextSubject.remarks || '',
              })),
            }
          : item
      )));
      setMsg({ type: 'success', text: `Saved ${subject.subjectCode} marks for ${student.studentName}.` });
    } catch (err) {
      setMsg({ type: 'danger', text: err.response?.data?.message || `Failed to save ${subject.subjectCode} marks.` });
    } finally {
      setSavingRowKey(null);
    }
  }

  function onPageChange(nextPage) {
    if (nextPage < 0 || nextPage >= totalPages) return;
    fetchMatrix(nextPage);
  }

  return (
    <div className="academics-page">
      <div className="page-header academics-header">
        <div>
          <h1>Mentor Academic Matrix</h1>
          <p>Filter by academic year and semester to load subjects and enter marks for assigned students.</p>
        </div>
      </div>

      {msg && <div className={`alert alert-${msg.type}`}>{msg.text}</div>}

      <section className="card">
        <div className="academics-form-grid">
          <div className="form-group">
            <label className="form-label">Academic Year</label>
            <input className="form-input" type="number" value={academicYear} onChange={(e) => setAcademicYear(e.target.value)} />
          </div>
          <div className="form-group">
            <label className="form-label">Semester</label>
            <input className="form-input" type="number" min={1} max={12} value={semesterNo} onChange={(e) => setSemesterNo(e.target.value)} />
          </div>
          <div className="form-group form-actions-inline">
            <button className="btn btn-outline" onClick={() => fetchMatrix(0)} disabled={!canSubmit || loadingMatrix}>
              <Search size={15} /> {loadingMatrix ? 'Loading...' : 'Load Students'}
            </button>
          </div>
        </div>
      </section>

      <section className="card">
        <div className="card-header-row">
          <h3>Marks Matrix ({totalElements} students)</h3>
        </div>

        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                <th>Student</th>
                <th>Register No</th>
                <th>Subject Code</th>
                <th>Subject Name</th>
                <th>CIA1</th>
                <th>CIA2</th>
                <th>Practical</th>
                <th>End Sem</th>
                <th>Total</th>
                <th>Status</th>
                <th>Remarks</th>
                <th>Action</th>
              </tr>
            </thead>
            <tbody>
              {rows.map((student) => {
                const subjects = student.subjects || [];
                const locked = String(student.semesterStatus || 'draft').toLowerCase() !== 'draft';

                if (!subjects.length) {
                  return (
                    <tr key={student.studentId}>
                      <td>{student.studentName}</td>
                      <td>{student.registerNumber || '-'}</td>
                      <td colSpan={10} className="text-muted">No subjects configured for this semester.</td>
                    </tr>
                  );
                }

                return subjects.map((subject, index) => {
                  const rowKey = `${student.studentId}-${subject.subjectCode}`;
                  return (
                    <tr key={rowKey}>
                      {index === 0 && <td rowSpan={subjects.length}>{student.studentName}</td>}
                      {index === 0 && <td rowSpan={subjects.length}>{student.registerNumber || '-'}</td>}
                      <td>{subject.subjectCode}</td>
                      <td>{subject.subjectName}</td>
                      <td>
                        <input
                          className="form-input"
                          type="number"
                          value={subject.cia1}
                          disabled={locked}
                          onChange={(e) => updateRow(student.studentId, subject.subjectCode, 'cia1', e.target.value)}
                        />
                      </td>
                      <td>
                        <input
                          className="form-input"
                          type="number"
                          value={subject.cia2}
                          disabled={locked}
                          onChange={(e) => updateRow(student.studentId, subject.subjectCode, 'cia2', e.target.value)}
                        />
                      </td>
                      <td>
                        <input
                          className="form-input"
                          type="number"
                          value={subject.practicalExam}
                          disabled={locked || subject.subjectType === 'THEORY'}
                          onChange={(e) => updateRow(student.studentId, subject.subjectCode, 'practicalExam', e.target.value)}
                        />
                      </td>
                      <td>
                        <input
                          className="form-input"
                          type="number"
                          value={subject.finalExam}
                          disabled={locked}
                          onChange={(e) => updateRow(student.studentId, subject.subjectCode, 'finalExam', e.target.value)}
                        />
                      </td>
                      <td>{formatScore(subject.subjectTotal)}</td>
                      <td><span className={`badge ${statusBadgeClass(student.semesterStatus || 'draft')}`}>{student.semesterStatus || 'draft'}</span></td>
                      <td>
                        <input
                          className="form-input"
                          value={subject.remarks}
                          disabled={locked}
                          onChange={(e) => updateRow(student.studentId, subject.subjectCode, 'remarks', e.target.value)}
                        />
                      </td>
                      <td>
                        <button
                          className="btn btn-primary btn-sm"
                          disabled={locked || savingRowKey === rowKey}
                          onClick={() => saveRow(student, subject)}
                        >
                          <Save size={14} /> {savingRowKey === rowKey ? 'Saving...' : 'Save'}
                        </button>
                      </td>
                    </tr>
                  );
                });
              })}
              {!rows.length && hasLoaded && (
                <tr>
                  <td colSpan={12} className="text-muted" style={{ textAlign: 'center' }}>
                    No students found for the selected academic year.
                  </td>
                </tr>
              )}
            </tbody>
          </table>
        </div>

        {totalPages > 1 && (
          <div className="pagination">
            <button onClick={() => onPageChange(page - 1)} disabled={page === 0 || loadingMatrix}>
              <ChevronLeft size={16} />
            </button>
            <span className="pagination-info">Page {page + 1} of {totalPages}</span>
            <button onClick={() => onPageChange(page + 1)} disabled={page >= totalPages - 1 || loadingMatrix}>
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
