import { useState, useEffect, useMemo } from "react";
import { useNavigate, useSearchParams, Link } from "react-router-dom";
import { GraduationCap, ArrowRight, AlertCircle, Github } from "lucide-react";
import { GoogleLogin } from "@react-oauth/google";
import { useAuth } from "../context/AuthContext";
import { registerStudent, verifyGoogleToken } from "../api/auth";
import { getDepartmentOptions, loadDepartmentCatalog, normalizeDepartmentCode } from "../utils/departments";
import "../pages/Login.css"; // Reuse Login styles

const ROLL_DEPARTMENT_HINTS = {
  euit: "IT",
  eucs: "CSE",
  euec: "ECE",
  euee: "EEE",
  eume: "ME",
  eumt: "ME",
  eucb: "CSE",
  euai: "CSE",
};

export default function Register() {
  const navigate = useNavigate();
  const [searchParams] = useSearchParams();
  const { login } = useAuth();

  const [error, setError] = useState(searchParams.get("error") || "");
  const [loading, setLoading] = useState(false);

  const [step, setStep] = useState(1);
  const [githubCode, setGithubCode] = useState("");
  const [googleToken, setGoogleToken] = useState("");
  const [departmentCatalog, setDepartmentCatalog] = useState({
    departments: [],
    byCode: new Map(),
    byLookupKey: new Map(),
  });

  const departmentOptions = useMemo(
    () => getDepartmentOptions(departmentCatalog, "Select department"),
    [departmentCatalog]
  );

  const parseRollNo = (rollNo, catalog) => {
    if (!rollNo) return {};
    const lower = rollNo.toLowerCase();

    // Example: 727723euit108
    // 23 represents batch starting 2023 -> graduation 2027
    const yearMatch = lower.match(/\d{4}(\d{2})/); // If starts with 727723...
    // Or if it's 23EUIT108
    const yearMatchAlt = lower.match(/^(\d{2})/);

    let gradYear = "";
    let batchYear = "";
    if (yearMatch) batchYear = yearMatch[1];
    else if (yearMatchAlt) batchYear = yearMatchAlt[1];

    let batchStartYear = null;
    if (batchYear) {
      batchStartYear = 2000 + parseInt(batchYear, 10);
      gradYear = batchStartYear + 4;
    }

    let dept = "";
    for (const [hint, code] of Object.entries(ROLL_DEPARTMENT_HINTS)) {
      if (lower.includes(hint)) {
        dept = normalizeDepartmentCode(code, catalog) || code;
        break;
      }
    }

    if (!dept) {
      const matched = catalog?.departments?.find((department) =>
        lower.includes(String(department.code).toLowerCase())
      );
      dept = matched?.code || "";
    }

    function getYearDiff(d1, d2) {
      let years = d2.getFullYear() - d1.getFullYear();

      if (
        d2.getMonth() < d1.getMonth() ||
        (d2.getMonth() === d1.getMonth() && d2.getDate() < d1.getDate())
      ) {
        years--;
      }

      return years;
    }

    const yearOfStudy =
      batchStartYear !== null
        ? getYearDiff(new Date(batchStartYear, 5, 1), new Date()) + 1
        : "";

    return {
      yearOfStudy,
      graduationYear: gradYear,
      department: dept,
    };
  };

  const [formData, setFormData] = useState({
    fullName: "",
    phone: "",
    collegeRollNo: "",
    department: "",
    yearOfStudy: "",
    graduationYear: "",
    cgpa: "8.0",
  });

  const githubClientId = import.meta.env.VITE_GITHUB_CLIENT_ID || 'Ov23li7BykP39q8BY0gC';
  const base = import.meta.env.BASE_URL.endsWith('/') ? import.meta.env.BASE_URL : import.meta.env.BASE_URL + '/';
  const redirectUri = `${window.location.origin}${base}auth/callback`;
  const GITHUB_AUTH_URL = `https://github.com/login/oauth/authorize?client_id=${githubClientId}&scope=read:user,user:email&redirect_uri=${encodeURIComponent(redirectUri)}&state=register`;

  useEffect(() => {
    const code = searchParams.get("code");
    console.log(`Code: ${code}`);
    if (code) {
      setGithubCode(code);
      setStep(2);
      // Clean up URL
      const cleanPath = window.location.pathname + window.location.hash.split("?")[0];
      window.history.replaceState({}, document.title, cleanPath);
    }
  }, [searchParams]);

  useEffect(() => {
    let isMounted = true;

    async function fetchDepartmentCatalog() {
      try {
        const catalog = await loadDepartmentCatalog();
        if (!isMounted) return;
        setDepartmentCatalog(catalog);
      } catch (err) {
        console.error(err);
        if (!isMounted) return;
        setError("Failed to load departments. Please refresh and try again.");
      }
    }

    fetchDepartmentCatalog();
    return () => {
      isMounted = false;
    };
  }, []);

  const handleGithubLogin = () => {
    setError("");
    window.location.href = GITHUB_AUTH_URL;
  };

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData((prev) => ({ ...prev, [name]: value }));
  };

  const handleRegister = async (e) => {
    e.preventDefault();
    if (!githubCode || !googleToken) {
      setError("Missing authentication tokens");
      return;
    }
    setLoading(true);
    setError("");
    try {
      const base = import.meta.env.BASE_URL.endsWith('/') ? import.meta.env.BASE_URL : import.meta.env.BASE_URL + '/';
      const currentRedirectUri = `${window.location.origin}${base}auth/callback`;
      const { data } = await registerStudent({
        githubCode,
        googleToken,
        redirectUri: currentRedirectUri,
        ...formData,
      });
      login(data.token, data.student);
      navigate("/", { replace: true });
    } catch (err) {
      setError(err.response?.data?.message || "Registration failed");
      setLoading(false);
    }
  };

  // For Google Login, since we need ID token and useGoogleLogin hook gives access_token for implicit flow,
  // we can use standard implicit flow but ask for id_token, OR we just use the GoogleLogin component.
  // Let's use useGoogleOAuth code flow or change to use pure GoogleLogin component inline.

  return (
    <div className="login-page">
      <div className="login-bg">
        <div className="login-bg-shape login-bg-shape--1" />
        <div className="login-bg-shape login-bg-shape--2" />
        <div className="login-bg-shape login-bg-shape--3" />
      </div>

      <div className="login-container" style={{ maxWidth: "900px" }}>
        <div className="login-info" style={{ flex: 1 }}>
          <div className="login-info-content">
            <div className="login-brand">
              <div className="login-brand-icon">
                <GraduationCap size={28} />
              </div>
              <h1>ITP System</h1>
            </div>
            <h2>Student Registration</h2>
            <p>
              Link your GitHub and College accounts to track your progress and
              apply to companies.
            </p>
          </div>
        </div>

        <div className="login-form-panel" style={{ flex: 1.5 }}>
          <div className="login-form" style={{ maxWidth: "100%" }}>
            <div className="login-form-header">
              <h2>Register</h2>
              <p>Step {step} of 3</p>
            </div>

            {error && (
              <div
                className="alert alert-danger"
                style={{ marginBottom: "1rem" }}
              >
                <AlertCircle size={20} className="alert-icon" />
                <span>{error}</span>
              </div>
            )}

            {step === 1 && (
              <div className="login-github-container">
                <button
                  type="button"
                  className="btn btn-primary btn-lg login-github"
                  onClick={handleGithubLogin}
                >
                  <Github size={20} />
                  Connect GitHub Account
                  <ArrowRight size={18} />
                </button>
                <p className="login-help-text mt-3 text-center">
                  Already have an account? <Link to="/login">Login here</Link>
                </p>
              </div>
            )}

            {step === 2 && (
              <div
                className="login-github-container"
                style={{
                  display: "flex",
                  flexDirection: "column",
                  alignItems: "center",
                }}
              >
                <p
                  style={{
                    marginBottom: "1.5rem",
                    color: "var(--color-text-secondary)",
                    textAlign: "center",
                  }}
                >
                  GitHub connected successfully! Now, please sign in with your
                  college Google account (@skcet.ac.in).
                </p>
                <GoogleLogin
                  onSuccess={async (credentialResponse) => {
                    const token = credentialResponse.credential;
                    setGoogleToken(token);
                    setLoading(true);
                    try {
                      const res = await verifyGoogleToken(token);
                      console.log("Extracted Google Info:", res.data);

                      const { name, rollNo } = res.data;
                      const parsed = parseRollNo(rollNo, departmentCatalog);

                      // Auto-fill form data
                      setFormData((prev) => ({
                        ...prev,
                        fullName: name || prev.fullName,
                        collegeRollNo: rollNo || prev.collegeRollNo,
                        department: parsed.department || prev.department,
                        graduationYear:
                          parsed.graduationYear || prev.graduationYear,
                        cgpa: "8.0",
                        yearOfStudy: parsed.yearOfStudy || prev.yearOfStudy,
                      }));

                      setStep(3);
                    } catch (err) {
                      const msg =
                        err.response?.data?.message ||
                        "Google Verification Failed";
                      console.error("Google verify error:", msg);
                      setError(msg);
                    } finally {
                      setLoading(false);
                    }
                  }}
                  onError={() => {
                    setError("Google Login Failed");
                  }}
                  useOneTap={false}
                />
              </div>
            )}

            {step === 3 && (
              <form
                onSubmit={handleRegister}
                style={{ display: "grid", gap: "1rem" }}
              >
                <div className="form-group">
                  <label>Full Name</label>
                  <input
                    className="form-control"
                    name="fullName"
                    value={formData.fullName}
                    onChange={handleChange}
                    required
                  />
                </div>
                <div
                  className="form-group"
                  style={{
                    display: "grid",
                    gridTemplateColumns: "1fr 1fr",
                    gap: "1rem",
                  }}
                >
                  <div>
                    <label>Phone Number</label>
                    <input
                      className="form-control"
                      name="phone"
                      value={formData.phone}
                      onChange={handleChange}
                    />
                  </div>
                  <div>
                    <label>Roll Number</label>
                    <input
                      className="form-control"
                      name="collegeRollNo"
                      value={formData.collegeRollNo}
                      readOnly
                      title="Auto-extracted from your college email"
                    />
                  </div>
                </div>
                <div
                  className="form-group"
                  style={{
                    display: "grid",
                    gridTemplateColumns: "1fr 1fr",
                    gap: "1rem",
                  }}
                >
                  <div>
                    <label>Department</label>
                    <select
                      className="form-control"
                      name="department"
                      value={formData.department}
                      onChange={handleChange}
                      required
                    >
                      {departmentOptions.map((option) => (
                        <option key={option.value || "empty"} value={option.value}>
                          {option.label}
                        </option>
                      ))}
                    </select>
                  </div>
                  <div>
                    <label>Year of Study</label>
                    <input
                      type="number"
                      className="form-control"
                      name="yearOfStudy"
                      value={formData.yearOfStudy}
                      onChange={handleChange}
                      required
                    />
                  </div>
                </div>
                <div
                  className="form-group"
                  style={{
                    display: "grid",
                    gridTemplateColumns: "1fr 1fr",
                    gap: "1rem",
                  }}
                >
                  <div>
                    <label>Graduation Year</label>
                    <input
                      type="number"
                      className="form-control"
                      name="graduationYear"
                      value={formData.graduationYear}
                      onChange={handleChange}
                      required
                    />
                  </div>
                  <div
                    style={{
                      visibility: "hidden",
                      height: 0,
                      overflow: "hidden",
                    }}
                  >
                    <label>CGPA</label>
                    <input
                      type="number"
                      step="0.01"
                      className="form-control"
                      name="cgpa"
                      value={formData.cgpa}
                      onChange={handleChange}
                      required
                    />
                  </div>
                </div>
                <button
                  type="submit"
                  className="btn btn-primary"
                  disabled={loading}
                  style={{ marginTop: "1rem" }}
                >
                  {loading ? (
                    <span className="spinner" />
                  ) : (
                    "Complete Registration"
                  )}
                </button>
              </form>
            )}
          </div>
        </div>
      </div>
    </div>
  );
}
