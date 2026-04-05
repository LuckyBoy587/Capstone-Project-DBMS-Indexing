import { useCallback, useEffect, useState } from 'react';
import { ArrowLeft, Lock, Save, CheckCircle2, BookOpen, FlaskConical } from 'lucide-react';
import { useNavigate, useParams, useSearchParams } from 'react-router-dom';
import {
  getMentorStudentAcademicMatrix,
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

function getInitials(name) {
  if (!name) return '?';
  return name
    .split(' ')
    .filter(Boolean)
    .slice(0, 2)
    .map((part) => part[0].toUpperCase())
    .join('');
}

function normalizeStudentRow(row) {
  if (!row) return null;
  return {
    ...row,
    subjects: (row.subjects || []).map((subject) => ({
      ...subject,
      cia1: subject.cia1 ?? '',
      cia2: subject.cia2 ?? '',
      practicalExam: subject.practicalExam ?? '',
      finalExam: subject.finalExam ?? '',
      remarks: subject.remarks || '',
    })),
  };
}

export default function MentorAcademicEdit() {
  const navigate = useNavigate();
  const { studentId } = useParams();
  const [searchParams, setSearchParams] = useSearchParams();

  const academicYearParam = searchParams.get('academicYear');
  const semesterNoParam = searchParams.get('semesterNo');

  const academicYear = Number(academicYearParam || new Date().getFullYear());
  const semesterNo = Number(semesterNoParam || 6);

  const [student, setStudent] = useState(null);
  const [loading, setLoading] = useState(false);
  const [savingRowKey, setSavingRowKey] = useState(null);
  const [savedRowKey, setSavedRowKey] = useState(null);
  const [msg, setMsg] = useState(null);

  useEffect(() => {
    if (academicYearParam && semesterNoParam) {
      return;
    }

    setSearchParams(
      {
        academicYear: String(academicYear),
        semesterNo: String(semesterNo),
      },
      { replace: true }
    );
  }, [academicYear, semesterNo, academicYearParam, semesterNoParam, setSearchParams]);

  const loadStudentMatrix = useCallback(async () => {
    if (!studentId) return;

    setLoading(true);
    setMsg(null);
    try {
      const { data } = await getMentorStudentAcademicMatrix(studentId, {
        academicYear,
        semesterNo,
      });
      setStudent(normalizeStudentRow(data));
    } catch (err) {
      setStudent(null);
      setMsg({ type: 'danger', text: err.response?.data?.message || 'Failed to load student academic details.' });
    } finally {
      setLoading(false);
    }
  }, [studentId, academicYear, semesterNo]);

  useEffect(() => {
    loadStudentMatrix();
  }, [loadStudentMatrix]);

  function updateSubject(subjectCode, key, value) {
    setStudent((prev) => {
      if (!prev) return prev;
      return {
        ...prev,
        subjects: (prev.subjects || []).map((subject) => (
          subject.subjectCode === subjectCode ? { ...subject, [key]: value } : subject
        )),
      };
    });
  }

  async function saveSubject(subject) {
    if (!studentId) return;

    const rowKey = `${studentId}-${subject.subjectCode}`;
    setSavingRowKey(rowKey);
    setSavedRowKey(null);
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

      const { data } = await updateMentorAcademicMatrixRow(studentId, payload);
      setStudent(normalizeStudentRow(data));
      setSavedRowKey(rowKey);
      setMsg({ type: 'success', text: `Saved ${subject.subjectCode} marks successfully.` });
      setTimeout(() => setSavedRowKey(null), 2500);
    } catch (err) {
      setMsg({ type: 'danger', text: err.response?.data?.message || `Failed to save ${subject.subjectCode} marks.` });
    } finally {
      setSavingRowKey(null);
    }
  }

  const locked = String(student?.semesterStatus || 'draft').toLowerCase() !== 'draft';
  const subjects = student?.subjects || [];

  return (
    <div className="academics-page mentor-edit-page">

      {/* ── Page Header ─────────────────────────────────────── */}
      <div className="mentor-edit-topbar">
        <button className="mentor-edit-back-btn" onClick={() => navigate('/academics')}>
          <ArrowLeft size={15} />
          Back to Students
        </button>
        <div className="mentor-edit-breadcrumb-trail">
          <span>Academics</span>
          <span className="mentor-edit-breadcrumb-sep">/</span>
          <span>Edit Marks</span>
        </div>
      </div>

      <div className="mentor-edit-hero">
        <div>
          <h1 className="mentor-edit-title">Edit Academic Details</h1>
          <p className="mentor-edit-subtitle">
            Academic Year <strong>{academicYear}</strong> &nbsp;·&nbsp; Semester <strong>{semesterNo}</strong>
          </p>
        </div>
      </div>

      {/* ── Alert ───────────────────────────────────────────── */}
      {msg && (
        <div className={`alert alert-${msg.type} mentor-edit-alert`}>
          {msg.type === 'success' && <CheckCircle2 size={16} />}
          {msg.text}
        </div>
      )}

      {/* ── Locked Notice ───────────────────────────────────── */}
      {locked && student && (
        <div className="mentor-edit-locked-banner">
          <Lock size={15} />
          This semester is <strong>{student.semesterStatus}</strong>. Marks are read-only and cannot be edited.
        </div>
      )}

      {/* ── Loading Skeleton ────────────────────────────────── */}
      {loading && !student && (
        <div className="mentor-edit-skeleton-card card">
          <div className="mentor-edit-skeleton-avatar" />
          <div className="mentor-edit-skeleton-lines">
            <div className="mentor-edit-skeleton-line mentor-edit-skeleton-line--wide" />
            <div className="mentor-edit-skeleton-line mentor-edit-skeleton-line--narrow" />
          </div>
        </div>
      )}

      {/* ── Main Content ────────────────────────────────────── */}
      {student && (
        <section className="card mentor-edit-main-card">

          {/* Student Profile Header */}
          <div className="mentor-edit-profile-header">
            <div className="mentor-edit-avatar">
              {getInitials(student.studentName)}
            </div>
            <div className="mentor-edit-profile-info">
              <h2 className="mentor-edit-student-name">{student.studentName}</h2>
              <p className="mentor-edit-student-meta-line">
                {student.registerNumber && <span>{student.registerNumber}</span>}
                {student.registerNumber && student.department && <span className="mentor-edit-meta-dot">·</span>}
                {student.department && <span>{student.department}</span>}
              </p>
            </div>
            <div className="mentor-edit-profile-status">
              <span className={`badge ${statusBadgeClass(student.semesterStatus || 'draft')}`}>
                {locked && <Lock size={10} />}
                {student.semesterStatus || 'draft'}
              </span>
              <span className="mentor-edit-subject-count">{subjects.length} subjects</span>
            </div>
          </div>

          <div className="mentor-edit-divider" />

          {/* Marks Table */}
          {subjects.length > 0 ? (
            <div className="table-wrap mentor-edit-table-wrap">
              <table className="mentor-edit-table">
                <thead>
                  <tr className="mentor-edit-col-group-row">
                    <th colSpan={2} className="mentor-edit-col-group mentor-edit-col-group--subject">Subject</th>
                    <th colSpan={2} className="mentor-edit-col-group mentor-edit-col-group--cia">Continuous Assessment</th>
                    <th className="mentor-edit-col-group mentor-edit-col-group--practical">Practical</th>
                    <th className="mentor-edit-col-group mentor-edit-col-group--endsem">End Semester</th>
                    <th className="mentor-edit-col-group mentor-edit-col-group--total">Total</th>
                    <th className="mentor-edit-col-group mentor-edit-col-group--remarks">Remarks</th>
                    <th className="mentor-edit-col-group mentor-edit-col-group--action" />
                  </tr>
                  <tr>
                    <th>Code</th>
                    <th>Subject Name</th>
                    <th>CIA 1</th>
                    <th>CIA 2</th>
                    <th>Practical</th>
                    <th>End Sem</th>
                    <th>Total</th>
                    <th>Remarks</th>
                    <th>Action</th>
                  </tr>
                </thead>
                <tbody>
                  {subjects.map((subject) => {
                    const rowKey = `${student.studentId}-${subject.subjectCode}`;
                    const isSaving = savingRowKey === rowKey;
                    const isSaved = savedRowKey === rowKey;
                    const isLab = subject.subjectType !== 'THEORY';
                    return (
                      <tr key={rowKey} className={isSaved ? 'mentor-edit-row--saved' : ''}>
                        <td>
                          <div className="mentor-edit-code-cell">
                            <span className="mentor-edit-subject-code">{subject.subjectCode}</span>
                            <span className={`badge ${isLab ? 'badge-info' : 'badge-neutral'} mentor-edit-type-badge`}>
                              {isLab ? <FlaskConical size={9} /> : <BookOpen size={9} />}
                              {isLab ? 'Lab' : 'Theory'}
                            </span>
                          </div>
                        </td>
                        <td className="mentor-edit-subject-name-cell">{subject.subjectName}</td>
                        <td>
                          <input
                            className="form-input mentor-edit-input"
                            type="number"
                            value={subject.cia1}
                            disabled={locked}
                            placeholder="—"
                            onChange={(e) => updateSubject(subject.subjectCode, 'cia1', e.target.value)}
                          />
                        </td>
                        <td>
                          <input
                            className="form-input mentor-edit-input"
                            type="number"
                            value={subject.cia2}
                            disabled={locked}
                            placeholder="—"
                            onChange={(e) => updateSubject(subject.subjectCode, 'cia2', e.target.value)}
                          />
                        </td>
                        <td>
                          {isLab ? (
                            <input
                              className="form-input mentor-edit-input"
                              type="number"
                              value={subject.practicalExam}
                              disabled={locked}
                              placeholder="—"
                              onChange={(e) => updateSubject(subject.subjectCode, 'practicalExam', e.target.value)}
                            />
                          ) : (
                            <span className="mentor-edit-na">N/A</span>
                          )}
                        </td>
                        <td>
                          <input
                            className="form-input mentor-edit-input"
                            type="number"
                            value={subject.finalExam}
                            disabled={locked}
                            placeholder="—"
                            onChange={(e) => updateSubject(subject.subjectCode, 'finalExam', e.target.value)}
                          />
                        </td>
                        <td>
                          <span className="mentor-edit-total-score">
                            {formatScore(subject.subjectTotal)}
                          </span>
                        </td>
                        <td>
                          <input
                            className="form-input mentor-edit-input mentor-edit-remarks-input"
                            value={subject.remarks}
                            disabled={locked}
                            placeholder="Optional"
                            onChange={(e) => updateSubject(subject.subjectCode, 'remarks', e.target.value)}
                          />
                        </td>
                        <td>
                          <button
                            className={`btn btn-sm mentor-edit-save-btn ${isSaved ? 'mentor-edit-save-btn--saved' : 'btn-primary'}`}
                            disabled={locked || isSaving}
                            onClick={() => saveSubject(subject)}
                          >
                            {isSaving ? (
                              <span className="spinner" style={{ width: 13, height: 13, borderWidth: 2 }} />
                            ) : isSaved ? (
                              <CheckCircle2 size={13} />
                            ) : (
                              <Save size={13} />
                            )}
                            {isSaving ? 'Saving' : isSaved ? 'Saved' : 'Save'}
                          </button>
                        </td>
                      </tr>
                    );
                  })}
                </tbody>
              </table>
            </div>
          ) : (
            <div className="empty-state">
              <BookOpen />
              <h3>No Subjects Found</h3>
              <p>No subjects are assigned for this semester and academic year.</p>
            </div>
          )}
        </section>
      )}
    </div>
  );
}
