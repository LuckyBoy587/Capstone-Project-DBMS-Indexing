import { useState, useEffect, useCallback } from 'react';
import {
  Wrench,
  Plus,
  Pencil,
  Trash2,
  X,
  CheckCircle2,
  Sparkles,
  Star,
} from 'lucide-react';
import { getSkills, createSkill, updateSkill, deleteSkill, extractSkillsFromResume } from '../api/student';
import { loadSkillCatalog } from '../utils/skillCatalog';
import './Skills.css';

const PROFICIENCY_LABELS = { 1: 'Beginner', 2: 'Intermediate', 3: 'Advanced' };

export default function Skills() {
  const [loading, setLoading] = useState(true);
  const [skills, setSkills] = useState([]);
  const [showAdd, setShowAdd] = useState(false);
  const [editSkill, setEditSkill] = useState(null);
  const [deleteConfirm, setDeleteConfirm] = useState(null);
  const [msg, setMsg] = useState(null);
  const [skillCatalog, setSkillCatalog] = useState({ categories: [], flatSkills: [] });
  const [selectedCategoryId, setSelectedCategoryId] = useState('');
  const [selectedSkillId, setSelectedSkillId] = useState('');

  // Add form
  const [addForm, setAddForm] = useState({
    skillName: '',
    category: 'DSA',
    proficiencyLevel: 1,
  });
  const [addLoading, setAddLoading] = useState(false);

  // Edit form
  const [editLevel, setEditLevel] = useState(1);
  const [editLoading, setEditLoading] = useState(false);

  const [deleteLoading, setDeleteLoading] = useState(false);

  // Resume skill extraction
  const [extractLoading, setExtractLoading] = useState(false);
  const [resumeSuggestions, setResumeSuggestions] = useState(null); // null = modal closed
  const [selectedSuggestions, setSelectedSuggestions] = useState({});
  const [addingFromResume, setAddingFromResume] = useState(false);

  const fetchSkills = useCallback(async () => {
    setLoading(true);
    try {
      const { data } = await getSkills();
      setSkills(data || []);
    } catch (err) {
      console.error(err);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    fetchSkills();
  }, [fetchSkills]);

  useEffect(() => {
    let isMounted = true;

    async function fetchCatalog() {
      try {
        const catalog = await loadSkillCatalog();
        if (!isMounted) return;

        setSkillCatalog(catalog);
        if (catalog.categories.length > 0) {
          const firstCategory = catalog.categories[0];
          setSelectedCategoryId(firstCategory.id);
          setAddForm((prev) => ({
            ...prev,
            category: firstCategory.label,
          }));
        }
      } catch (err) {
        console.error(err);
      }
    }

    fetchCatalog();

    return () => {
      isMounted = false;
    };
  }, []);

  const availableCatalogSkills = selectedCategoryId
    ? skillCatalog.flatSkills.filter((skill) => skill.categoryId === selectedCategoryId)
    : [];

  const handleAdd = async (e) => {
    e.preventDefault();
    setAddLoading(true);
    setMsg(null);
    try {
      await createSkill(addForm.skillName, addForm.category, addForm.proficiencyLevel);
      setMsg({ type: 'success', text: `Skill "${addForm.skillName}" added!` });
      setShowAdd(false);
      setAddForm({ skillName: '', category: 'DSA', proficiencyLevel: 1 });
      fetchSkills();
    } catch (err) {
      setMsg({
        type: 'danger',
        text: err.response?.data?.message || 'Failed to add skill.',
      });
    } finally {
      setAddLoading(false);
    }
  };

  const handleEdit = async (e) => {
    e.preventDefault();
    setEditLoading(true);
    setMsg(null);
    try {
      await updateSkill(editSkill.skillId, editLevel);
      setMsg({ type: 'success', text: `Skill "${editSkill.skillName}" updated!` });
      setEditSkill(null);
      fetchSkills();
    } catch (err) {
      setMsg({
        type: 'danger',
        text: err.response?.data?.message || 'Failed to update skill.',
      });
    } finally {
      setEditLoading(false);
    }
  };

  const handleDelete = async () => {
    setDeleteLoading(true);
    setMsg(null);
    try {
      await deleteSkill(deleteConfirm.skillId);
      setMsg({ type: 'success', text: `Skill "${deleteConfirm.skillName}" removed.` });
      setDeleteConfirm(null);
      fetchSkills();
    } catch (err) {
      setMsg({
        type: 'danger',
        text: err.response?.data?.message || 'Failed to delete skill.',
      });
    } finally {
      setDeleteLoading(false);
    }
  };

  const openEdit = (skill) => {
    setEditSkill(skill);
    setEditLevel(skill.proficiencyLevel);
  };

  const openAddModal = () => {
    setShowAdd(true);
    if (skillCatalog.categories.length > 0 && !selectedCategoryId) {
      const firstCategory = skillCatalog.categories[0];
      setSelectedCategoryId(firstCategory.id);
      setAddForm((prev) => ({
        ...prev,
        category: firstCategory.label,
        skillName: '',
      }));
    }
  };

  const handleCategoryChange = (categoryId) => {
    setSelectedCategoryId(categoryId);
    setSelectedSkillId('');

    const category = skillCatalog.categories.find((item) => item.id === categoryId);
    setAddForm((prev) => ({
      ...prev,
      category: category?.label || prev.category,
      skillName: '',
    }));
  };

  const handleSkillChange = (skillId) => {
    setSelectedSkillId(skillId);

    const chosenSkill = skillCatalog.flatSkills.find((skill) => skill.id === skillId);
    if (!chosenSkill) {
      setAddForm((prev) => ({ ...prev, skillName: '' }));
      return;
    }

    setAddForm((prev) => ({
      ...prev,
      skillName: chosenSkill.label,
      category: chosenSkill.categoryLabel,
    }));
  };

  const handleExtractFromResume = async () => {
    setExtractLoading(true);
    setMsg(null);
    try {
      const { data } = await extractSkillsFromResume();
      if (!data || data.length === 0) {
        setMsg({ type: 'danger', text: 'No matching skills found in your resume. Make sure a PDF resume is uploaded.' });
        return;
      }
      // Pre-select all suggestions, skip skills already added
      const existingNames = new Set(skills.map((s) => s.skillName.toLowerCase()));
      const initial = {};
      data.forEach((s, i) => {
        initial[i] = !existingNames.has(s.skillName.toLowerCase());
      });
      setSelectedSuggestions(initial);
      setResumeSuggestions(data);
    } catch (err) {
      const msg = err.response?.data?.message || err.message || 'Failed to extract skills from resume.';
      setMsg({ type: 'danger', text: msg });
    } finally {
      setExtractLoading(false);
    }
  };

  const handleAddFromResume = async () => {
    const toAdd = resumeSuggestions.filter((_, i) => selectedSuggestions[i]);
    if (toAdd.length === 0) return;

    setAddingFromResume(true);
    setMsg(null);
    let added = 0;
    let skipped = 0;
    for (const s of toAdd) {
      try {
        await createSkill(s.skillName, s.category, s.proficiencyLevel);
        added++;
      } catch {
        skipped++;
      }
    }
    setAddingFromResume(false);
    setResumeSuggestions(null);
    fetchSkills();
    if (skipped > 0) {
      setMsg({ type: 'success', text: `Added ${added} skill${added !== 1 ? 's' : ''} (${skipped} already existed).` });
    } else {
      setMsg({ type: 'success', text: `Added ${added} skill${added !== 1 ? 's' : ''} from resume.` });
    }
  };

  if (loading) {
    return (
      <div className="loading-container">
        <div className="spinner spinner-lg" />
        <span>Loading skills…</span>
      </div>
    );
  }

  const grouped = skills.reduce((acc, s) => {
    const cat = s.category || 'Other';
    if (!acc[cat]) acc[cat] = [];
    acc[cat].push(s);
    return acc;
  }, {});

  return (
    <div className="skills-page">
      <div className="page-header" style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', flexWrap: 'wrap', gap: '1rem' }}>
        <div>
          <h1>My Skills</h1>
          <p>Manage your technical skill inventory</p>
        </div>
        <div style={{ display: 'flex', gap: '0.75rem', flexWrap: 'wrap' }}>
          <button
            className="btn btn-outline"
            onClick={handleExtractFromResume}
            disabled={extractLoading}
          >
            {extractLoading ? (
              <>
                <span className="spinner" />
                Analyzing…
              </>
            ) : (
              <>
                <Sparkles size={16} />
                Add Skills from Resume
              </>
            )}
          </button>
          <button className="btn btn-primary" onClick={openAddModal}>
            <Plus size={16} />
            Add Skill
          </button>
        </div>
      </div>

      {msg && <div className={`alert alert-${msg.type}`}>{msg.text}</div>}

      {skills.length > 0 ? (
        <div className="skills-categories">
          {Object.entries(grouped).map(([cat, items]) => (
            <div key={cat} className="skills-category">
              <h3 className="skills-category-title">{cat}</h3>
              <div className="skills-grid">
                {items.map((skill) => (
                  <div key={skill.skillId} className="skill-card card-flat">
                    <div className="skill-card-top">
                      <div className="skill-card-info">
                        <h4>{skill.skillName}</h4>
                        <div className="skill-card-meta">
                          {skill.isVerified && (
                            <span className="badge badge-success">
                              <CheckCircle2 size={10} />
                              Verified
                            </span>
                          )}
                          <span className="badge badge-neutral">
                            {skill.source?.replace(/_/g, ' ')}
                          </span>
                        </div>
                      </div>
                      <div className="skill-card-actions">
                        <button
                          className="btn btn-ghost btn-sm"
                          onClick={() => openEdit(skill)}
                          title="Edit"
                        >
                          <Pencil size={14} />
                        </button>
                        <button
                          className="btn btn-ghost btn-sm"
                          onClick={() => setDeleteConfirm(skill)}
                          title="Delete"
                        >
                          <Trash2 size={14} />
                        </button>
                      </div>
                    </div>

                    <div className="skill-proficiency">
                      <span className="skill-proficiency-label">Proficiency</span>
                      <div className="skill-proficiency-bar">
                        {[1, 2, 3].map((lvl) => (
                          <div
                            key={lvl}
                            className={`skill-proficiency-dot ${
                              lvl <= skill.proficiencyLevel ? 'active' : ''
                            }`}
                          />
                        ))}
                      </div>
                      <span className="skill-proficiency-text">
                        {PROFICIENCY_LABELS[skill.proficiencyLevel]}
                      </span>
                    </div>

                    {skill.updatedAt && (
                      <div className="skill-card-date">
                        Updated {new Date(skill.updatedAt).toLocaleDateString()}
                      </div>
                    )}
                  </div>
                ))}
              </div>
            </div>
          ))}
        </div>
      ) : (
        <div className="card">
          <div className="empty-state">
            <Wrench />
            <h3>No skills added</h3>
            <p>Add your technical skills to improve your readiness score.</p>
            <button
              className="btn btn-primary"
              onClick={openAddModal}
              style={{ marginTop: '1rem' }}
            >
              <Plus size={16} />
              Add Your First Skill
            </button>
          </div>
        </div>
      )}

      {/* Add Modal */}
      {showAdd && (
        <div className="modal-overlay" onClick={() => setShowAdd(false)}>
          <div className="modal" onClick={(e) => e.stopPropagation()}>
            <div className="modal-header">
              <h2>Add New Skill</h2>
              <button className="btn btn-ghost btn-sm" onClick={() => setShowAdd(false)}>
                <X size={18} />
              </button>
            </div>
            <form onSubmit={handleAdd}>
              <div className="modal-body" style={{ display: 'flex', flexDirection: 'column', gap: 'var(--space-5)' }}>
                <div className="form-group">
                  <label className="form-label">Skill Category</label>
                  <select
                    className="form-select"
                    value={selectedCategoryId}
                    onChange={(e) => handleCategoryChange(e.target.value)}
                    required
                  >
                    <option value="">Select category</option>
                    {skillCatalog.categories.map((category) => (
                      <option key={category.id} value={category.id}>
                        {category.label}
                      </option>
                    ))}
                  </select>
                </div>

                <div className="form-group">
                  <label className="form-label">Skill</label>
                  <select
                    className="form-select"
                    value={selectedSkillId}
                    onChange={(e) => handleSkillChange(e.target.value)}
                    required
                  >
                    <option value="">Select skill</option>
                    {availableCatalogSkills.map((skill) => (
                      <option key={skill.id} value={skill.id}>
                        {skill.label}
                      </option>
                    ))}
                  </select>
                </div>

                <div className="form-group">
                  <label className="form-label">Selected Skill</label>
                  <div className="skills-picker-pills">
                    {addForm.skillName ? (
                      <span className="picker-pill">
                        {addForm.skillName}
                        <button
                          type="button"
                          className="picker-pill-remove"
                          onClick={() => {
                            setSelectedSkillId('');
                            setAddForm((prev) => ({ ...prev, skillName: '' }));
                          }}
                          aria-label="Clear selected skill"
                        >
                          <X size={12} />
                        </button>
                      </span>
                    ) : (
                      <span className="picker-pill picker-pill-muted">No skill selected</span>
                    )}
                  </div>
                </div>
                <div className="form-group">
                  <label className="form-label">Proficiency Level</label>
                  <div className="skill-level-picker">
                    {[1, 2, 3].map((lvl) => (
                      <button
                        key={lvl}
                        type="button"
                        className={`skill-level-btn ${
                          addForm.proficiencyLevel === lvl ? 'active' : ''
                        }`}
                        onClick={() =>
                          setAddForm({ ...addForm, proficiencyLevel: lvl })
                        }
                      >
                        <Star
                          size={16}
                          fill={addForm.proficiencyLevel >= lvl ? 'currentColor' : 'none'}
                        />
                        {PROFICIENCY_LABELS[lvl]}
                      </button>
                    ))}
                  </div>
                </div>
              </div>
              <div className="modal-footer">
                <button
                  type="button"
                  className="btn btn-outline"
                  onClick={() => setShowAdd(false)}
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  className="btn btn-primary"
                  disabled={addLoading || !addForm.skillName}
                >
                  {addLoading ? (
                    <>
                      <span className="spinner" />
                      Adding…
                    </>
                  ) : (
                    <>
                      <Plus size={16} />
                      Add Skill
                    </>
                  )}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Edit Modal */}
      {editSkill && (
        <div className="modal-overlay" onClick={() => setEditSkill(null)}>
          <div className="modal" onClick={(e) => e.stopPropagation()}>
            <div className="modal-header">
              <h2>Edit: {editSkill.skillName}</h2>
              <button className="btn btn-ghost btn-sm" onClick={() => setEditSkill(null)}>
                <X size={18} />
              </button>
            </div>
            <form onSubmit={handleEdit}>
              <div className="modal-body">
                <div className="form-group">
                  <label className="form-label">Proficiency Level</label>
                  <div className="skill-level-picker">
                    {[1, 2, 3].map((lvl) => (
                      <button
                        key={lvl}
                        type="button"
                        className={`skill-level-btn ${editLevel === lvl ? 'active' : ''}`}
                        onClick={() => setEditLevel(lvl)}
                      >
                        <Star
                          size={16}
                          fill={editLevel >= lvl ? 'currentColor' : 'none'}
                        />
                        {PROFICIENCY_LABELS[lvl]}
                      </button>
                    ))}
                  </div>
                </div>
              </div>
              <div className="modal-footer">
                <button
                  type="button"
                  className="btn btn-outline"
                  onClick={() => setEditSkill(null)}
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  className="btn btn-primary"
                  disabled={editLoading}
                >
                  {editLoading ? (
                    <>
                      <span className="spinner" />
                      Saving…
                    </>
                  ) : (
                    <>
                      <Pencil size={16} />
                      Update
                    </>
                  )}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Resume Skill Suggestions Modal */}
      {resumeSuggestions && (
        <div className="modal-overlay" onClick={() => setResumeSuggestions(null)}>
          <div className="modal" style={{ maxWidth: '560px', width: '100%' }} onClick={(e) => e.stopPropagation()}>
            <div className="modal-header">
              <h2>
                <Sparkles size={18} style={{ marginRight: '0.5rem', verticalAlign: 'middle' }} />
                Skills Found in Resume
              </h2>
              <button className="btn btn-ghost btn-sm" onClick={() => setResumeSuggestions(null)}>
                <X size={18} />
              </button>
            </div>
            <div className="modal-body" style={{ display: 'flex', flexDirection: 'column', gap: 'var(--space-3)' }}>
              <p style={{ margin: 0, color: 'var(--text-secondary)', fontSize: '0.875rem' }}>
                {resumeSuggestions.length} skill{resumeSuggestions.length !== 1 ? 's' : ''} detected. Select the ones you want to add.
              </p>
              <div style={{ display: 'flex', gap: '0.5rem', marginBottom: '0.25rem' }}>
                <button
                  type="button"
                  className="btn btn-ghost btn-sm"
                  onClick={() => {
                    const all = {};
                    resumeSuggestions.forEach((_, i) => { all[i] = true; });
                    setSelectedSuggestions(all);
                  }}
                >
                  Select All
                </button>
                <button
                  type="button"
                  className="btn btn-ghost btn-sm"
                  onClick={() => setSelectedSuggestions({})}
                >
                  Deselect All
                </button>
              </div>
              <div style={{ display: 'flex', flexDirection: 'column', gap: '0.5rem', maxHeight: '360px', overflowY: 'auto' }}>
                {resumeSuggestions.map((s, i) => {
                  const alreadyExists = skills.some(
                    (existing) => existing.skillName.toLowerCase() === s.skillName.toLowerCase()
                  );
                  return (
                    <label
                      key={i}
                      style={{
                        display: 'flex',
                        alignItems: 'center',
                        gap: '0.75rem',
                        padding: '0.6rem 0.75rem',
                        borderRadius: 'var(--radius-md)',
                        background: 'var(--surface-2)',
                        cursor: alreadyExists ? 'default' : 'pointer',
                        opacity: alreadyExists ? 0.6 : 1,
                      }}
                    >
                      <input
                        type="checkbox"
                        checked={!!selectedSuggestions[i]}
                        disabled={alreadyExists}
                        onChange={(e) =>
                          setSelectedSuggestions((prev) => ({ ...prev, [i]: e.target.checked }))
                        }
                      />
                      <div style={{ flex: 1 }}>
                        <div style={{ fontWeight: 500 }}>{s.skillName}</div>
                        <div style={{ fontSize: '0.78rem', color: 'var(--text-secondary)' }}>
                          {s.category} · {PROFICIENCY_LABELS[s.proficiencyLevel]}
                        </div>
                      </div>
                      {alreadyExists && (
                        <span className="badge badge-neutral" style={{ fontSize: '0.7rem' }}>Already added</span>
                      )}
                    </label>
                  );
                })}
              </div>
            </div>
            <div className="modal-footer">
              <button className="btn btn-outline" onClick={() => setResumeSuggestions(null)}>
                Cancel
              </button>
              <button
                className="btn btn-primary"
                onClick={handleAddFromResume}
                disabled={addingFromResume || Object.values(selectedSuggestions).every((v) => !v)}
              >
                {addingFromResume ? (
                  <>
                    <span className="spinner" />
                    Adding…
                  </>
                ) : (
                  <>
                    <Plus size={16} />
                    Add Selected ({Object.values(selectedSuggestions).filter(Boolean).length})
                  </>
                )}
              </button>
            </div>
          </div>
        </div>
      )}

      {/* Delete Confirm */}
      {deleteConfirm && (
        <div className="modal-overlay" onClick={() => setDeleteConfirm(null)}>
          <div className="modal" onClick={(e) => e.stopPropagation()}>
            <div className="modal-header">
              <h2>Delete Skill</h2>
              <button className="btn btn-ghost btn-sm" onClick={() => setDeleteConfirm(null)}>
                <X size={18} />
              </button>
            </div>
            <div className="modal-body">
              <p>
                Are you sure you want to delete{' '}
                <strong>{deleteConfirm.skillName}</strong>? This action cannot
                be undone and may affect your readiness score.
              </p>
            </div>
            <div className="modal-footer">
              <button
                className="btn btn-outline"
                onClick={() => setDeleteConfirm(null)}
              >
                Cancel
              </button>
              <button
                className="btn btn-danger"
                onClick={handleDelete}
                disabled={deleteLoading}
              >
                {deleteLoading ? (
                  <>
                    <span className="spinner" />
                    Deleting…
                  </>
                ) : (
                  <>
                    <Trash2 size={16} />
                    Delete
                  </>
                )}
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
