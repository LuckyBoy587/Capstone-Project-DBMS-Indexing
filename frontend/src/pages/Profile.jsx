import { useState, useEffect, useRef, useMemo } from "react";
import {
  User,
  Mail,
  Phone,
  Hash,
  Building2,
  Calendar,
  GraduationCap,
  Award,
  Code2,
  ExternalLink,
  CheckCircle2,
  Clock,
  Plus,
  X,
  ChevronDown,
} from "lucide-react";
import { getProfile, getMyAcademicCgpa, linkLeetCode, updateSection } from "../api/student";
import { getMentorProfile, updateMentorProfile } from "../api/placement";
import { getDepartmentCatalog } from "../api/auth";
import { useAuth } from "../context/AuthContext";
import ResumeUpload from "../components/ResumeUpload";
import "./Profile.css";

export default function Profile() {
  const [profile, setProfile] = useState(null);
  const [loading, setLoading] = useState(true);
  const [isPreviewOpen, setIsPreviewOpen] = useState(false);
  const [showModal, setShowModal] = useState(false);
  const [username, setUsername] = useState("");
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState("");
  const [calculatedCgpa, setCalculatedCgpa] = useState(null);
  const [sectionSubmitting, setSectionSubmitting] = useState(false);
  const [sectionError, setSectionError] = useState("");

  const { roles = [] } = useAuth();
  const isMentor = roles.includes("FACULTY_MENTOR");

  const [mentorDept, setMentorDept] = useState("");
  const [mentorSection, setMentorSection] = useState("");
  const [mentorGradYear, setMentorGradYear] = useState("");
  const [departments, setDepartments] = useState([]);

  const departmentOptions = useMemo(() => [
    { value: "", label: "Select Department" },
    ...departments.map((dept) => ({
      value: dept.code,
      label: `${dept.name} (${dept.code})`,
    })),
  ], [departments]);

  const sectionOptions = useMemo(() => [
    { value: "", label: "Select Section" },
    ...["A", "B", "C", "D"].map((letter) => ({
      value: letter,
      label: `Section ${letter}`,
    })),
  ], []);

  const gradYearOptions = useMemo(() => [
    { value: "", label: "Select Graduation Year" },
    ...Array.from({ length: 7 }, (_, i) => 2024 + i).map((year) => ({
      value: String(year),
      label: `Class of ${year}`,
    })),
  ], []);

  useEffect(() => {
    if (isMentor) {
      fetchMentorProfile();
    } else {
      fetchProfile();
    }
  }, [isMentor]);

  const fetchProfile = () => {
    setLoading(true);
    Promise.allSettled([getProfile(), getMyAcademicCgpa()])
      .then(([profileRes, cgpaRes]) => {
        if (profileRes.status === "fulfilled") {
          setProfile(profileRes.value.data);
        }

        if (cgpaRes.status === "fulfilled") {
          setCalculatedCgpa(cgpaRes.value.data?.cgpa ?? null);
        }
      })
      .catch(console.error)
      .finally(() => setLoading(false));
  };

  const fetchMentorProfile = () => {
    setLoading(true);
    Promise.allSettled([getMentorProfile(), getDepartmentCatalog()])
      .then(([profileRes, deptRes]) => {
        if (profileRes.status === "fulfilled") {
          const data = profileRes.value.data;
          setProfile(data);
          setMentorDept(data.department || "");
          setMentorSection(data.section || "");
          setMentorGradYear(data.graduationYear || "");
        }
        if (deptRes.status === "fulfilled") {
          setDepartments(deptRes.value.data || []);
        }
      })
      .catch(console.error)
      .finally(() => setLoading(false));
  };

  const handleMentorProfileUpdate = (e) => {
    e.preventDefault();
    if (!mentorDept || !mentorSection || !mentorGradYear) {
      setSectionError("All fields (Department, Section, Graduation Year) are required");
      return;
    }
    setSectionSubmitting(true);
    setSectionError("");

    updateMentorProfile({
      department: mentorDept,
      section: mentorSection,
      graduationYear: parseInt(mentorGradYear, 10),
    })
      .then((res) => {
        setProfile(res.data);
      })
      .catch((err) => {
        setSectionError(
          err.response?.data?.message || "Failed to update mentor profile."
        );
      })
      .finally(() => {
        setSectionSubmitting(false);
      });
  };

  const handleLinkAccount = (e) => {
    e.preventDefault();
    const trimmedUsername = username.trim();
    if (!trimmedUsername) {
      setError("Username is required");
      return;
    }

    setSubmitting(true);
    setError("");
    linkLeetCode(trimmedUsername)
      .then(() => {
        setShowModal(false);
        setUsername("");
        fetchProfile();
      })
      .catch((err) => {
        setError(
          err.response?.data?.message ||
            "Failed to link account. Please check the username.",
        );
      })
      .finally(() => {
        setSubmitting(false);
      });
  };

  const handleSectionUpdate = (newSection) => {
    setSectionSubmitting(true);
    setSectionError("");
    updateSection(newSection)
      .then((res) => {
        setProfile(res.data);
      })
      .catch((err) => {
        setSectionError(
          err.response?.data?.message || "Failed to update section."
        );
      })
      .finally(() => {
        setSectionSubmitting(false);
      });
  };

  if (loading && !profile) {
    return (
      <div className="loading-container">
        <div className="spinner spinner-lg" />
        <span>Loading profile…</span>
      </div>
    );
  }

  if (!profile) {
    return (
      <div className="empty-state">
        <h3>Unable to load profile</h3>
        <p>Please try refreshing the page.</p>
      </div>
    );
  }

  if (isMentor) {
    return (
      <div className="profile-page">
        <div className="profile-layout">
          <div className="profile-main">
            <div className="page-header">
              <h1>My Profile</h1>
              <p>Your department, assigned section, and graduation year details</p>
            </div>

            {/* Profile Hero */}
            <div className="profile-hero card">
              <div className="profile-hero-avatar">
                {profile?.fullName?.charAt(0) || "M"}
              </div>
              <div className="profile-hero-info">
                <h2>{profile?.fullName}</h2>
                <p>Faculty Mentor • {profile?.email}</p>
                <div className="profile-hero-badges">
                  {profile?.department && (
                    <span className="badge badge-primary">
                      Dept: {profile.department}
                    </span>
                  )}
                  {profile?.section && (
                    <span className="badge badge-info">
                      Section: {profile.section}
                    </span>
                  )}
                  {profile?.graduationYear && (
                    <span className="badge badge-success">
                      Grad Year: {profile.graduationYear}
                    </span>
                  )}
                </div>
              </div>
            </div>

            {/* Mentor Config Card */}
            <div className="card">
              <h3 className="profile-section-title">Class Section Configuration</h3>
              <form onSubmit={handleMentorProfileUpdate} className="mentor-profile-form">
                <div className="form-group-grid">
                  <div className="form-group">
                    <label className="form-label">Department</label>
                    <ModernSelect
                      value={mentorDept}
                      onChange={setMentorDept}
                      options={departmentOptions}
                    />
                  </div>

                  <div className="form-group">
                    <label className="form-label">Section</label>
                    <ModernSelect
                      value={mentorSection}
                      onChange={setMentorSection}
                      options={sectionOptions}
                    />
                  </div>

                  <div className="form-group">
                    <label className="form-label">Graduation Year</label>
                    <ModernSelect
                      value={mentorGradYear}
                      onChange={setMentorGradYear}
                      options={gradYearOptions}
                    />
                  </div>
                </div>

                {sectionError && (
                  <div className="form-error" style={{ marginTop: "var(--space-4)" }}>
                    {sectionError}
                  </div>
                )}

                <div className="mentor-form-actions">
                  <button
                    type="submit"
                    className="btn btn-primary"
                    disabled={sectionSubmitting}
                  >
                    {sectionSubmitting ? (
                      <>
                        <div
                          className="spinner"
                          style={{
                            width: "16px",
                            height: "16px",
                            borderWidth: "2px",
                            marginRight: "8px",
                            display: "inline-block"
                          }}
                        />
                        Saving...
                      </>
                    ) : (
                      "Save Configuration"
                    )}
                  </button>
                </div>
              </form>
            </div>
          </div>
        </div>
      </div>
    );
  }

  const formattedCgpa =
    calculatedCgpa != null && !Number.isNaN(Number(calculatedCgpa))
      ? Number(calculatedCgpa).toFixed(2)
      : "--";

  return (
    <div className="profile-page">
      <div className={`profile-layout ${isPreviewOpen ? "preview-open" : ""}`}>
        <div className="profile-main">
          <div className="page-header">
            <h1>My Profile</h1>
            <p>Your academic and account information</p>
          </div>

          {/* Profile Hero */}
          <div className="profile-hero card">
            <div className="profile-hero-avatar">
              {profile.fullName?.charAt(0) || "S"}
            </div>
            <div className="profile-hero-info">
              <h2>{profile.fullName}</h2>
              <p>{profile.department}</p>
              <div className="profile-hero-badges">
                <span className="badge badge-primary">
                  Year {profile.yearOfStudy}
                </span>
                <span className="badge badge-info">
                  Grad {profile.graduationYear}
                </span>
                <span className="badge badge-success">
                  CGPA {formattedCgpa}
                </span>
              </div>
            </div>
          </div>

          <div className="profile-grid">
            {/* Personal Info */}
            <div className="card">
              <h3 className="profile-section-title">Personal Information</h3>
              <div className="profile-fields">
                <ProfileField
                  icon={User}
                  label="Full Name"
                  value={profile.fullName}
                />
                <ProfileField icon={Mail} label="Email" value={profile.email} />
                <ProfileField
                  icon={Phone}
                  label="Phone"
                  value={profile.phone || "Not provided"}
                />
                <ProfileField
                  icon={Hash}
                  label="Roll No"
                  value={profile.collegeRollNo}
                />
              </div>
            </div>

            {/* Academic Info */}
            <div className="card">
              <h3 className="profile-section-title">Academic Details</h3>
              <div className="profile-fields">
                <ProfileField
                  icon={Building2}
                  label="Department"
                  value={profile.department}
                />
                <ProfileField
                  icon={Calendar}
                  label="Year of Study"
                  value={`${profile.yearOfStudy}${ordinal(profile.yearOfStudy)} Year`}
                />
                <ProfileField
                  icon={GraduationCap}
                  label="Graduation Year"
                  value={profile.graduationYear}
                />
                <ProfileField
                  icon={Building2}
                  label="Class Section"
                  value={
                    <div className="section-edit-container">
                      {["A", "B", "C", "D"].map((letter) => (
                        <button
                          key={letter}
                          className={`section-btn ${profile.section === letter ? "active" : ""}`}
                          onClick={() => handleSectionUpdate(letter)}
                          disabled={sectionSubmitting}
                          title={`Select Section ${letter}`}
                        >
                          {letter}
                        </button>
                      ))}
                      {sectionSubmitting && (
                        <div
                          className="spinner"
                          style={{
                            width: "16px",
                            height: "16px",
                            borderWidth: "2px",
                            marginLeft: "8px",
                            display: "inline-block"
                          }}
                        />
                      )}
                      {sectionError && <span className="section-error-msg">{sectionError}</span>}
                    </div>
                  }
                />
                <ProfileField
                  icon={Award}
                  label="CGPA"
                  value={formattedCgpa}
                />
              </div>
            </div>
          </div>

          <div className={`profile-secondary-grid ${isPreviewOpen ? "preview-open" : ""}`}>
            {/* Coding Platform */}
            <div className="card profile-coding-card">
              <div className="profile-section-header">
                <h3 className="profile-section-title">Coding Platform</h3>
                {!profile.codingUsername && (
                  <button
                    className="btn btn-primary btn-sm"
                    onClick={() => setShowModal(true)}
                  >
                    <Plus size={14} />
                    Link LeetCode
                  </button>
                )}
              </div>
              <div className="profile-fields">
                <ProfileField
                  icon={Code2}
                  label="LeetCode Username"
                  value={profile.codingUsername || "Not linked"}
                />
                <ProfileField
                  icon={profile.accountVerified ? CheckCircle2 : Clock}
                  label="Verification"
                  value={
                    <span
                      className={`badge ${
                        profile.accountVerified ? "badge-success" : "badge-warning"
                      }`}
                    >
                      {profile.accountVerified ? "Verified" : "Pending"}
                    </span>
                  }
                />
                {profile.profileUrl && (
                  <ProfileField
                    icon={ExternalLink}
                    label="Profile URL"
                    value={
                      <a
                        href={profile.profileUrl}
                        target="_blank"
                        rel="noopener noreferrer"
                        className="profile-link"
                      >
                        {profile.profileUrl}
                      </a>
                    }
                  />
                )}
                <ProfileField
                  icon={Clock}
                  label="Last Synced"
                  value={
                    profile.lastSyncedAt
                      ? new Date(profile.lastSyncedAt).toLocaleString()
                      : "Never synced"
                  }
                />
              </div>
            </div>

            <ResumeUpload
              view="controls"
              previewOpen={isPreviewOpen}
              onTogglePreview={() => setIsPreviewOpen((prev) => !prev)}
            />
          </div>
        </div>

        <div className="profile-aside">
          <ResumeUpload
            view="preview"
            onClosePreview={() => setIsPreviewOpen(false)}
          />
        </div>
      </div>

      {/* Link Account Modal */}
      {showModal && (
        <div className="modal-overlay" onClick={() => setShowModal(false)}>
          <div className="modal" onClick={(e) => e.stopPropagation()}>
            <div className="modal">
              <div className="modal-header">
                <h2>Link LeetCode Account</h2>
                <button
                  className="btn btn-ghost btn-sm"
                  onClick={() => setShowModal(false)}
                >
                  <X size={18} />
                </button>
              </div>
              <form onSubmit={handleLinkAccount}>
                <div className="modal-body">
                  <p
                    style={{
                      marginBottom: "var(--space-4)",
                      color: "var(--color-text-secondary)",
                      fontSize: "var(--font-size-sm)",
                    }}
                  >
                    Enter your LeetCode username to link your account. We will
                    verify the account and start tracking your progress.
                  </p>
                  <div className="form-group">
                    <label className="form-label">LeetCode Username</label>
                    <input
                      type="text"
                      className="form-input"
                      placeholder="e.g. kowshi587"
                      value={username}
                      onChange={(e) => setUsername(e.target.value)}
                      autoFocus
                    />
                    {error && <span className="form-error">{error}</span>}
                  </div>
                </div>
                <div className="modal-footer">
                  <button
                    type="button"
                    className="btn btn-ghost"
                    onClick={() => setShowModal(false)}
                    disabled={submitting}
                  >
                    Cancel
                  </button>
                  <button
                    type="submit"
                    className="btn btn-primary"
                    disabled={submitting}
                  >
                    {submitting ? (
                      <>
                        <div
                          className="spinner"
                          style={{
                            width: "16px",
                            height: "16px",
                            borderTopColor: "var(--color-on-primary)",
                          }}
                        />
                        Verifying...
                      </>
                    ) : (
                      "Link Account"
                    )}
                  </button>
                </div>
              </form>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}

function ProfileField({ icon: Icon, label, value }) {
  return (
    <div className="profile-field">
      <div className="profile-field-icon">
        <Icon size={18} />
      </div>
      <div className="profile-field-content">
        <span className="profile-field-label">{label}</span>
        <span className="profile-field-value">{value}</span>
      </div>
    </div>
  );
}

function ordinal(n) {
  const s = ["th", "st", "nd", "rd"];
  const v = n % 100;
  return s[(v - 20) % 10] || s[v] || s[0];
}

function ModernSelect({ value, onChange, options, size = "md", minWidth }) {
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

  const selected = options.find((option) => String(option.value) === String(value)) || options[0];

  return (
    <div
      className={`modern-select ${size === "sm" ? "sm" : ""} ${open ? "open" : ""}`}
      ref={rootRef}
      style={minWidth ? { minWidth: `${minWidth}px` } : undefined}
    >
      <button
        type="button"
        className="modern-select-trigger"
        onClick={() => setOpen((prev) => !prev)}
      >
        <span className="modern-select-value">{selected?.label || "Select"}</span>
        <ChevronDown size={16} className="modern-select-chevron" />
      </button>

      <div className="modern-select-menu" role="listbox">
        {options.map((option) => {
          const isActive = String(option.value) === String(value);
          return (
            <button
              key={String(option.value)}
              type="button"
              className={`modern-select-option ${isActive ? "active" : ""}`}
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
