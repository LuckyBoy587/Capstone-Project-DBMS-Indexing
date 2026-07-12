import { useCallback, useEffect, useState } from 'react';
import { ArrowLeft, Lock, Save, CheckCircle2, BookOpen, FlaskConical, Dices } from 'lucide-react';
import { useNavigate, useParams, useSearchParams } from 'react-router-dom';
import {
  getMentorStudentAcademicMatrix,
  publishMentorSemesterAcademics,
  updateMentorAcademicMatrixRow,
  upsertMentorSemesterAcademics,
} from '../api/placement';
import './Academics.css';

const CIA_EXAM_MAX = 50;
const PRACTICAL_EXAM_MAX = 100;
const FINAL_EXAM_MAX = 100;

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
  const [publishing, setPublishing] = useState(false);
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

  const fillRandomMarks = async () => {
    if (!studentId || !student) return;

    const generatedSubjects = (student.subjects || []).map((subject) => {
      const isLab = subject.subjectType !== 'THEORY';
      return {
        ...subject,
        cia1: String(Math.floor(Math.random() * (CIA_EXAM_MAX + 1))),
        cia2: String(Math.floor(Math.random() * (CIA_EXAM_MAX + 1))),
        practicalExam: isLab ? String(Math.floor(Math.random() * (PRACTICAL_EXAM_MAX + 1))) : '',
        finalExam: String(Math.floor(Math.random() * (FINAL_EXAM_MAX + 1))),
        remarks: 'Demo auto-filled marks',
      };
    });

    // Set UI state immediately for rapid feedback
    setStudent((prev) => {
      if (!prev) return prev;
      return {
        ...prev,
        subjects: generatedSubjects,
      };
    });

    setLoading(true);
    setMsg(null);

    try {
      const payload = {
        academicYear: Number(academicYear),
        regulation: 'R2021',
        schemeName: 'SKCET_DEFAULT_2026',
        subjects: generatedSubjects.map((sub) => ({
          subjectCode: sub.subjectCode,
          subjectName: sub.subjectName,
          subjectType: sub.subjectType,
          credits: Number(sub.credits),
          cia1: toNullableNumber(sub.cia1),
          cia2: toNullableNumber(sub.cia2),
          practicalExam: sub.subjectType === 'THEORY' ? null : toNullableNumber(sub.practicalExam),
          finalExam: toNullableNumber(sub.finalExam),
          absentCia1: false,
          absentCia2: false,
          absentPractical: false,
          absentFinal: false,
          remarks: sub.remarks || null,
        })),
      };

      // Save all marks in a single transaction bulk request
      const { data } = await upsertMentorSemesterAcademics(studentId, semesterNo, payload);

      // Publish directly using the returned semester record ID
      if (data && data.semester && data.semester.semesterRecordId) {
        await publishMentorSemesterAcademics(data.semester.semesterRecordId);
        
        // Reload to get the "PUBLISHED" status and updated matrix
        const { data: finalData } = await getMentorStudentAcademicMatrix(studentId, {
          academicYear,
          semesterNo,
        });
        setStudent(normalizeStudentRow(finalData));
        setMsg({ type: 'success', text: 'Successfully filled, saved, and published random marks directly!' });
      } else {
        setMsg({ type: 'success', text: 'Saved random draft marks (semester record ID not found to publish).' });
      }
    } catch (err) {
      setMsg({ type: 'danger', text: err.response?.data?.message || 'Failed to save or publish random marks.' });
    } finally {
      setLoading(false);
    }
  };

  async function publishSemesterForStudentView() {
    if (!student?.semesterRecordId) {
      setMsg({ type: 'danger', text: 'Semester record is not ready to publish yet.' });
      return;
    }

    setPublishing(true);
    setMsg(null);
    try {
      await publishMentorSemesterAcademics(student.semesterRecordId);
      await loadStudentMatrix();
      setMsg({ type: 'success', text: 'Semester published. It is now visible in student Academics.' });
    } catch (err) {
      setMsg({ type: 'danger', text: err.response?.data?.message || 'Failed to publish semester.' });
    } finally {
      setPublishing(false);
    }
  }

  const semesterStatus = String(student?.semesterStatus || 'draft').toLowerCase();
  const locked = semesterStatus !== 'draft';
  const canPublish = Boolean(student?.semesterRecordId) && semesterStatus === 'draft' && !loading && !savingRowKey && !publishing;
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
        <div className="mentor-edit-hero-actions" style={{ display: 'flex', gap: '0.75rem', alignItems: 'center' }}>
          {student && semesterStatus === 'draft' && (
            <button
              className="btn btn-outline"
              onClick={fillRandomMarks}
              disabled={loading}
              type="button"
              style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}
            >
              <Dices size={15} />
              Fill Random Marks
            </button>
          )}
          {student && semesterStatus !== 'draft' && (
            <span className="mentor-edit-publish-chip">Published for student view</span>
          )}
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
        <>
          {/* Student Profile Card */}
          <section className="card mentor-edit-profile-card">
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
          </section>

          {/* Subject Cards Grid */}
          {subjects.length > 0 ? (
            <div className="mentor-edit-subjects-grid">
              {subjects.map((subject) => {
                const rowKey = `${student.studentId}-${subject.subjectCode}`;
                const isSaving = savingRowKey === rowKey;
                const isSaved = savedRowKey === rowKey;
                const isLab = subject.subjectType !== 'THEORY';
                const totalNum = Number(subject.subjectTotal || 0);

                return (
                  <div
                    key={rowKey}
                    className={`card mentor-edit-subject-card mentor-edit-subject-card--${isLab ? 'lab' : 'theory'}${isSaved ? ' mentor-edit-subject-card--saved' : ''}${locked ? ' mentor-edit-subject-card--locked' : ''}`}
                  >
                    {/* Card Header */}
                    <div className="mentor-edit-sc-header">
                      <div className="mentor-edit-sc-identity">
                        <span className="mentor-edit-sc-code">{subject.subjectCode}</span>
                        <span className={`badge ${isLab ? 'badge-info' : 'badge-neutral'} mentor-edit-type-badge`}>
                          {isLab ? <FlaskConical size={9} /> : <BookOpen size={9} />}
                          {isLab ? 'Lab' : 'Theory'}
                        </span>
                      </div>
                      <div className={`mentor-edit-sc-total-pill${totalNum > 0 ? ' mentor-edit-sc-total-pill--filled' : ''}`}>
                        <span className="mentor-edit-sc-total-label">Total</span>
                        <span className={`mentor-edit-sc-total-value${totalNum > 0 ? ' mentor-edit-sc-total-value--filled' : ''}`}>
                          {formatScore(subject.subjectTotal)}
                        </span>
                      </div>
                    </div>

                    <p className="mentor-edit-sc-name">{subject.subjectName}</p>

                    {/* Mark Inputs */}
                    <div className="mentor-edit-sc-inputs">
                      <div className="mentor-edit-sc-field mentor-edit-sc-field--cia">
                        <label className="mentor-edit-sc-label">
                          CIA 1 <span className="mentor-edit-max-tag">/50</span>
                        </label>
                        <input
                          className="form-input mentor-edit-sc-input"
                          type="number"
                          value={subject.cia1}
                          disabled={locked}
                          min={0}
                          max={CIA_EXAM_MAX}
                          placeholder="0–50"
                          onChange={(e) => updateSubject(subject.subjectCode, 'cia1', e.target.value)}
                        />
                      </div>
                      <div className="mentor-edit-sc-field mentor-edit-sc-field--cia">
                        <label className="mentor-edit-sc-label">
                          CIA 2 <span className="mentor-edit-max-tag">/50</span>
                        </label>
                        <input
                          className="form-input mentor-edit-sc-input"
                          type="number"
                          value={subject.cia2}
                          disabled={locked}
                          min={0}
                          max={CIA_EXAM_MAX}
                          placeholder="0–50"
                          onChange={(e) => updateSubject(subject.subjectCode, 'cia2', e.target.value)}
                        />
                      </div>
                      <div className="mentor-edit-sc-field mentor-edit-sc-field--practical">
                        <label className="mentor-edit-sc-label">
                          Practical <span className="mentor-edit-max-tag">/100</span>
                        </label>
                        {isLab ? (
                          <input
                            className="form-input mentor-edit-sc-input"
                            type="number"
                            value={subject.practicalExam}
                            disabled={locked}
                            min={0}
                            max={PRACTICAL_EXAM_MAX}
                            placeholder="0–100"
                            onChange={(e) => updateSubject(subject.subjectCode, 'practicalExam', e.target.value)}
                          />
                        ) : (
                          <div className="form-input mentor-edit-sc-input mentor-edit-sc-na">N/A</div>
                        )}
                      </div>
                      <div className="mentor-edit-sc-field mentor-edit-sc-field--endsem">
                        <label className="mentor-edit-sc-label">
                          End Sem <span className="mentor-edit-max-tag">/100</span>
                        </label>
                        <input
                          className="form-input mentor-edit-sc-input"
                          type="number"
                          value={subject.finalExam}
                          disabled={locked}
                          min={0}
                          max={FINAL_EXAM_MAX}
                          placeholder="0–100"
                          onChange={(e) => updateSubject(subject.subjectCode, 'finalExam', e.target.value)}
                        />
                      </div>
                    </div>

                    {/* Card Footer: Remarks + Save */}
                    <div className="mentor-edit-sc-footer">
                      <input
                        className="form-input mentor-edit-sc-remarks"
                        value={subject.remarks}
                        disabled={locked}
                        placeholder="Remarks (optional)"
                        onChange={(e) => updateSubject(subject.subjectCode, 'remarks', e.target.value)}
                      />
                      <button
                        className={`btn btn-sm mentor-edit-save-btn${isSaved ? ' mentor-edit-save-btn--saved' : ' btn-primary'}`}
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
                    </div>
                  </div>
                );
              })}
            </div>
          ) : (
            <div className="card empty-state" style={{ padding: 'var(--space-16) var(--space-8)' }}>
              <BookOpen />
              <h3>No Subjects Found</h3>
              <p>No subjects are assigned for this semester and academic year.</p>
            </div>
          )}
        </>
      )}
    </div>
  );
}
