import { useEffect, useMemo, useRef, useState } from "react";
import { useNavigate } from "react-router-dom";
import {
  Briefcase,
  CalendarClock,
  ChevronDown,
  MapPin,
  Megaphone,
  Plus,
  Eye,
  RefreshCw,
  Timer,
  TrendingUp,
  Users,
  CheckCircle,
  X,
} from "lucide-react";
import {
  getPlacementDashboard,
  listPlacementDrives,
  listCompanies,
  createPlacementDrive,
  publishPlacementDrive,
} from "../api/placement";
import { loadSkillCatalog } from "../utils/skillCatalog";
import {
  departmentNameFor,
  getDepartmentOptions,
  loadDepartmentCatalog,
} from "../utils/departments";
import "./PlacementOperations.css";

export default function CellPlacement() {
  const navigate = useNavigate();
  const [loading, setLoading] = useState(true);
  const [refreshing, setRefreshing] = useState(false);
  const [message, setMessage] = useState(null);

  const [stats, setStats] = useState(null);
  const [drives, setDrives] = useState([]);
  const [companies, setCompanies] = useState([]);
  const [skillCatalog, setSkillCatalog] = useState({
    categories: [],
    flatSkills: [],
  });
  const [departmentCatalog, setDepartmentCatalog] = useState({
    departments: [],
    byCode: new Map(),
    byLookupKey: new Map(),
  });
  const [selectedDepartmentCode, setSelectedDepartmentCode] = useState("");
  const [selectedAllowedDepartments, setSelectedAllowedDepartments] = useState(
    [],
  );
  const [selectedRequiredSkillId, setSelectedRequiredSkillId] = useState("");
  const [selectedRequiredSkills, setSelectedRequiredSkills] = useState([]);
  const [showCreateModal, setShowCreateModal] = useState(false);
  const [creating, setCreating] = useState(false);
  const [publishingId, setPublishingId] = useState(null);
  const [form, setForm] = useState({
    companyName: "",
    title: "",
    jobRole: "",
    description: "",
    companyExpectations: "",
    location: "",
    jobType: "INTERNSHIP",
    stipendRange: "",
    minCgpa: "",
    minReadinessScore: "",
    graduationYear: "",
    applicationDeadline: "",
    driveDate: "",
  });

  useEffect(() => {
    fetchAll(true);
  }, []);

  const companyOptions = useMemo(
    () => [
      { value: "", label: "Select company" },
      ...companies.map((company) => ({
        value: String(company.companyId),
        label: company.companyName,
      })),
    ],
    [companies],
  );

  const jobTypeOptions = useMemo(
    () => [
      { value: "INTERNSHIP", label: "Internship" },
      { value: "FULL_TIME", label: "Full Time" },
      { value: "BOTH", label: "Both" },
    ],
    [],
  );

  const requiredSkillOptions = useMemo(
    () => [
      { value: "", label: "Select skill" },
      ...skillCatalog.flatSkills.map((skill) => ({
        value: skill.id,
        label: `${skill.label} (${skill.categoryLabel})`,
      })),
    ],
    [skillCatalog],
  );

  const departmentOptions = useMemo(
    () => getDepartmentOptions(departmentCatalog, "Select department"),
    [departmentCatalog],
  );

  useEffect(() => {
    let isMounted = true;

    async function fetchCatalog() {
      try {
        const catalog = await loadSkillCatalog();
        if (!isMounted) return;
        setSkillCatalog(catalog);
      } catch (err) {
        console.error(err);
      }
    }

    fetchCatalog();

    return () => {
      isMounted = false;
    };
  }, []);

  useEffect(() => {
    let isMounted = true;

    async function fetchDepartmentCatalog() {
      try {
        const catalog = await loadDepartmentCatalog();
        if (!isMounted) return;
        setDepartmentCatalog(catalog);
      } catch (err) {
        console.error(err);
      }
    }

    fetchDepartmentCatalog();

    return () => {
      isMounted = false;
    };
  }, []);

  async function fetchAll(initialLoad = false) {
    if (initialLoad) setLoading(true);
    else setRefreshing(true);

    try {
      const [statsRes, drivesRes, companiesRes] = await Promise.allSettled([
        getPlacementDashboard(),
        listPlacementDrives(),
        listCompanies(),
      ]);

      setStats(statsRes.status === "fulfilled" ? statsRes.value.data : null);
      setDrives(
        drivesRes.status === "fulfilled"
          ? drivesRes.value.data?.content || []
          : [],
      );
      setCompanies(companiesFromSettledResult(companiesRes));
    } catch (err) {
      console.error(err);
      setMessage({ type: "danger", text: "Failed to load placement data." });
    } finally {
      setLoading(false);
      setRefreshing(false);
    }
  }

  const handleRefresh = () => {
    setMessage(null);
    fetchAll(false);
  };

  const handleCreateDrive = async (event) => {
    event.preventDefault();
    if (!form.companyName.trim() || !form.title.trim()) {
      setMessage({ type: "danger", text: "Company name and title are required." });
      return;
    }

    setCreating(true);
    setMessage(null);
    try {
      const payload = {
        companyName: form.companyName.trim(),
        title: form.title.trim(),
        jobRole: nullableString(form.jobRole),
        description: nullableString(form.description),
        companyExpectations: nullableString(form.companyExpectations),
        location: nullableString(form.location),
        jobType: nullableString(form.jobType),
        stipendRange: nullableString(form.stipendRange),
        minCgpa: nullableNumber(form.minCgpa),
        minReadinessScore: nullableNumber(form.minReadinessScore),
        graduationYear: nullableInteger(form.graduationYear),
        allowedDepartmentsCsv: nullableCsv(
          selectedAllowedDepartments.join(", "),
        ),
        requiredSkillsCsv: nullableCsv(selectedRequiredSkills.join(", ")),
        applicationDeadline: nullableDateTime(form.applicationDeadline),
        driveDate: nullableDateTime(form.driveDate),
      };

      await createPlacementDrive(payload);
      setMessage({
        type: "success",
        text: "Placement drive created successfully.",
      });
      setShowCreateModal(false);
      setForm({
        companyName: "",
        title: "",
        jobRole: "",
        description: "",
        companyExpectations: "",
        location: "",
        jobType: "INTERNSHIP",
        stipendRange: "",
        minCgpa: "",
        minReadinessScore: "",
        graduationYear: "",
        applicationDeadline: "",
        driveDate: "",
      });
      setSelectedDepartmentCode("");
      setSelectedAllowedDepartments([]);
      setSelectedRequiredSkillId("");
      setSelectedRequiredSkills([]);
      fetchAll(false);
    } catch (err) {
      console.error(err);
      setMessage({
        type: "danger",
        text: extractError(err, "Failed to create placement drive."),
      });
    } finally {
      setCreating(false);
    }
  };

  const handlePublishDrive = async (driveId) => {
    if (!window.confirm("Publish this drive? Students will be able to see and apply for it.")) return;
    setPublishingId(driveId);
    setMessage(null);
    try {
      await publishPlacementDrive(driveId);
      setMessage({ type: "success", text: "Drive published successfully. Students can now apply." });
      fetchAll(false);
    } catch (err) {
      console.error(err);
      setMessage({
        type: "danger",
        text: extractError(err, "Failed to publish placement drive."),
      });
    } finally {
      setPublishingId(null);
    }
  };

  const addRequiredSkill = () => {
    if (!selectedRequiredSkillId) return;
    const selectedSkill = skillCatalog.flatSkills.find(
      (skill) => skill.id === selectedRequiredSkillId,
    );
    if (!selectedSkill) return;

    setSelectedRequiredSkills((prev) => {
      if (prev.includes(selectedSkill.label)) return prev;
      return [...prev, selectedSkill.label];
    });
    setSelectedRequiredSkillId("");
  };

  const removeRequiredSkill = (label) => {
    setSelectedRequiredSkills((prev) =>
      prev.filter((skill) => skill !== label),
    );
  };

  const addAllowedDepartment = () => {
    if (!selectedDepartmentCode) return;
    setSelectedAllowedDepartments((prev) => {
      if (prev.includes(selectedDepartmentCode)) return prev;
      return [...prev, selectedDepartmentCode];
    });
    setSelectedDepartmentCode("");
  };

  const removeAllowedDepartment = (departmentCode) => {
    setSelectedAllowedDepartments((prev) =>
      prev.filter((code) => code !== departmentCode),
    );
  };

  if (loading) {
    return (
      <div className="loading-container">
        <div className="spinner spinner-lg" />
        <span>Loading placement dashboard…</span>
      </div>
    );
  }

  return (
    <div className="placement-page">
      <div className="page-header placement-header">
        <div>
          <h1>Placement Dashboard</h1>
          <p>Manage drives, applications, and placement statistics.</p>
        </div>
        <div style={{ display: "flex", gap: "var(--space-3)" }}>
          <button
            className="btn btn-outline"
            onClick={handleRefresh}
            disabled={refreshing}
          >
            <RefreshCw size={16} className={refreshing ? "spin-icon" : ""} />
            {refreshing ? "Refreshing…" : "Refresh"}
          </button>
          <button
            className="btn btn-primary"
            onClick={() => setShowCreateModal(true)}
          >
            <Plus size={16} />
            Create Drive
          </button>
        </div>
      </div>

      {message && (
        <div className={`alert alert-${message.type}`}>{message.text}</div>
      )}

      <div className="stat-grid">
        <StatCard
          icon={Briefcase}
          label="Total Drives"
          value={stats?.totalDrives || 0}
          tone="blue"
        />
        <StatCard
          icon={Users}
          label="Total Applications"
          value={stats?.totalApplications || 0}
          tone="orange"
        />
        <StatCard
          icon={CheckCircle}
          label="Placed Students"
          value={stats?.totalPlaced || 0}
          tone="green"
        />
        <StatCard
          icon={TrendingUp}
          label="Placement Rate"
          value={
            stats?.totalApplications
              ? `${((stats.totalPlaced / stats.totalApplications) * 100).toFixed(1)}%`
              : "0%"
          }
          tone="teal"
        />
      </div>

      <section className="card">
        <div className="placement-card-header">
          <div>
            <h3>Active Placement Drives</h3>
            {drives.length > 0 && (
              <p className="drives-subtitle">
                {drives.length} drive{drives.length !== 1 ? "s" : ""} total
              </p>
            )}
          </div>
          <span className="badge badge-primary">Cell View</span>
        </div>

        {drives.length ? (
          <div className="drives-card-grid">
            {drives.map((item) => {
              const skills = parseSkillList(
                item.requiredSkills ?? item.requiredSkillsCsv,
              );
              const isPublished =
                item.isPublished ||
                String(item.status || "").toUpperCase() === "PUBLISHED";
              return (
                <article key={item.driveId} className="drive-card">
                  <div className="drive-card-header">
                    <div className="drive-card-company">
                      <div className="drive-card-avatar">
                        {(item.companyName || "?").slice(0, 1).toUpperCase()}
                      </div>
                      <div className="drive-card-company-info">
                        <h4>{item.companyName || "N/A"}</h4>
                        <span>{item.title || item.jobRole || "N/A"}</span>
                      </div>
                    </div>
                    <div className="drive-card-badges">
                      <span
                        className={`badge ${isPublished ? "badge-success" : "badge-neutral"}`}
                      >
                        {item.status || "DRAFT"}
                      </span>
                      <span
                        className={`badge ${item.mentorApprovalRequired ? "badge-warning" : "badge-neutral"}`}
                      >
                        {item.mentorApprovalRequired
                          ? "Mentor Gate"
                          : "No Gate"}
                      </span>
                    </div>
                  </div>

                  <div className="drive-card-meta">
                    <div className="drive-meta-item">
                      <Briefcase size={13} />
                      <span>{item.stipendRange || "N/A"}</span>
                    </div>
                    <div className="drive-meta-item">
                      <MapPin size={13} />
                      <span>{item.location || "N/A"}</span>
                    </div>
                    <div className="drive-meta-item">
                      <CalendarClock size={13} />
                      <span>{formatDate(item.applicationDeadline)}</span>
                    </div>
                    <div className="drive-meta-item">
                      <Users size={13} />
                      <span>
                        {item.applicationCount || 0} applicant
                        {item.applicationCount !== 1 ? "s" : ""}
                      </span>
                    </div>
                  </div>

                  <div className="drive-card-skills">
                    {skills.length ? (
                      <>
                        {skills.slice(0, 3).map((skill) => (
                          <span
                            key={`${item.driveId}-${skill}`}
                            className="skill-pill"
                          >
                            {skill}
                          </span>
                        ))}
                        {skills.length > 3 && (
                          <span className="skill-pill skill-pill-muted">
                            +{skills.length - 3}
                          </span>
                        )}
                      </>
                    ) : (
                      <span className="skill-pill skill-pill-muted">
                        No skills listed
                      </span>
                    )}
                  </div>

                  <div className="drive-card-footer">
                    <span className="drive-deadline-hint">
                      <Timer size={12} />
                      {formatTimeRemaining(item.applicationDeadline)}
                    </span>
                    <div style={{ display: "flex", gap: "var(--space-2)" }}>
                      {!isPublished && (
                        <button
                          className="btn btn-sm btn-primary drive-view-btn"
                          onClick={() => handlePublishDrive(item.driveId)}
                          disabled={publishingId === item.driveId}
                          title="Publish this drive so students can apply"
                        >
                          <Megaphone size={13} />
                          {publishingId === item.driveId ? "Publishing…" : "Publish"}
                        </button>
                      )}
                      <button
                        className="btn btn-sm btn-outline drive-view-btn"
                        onClick={() => navigate(`/placement/${item.driveId}`)}
                      >
                        <Eye size={13} />
                        Details
                      </button>
                    </div>
                  </div>
                </article>
              );
            })}
          </div>
        ) : (
          <div className="drives-empty-state">
            <Briefcase size={40} />
            <p>No placement drives found.</p>
            <span>Create a new drive to get started.</span>
          </div>
        )}
      </section>

      {/* Create Modal */}
      {showCreateModal && (
        <div
          className="modal-overlay"
          onClick={() => setShowCreateModal(false)}
        >
          <div
            className="modal"
            onClick={(e) => e.stopPropagation()}
            style={{ maxWidth: "600px" }}
          >
            <div className="modal-header">
              <h2>Create New Placement Drive</h2>
              <button
                className="btn btn-ghost btn-sm"
                onClick={() => setShowCreateModal(false)}
              >
                <X size={18} />
              </button>
            </div>
            <form onSubmit={handleCreateDrive}>
              <div
                className="modal-body"
                style={{ display: "grid", gap: "var(--space-3)" }}
              >
                <div className="form-group">
                  <label className="form-label">Company</label>
                  <input
                    className="form-input"
                    value={form.companyName}
                    onChange={(e) =>
                      setForm((prev) => ({ ...prev, companyName: e.target.value }))
                    }
                    placeholder="e.g. Google, Microsoft, Accenture"
                    required
                  />
                </div>

                <div className="form-group">
                  <label className="form-label">Title</label>
                  <input
                    className="form-input"
                    value={form.title}
                    onChange={(e) =>
                      setForm((prev) => ({ ...prev, title: e.target.value }))
                    }
                    placeholder="Software Engineer Intern"
                    required
                  />
                </div>

                <div className="form-group">
                  <label className="form-label">Job Role</label>
                  <input
                    className="form-input"
                    value={form.jobRole}
                    onChange={(e) =>
                      setForm((prev) => ({ ...prev, jobRole: e.target.value }))
                    }
                    placeholder="Backend Developer"
                  />
                </div>

                <div className="form-group">
                  <label className="form-label">Location</label>
                  <input
                    className="form-input"
                    value={form.location}
                    onChange={(e) =>
                      setForm((prev) => ({ ...prev, location: e.target.value }))
                    }
                    placeholder="Coimbatore / Remote"
                  />
                </div>

                <div className="placement-grid-2">
                  <div className="form-group">
                    <label className="form-label">Job Type</label>
                    <ModernSelect
                      value={form.jobType}
                      onChange={(value) =>
                        setForm((prev) => ({ ...prev, jobType: value }))
                      }
                      options={jobTypeOptions}
                    />
                  </div>

                  <div className="form-group">
                    <label className="form-label">Stipend Range</label>
                    <input
                      className="form-input"
                      value={form.stipendRange}
                      onChange={(e) =>
                        setForm((prev) => ({
                          ...prev,
                          stipendRange: e.target.value,
                        }))
                      }
                      placeholder="4 LPA - 6 LPA"
                    />
                  </div>
                </div>

                <div className="placement-grid-2">
                  <div className="form-group">
                    <label className="form-label">Minimum CGPA</label>
                    <input
                      type="number"
                      className="form-input"
                      step="0.01"
                      min="0"
                      max="10"
                      value={form.minCgpa}
                      onChange={(e) =>
                        setForm((prev) => ({
                          ...prev,
                          minCgpa: e.target.value,
                        }))
                      }
                    />
                  </div>

                  <div className="form-group">
                    <label className="form-label">Minimum Readiness</label>
                    <input
                      type="number"
                      className="form-input"
                      step="0.01"
                      min="0"
                      value={form.minReadinessScore}
                      onChange={(e) =>
                        setForm((prev) => ({
                          ...prev,
                          minReadinessScore: e.target.value,
                        }))
                      }
                    />
                  </div>
                </div>

                <div className="placement-grid">
                  <div className="form-group">
                    <label className="form-label">Graduation Year</label>
                    <input
                      type="number"
                      className="form-input"
                      min="2020"
                      max="2100"
                      value={form.graduationYear}
                      onChange={(e) =>
                        setForm((prev) => ({
                          ...prev,
                          graduationYear: e.target.value,
                        }))
                      }
                    />
                  </div>
                </div>

                <div className="placement-grid">
                  <div className="form-group">
                    <label className="form-label">
                      Allowed Departments (select and add)
                    </label>
                    <div className="skill-picker-row">
                      <ModernSelect
                        value={selectedDepartmentCode}
                        onChange={setSelectedDepartmentCode}
                        options={departmentOptions}
                      />
                      <button
                        type="button"
                        className="btn btn-outline"
                        onClick={addAllowedDepartment}
                      >
                        Add
                      </button>
                    </div>
                    <div
                      className="skill-pill-list skill-pill-wrap"
                      style={{ marginTop: "var(--space-2)" }}
                    >
                      {selectedAllowedDepartments.length ? (
                        selectedAllowedDepartments.map((departmentCode) => (
                          <span key={departmentCode} className="skill-pill">
                            {departmentCode}
                            <button
                              type="button"
                              className="pill-remove-btn"
                              onClick={() =>
                                removeAllowedDepartment(departmentCode)
                              }
                              aria-label={`Remove ${departmentCode}`}
                            >
                              <X size={12} />
                            </button>
                          </span>
                        ))
                      ) : (
                        <span className="skill-pill skill-pill-muted">
                          All departments are eligible
                        </span>
                      )}
                    </div>
                  </div>
                </div>

                <div className="form-group">
                  <label className="form-label">
                    Required Skills (select and add)
                  </label>
                  <div className="skill-picker-row">
                    <ModernSelect
                      value={selectedRequiredSkillId}
                      onChange={setSelectedRequiredSkillId}
                      options={requiredSkillOptions}
                    />
                    <button
                      type="button"
                      className="btn btn-outline"
                      onClick={addRequiredSkill}
                    >
                      Add
                    </button>
                  </div>
                  <div
                    className="skill-pill-list skill-pill-wrap"
                    style={{ marginTop: "var(--space-2)" }}
                  >
                    {selectedRequiredSkills.length ? (
                      selectedRequiredSkills.map((skill) => (
                        <span key={skill} className="skill-pill">
                          {skill}
                          <button
                            type="button"
                            className="pill-remove-btn"
                            onClick={() => removeRequiredSkill(skill)}
                            aria-label={`Remove ${skill}`}
                          >
                            <X size={12} />
                          </button>
                        </span>
                      ))
                    ) : (
                      <span className="skill-pill skill-pill-muted">
                        No skills selected
                      </span>
                    )}
                  </div>
                </div>

                <div className="placement-grid-2">
                  <div className="form-group">
                    <label className="form-label">Application Deadline</label>
                    <input
                      type="datetime-local"
                      className="form-input"
                      value={form.applicationDeadline}
                      onChange={(e) =>
                        setForm((prev) => ({
                          ...prev,
                          applicationDeadline: e.target.value,
                        }))
                      }
                    />
                  </div>

                  <div className="form-group">
                    <label className="form-label">Drive Date</label>
                    <input
                      type="datetime-local"
                      className="form-input"
                      value={form.driveDate}
                      onChange={(e) =>
                        setForm((prev) => ({
                          ...prev,
                          driveDate: e.target.value,
                        }))
                      }
                    />
                  </div>
                </div>

                <div className="form-group">
                  <label className="form-label">Description</label>
                  <textarea
                    className="form-input"
                    rows={4}
                    value={form.description}
                    onChange={(e) =>
                      setForm((prev) => ({
                        ...prev,
                        description: e.target.value,
                      }))
                    }
                    placeholder="Brief drive description"
                  />
                </div>

                <div className="form-group">
                  <label className="form-label">Company Expectations</label>
                  <textarea
                    className="form-input"
                    rows={5}
                    value={form.companyExpectations}
                    onChange={(e) =>
                      setForm((prev) => ({
                        ...prev,
                        companyExpectations: e.target.value,
                      }))
                    }
                    placeholder="List what the company expects from candidates, e.g. skills, attitude, knowledge areas"
                  />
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
                <button
                  type="submit"
                  className="btn btn-primary"
                  disabled={creating}
                >
                  {creating ? "Creating..." : "Create"}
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
        <Icon size={18} />
      </div>
      <div className="stat-content">
        <div className="stat-label">{label}</div>
        <div className="stat-value">{value}</div>
      </div>
    </div>
  );
}

function companiesFromSettledResult(result) {
  if (result?.status !== "fulfilled") return [];
  const data = result.value?.data;
  if (Array.isArray(data)) return data;
  if (Array.isArray(data?.content)) return data.content;
  return [];
}

function nullableString(value) {
  const trimmed = String(value ?? "").trim();
  return trimmed ? trimmed : null;
}

function nullableCsv(value) {
  const normalized = String(value ?? "")
    .split(",")
    .map((entry) => entry.trim())
    .filter(Boolean)
    .join(", ");
  return normalized || null;
}

function nullableNumber(value) {
  if (value === "" || value === null || value === undefined) return null;
  const parsed = Number(value);
  return Number.isFinite(parsed) ? parsed : null;
}

function nullableInteger(value) {
  if (value === "" || value === null || value === undefined) return null;
  const parsed = Number.parseInt(value, 10);
  return Number.isFinite(parsed) ? parsed : null;
}

function nullableDateTime(value) {
  const trimmed = String(value ?? "").trim();
  return trimmed || null;
}

function extractError(err, fallback) {
  return err?.response?.data?.message || err?.response?.data?.error || fallback;
}

function parseSkillList(value) {
  if (!value) return [];
  if (Array.isArray(value))
    return value.map((s) => String(s).trim()).filter(Boolean);
  return String(value)
    .split(",")
    .map((s) => s.trim())
    .filter(Boolean);
}

function formatDate(value) {
  if (!value) return "N/A";
  const parsed = new Date(value);
  if (Number.isNaN(parsed.getTime())) return String(value);
  return parsed.toLocaleString();
}

function formatTimeRemaining(value) {
  if (!value) return "N/A";
  const deadline = new Date(value);
  if (Number.isNaN(deadline.getTime())) return "N/A";
  const remainingMs = deadline.getTime() - Date.now();
  if (remainingMs <= 0) return "Closed";
  const totalHours = Math.floor(remainingMs / (1000 * 60 * 60));
  const days = Math.floor(totalHours / 24);
  const hours = totalHours % 24;
  if (days > 0) return `${days}d ${hours}h`;
  return `${hours}h`;
}

function ModernSelect({ value, onChange, options }) {
  const [open, setOpen] = useState(false);
  const rootRef = useRef(null);

  useEffect(() => {
    const handleOutsideClick = (event) => {
      if (!rootRef.current?.contains(event.target)) {
        setOpen(false);
      }
    };

    document.addEventListener("mousedown", handleOutsideClick);
    return () => document.removeEventListener("mousedown", handleOutsideClick);
  }, []);

  const selected =
    options.find((option) => String(option.value) === String(value)) ||
    options[0];

  return (
    <div className={`po-modern-select ${open ? "open" : ""}`} ref={rootRef}>
      <button
        type="button"
        className="po-modern-select-trigger"
        onClick={() => setOpen((prev) => !prev)}
      >
        <span className="po-modern-select-value">
          {selected?.label || "Select"}
        </span>
        <ChevronDown size={16} className="po-modern-select-chevron" />
      </button>

      <div className="po-modern-select-menu" role="listbox">
        {options.map((option) => {
          const isActive = String(option.value) === String(value);
          return (
            <button
              key={String(option.value)}
              type="button"
              className={`po-modern-select-option ${isActive ? "active" : ""}`}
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
