import { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import {
  Activity,
  Target,
  Briefcase,
  Wrench,
  Code2,
  TrendingUp,
  ArrowRight,
  Flame,
  GraduationCap,
  RefreshCw,
} from 'lucide-react';
import {
  getProfile,
  getLatestReadiness,
  getReadinessBreakdown,
  getLeetCodeStatus,
  getProgress,
  getApplications,
  getSkills,
  getMyAcademics,
} from '../api/student';
import { useAuth } from '../context/AuthContext';
import {
  ResponsiveContainer,
  AreaChart,
  Area,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
} from 'recharts';
import { getReadinessHistory } from '../api/student';
import './Dashboard.css';

export default function Dashboard() {
  const { student } = useAuth();
  const [loading, setLoading] = useState(true);
  const [data, setData] = useState({});

  useEffect(() => {
    fetchAll();
  }, []);

  async function fetchAll() {
    setLoading(true);
    try {
      const [
        profileRes,
        readinessRes,
        breakdownRes,
        leetcodeRes,
        progressRes,
        appsRes,
        skillsRes,
        historyRes,
        academicsRes,
      ] = await Promise.allSettled([
        getProfile(),
        getLatestReadiness(),
        getReadinessBreakdown(),
        getLeetCodeStatus(),
        getProgress(0, 7),
        getApplications(0, 100),
        getSkills(),
        getReadinessHistory(),
        getMyAcademics(),
      ]);

      setData({
        profile: profileRes.status === 'fulfilled' ? profileRes.value.data : null,
        readiness: readinessRes.status === 'fulfilled' ? readinessRes.value.data : null,
        breakdown: breakdownRes.status === 'fulfilled' ? breakdownRes.value.data : null,
        leetcode: leetcodeRes.status === 'fulfilled' ? leetcodeRes.value.data : null,
        progress: progressRes.status === 'fulfilled' ? progressRes.value.data : null,
        applications: appsRes.status === 'fulfilled' ? appsRes.value.data : null,
        skills: skillsRes.status === 'fulfilled' ? skillsRes.value.data : [],
        history: historyRes.status === 'fulfilled' ? historyRes.value.data : [],
        academics: academicsRes.status === 'fulfilled' ? academicsRes.value.data : null,
      });
    } catch (err) {
      console.error(err);
    } finally {
      setLoading(false);
    }
  }

  if (loading) {
    return (
      <div className="loading-container">
        <div className="spinner spinner-lg" />
        <span>Loading your dashboard…</span>
      </div>
    );
  }

  const { profile, readiness, breakdown, leetcode, progress, applications, skills, history, academics } = data;

  const latestProgress = progress?.content?.[0];
  const totalSolved =
    (latestProgress?.easySolvedTotal || 0) +
    (latestProgress?.mediumSolvedTotal || 0) +
    (latestProgress?.hardSolvedTotal || 0);

  const appCount = applications?.totalElements || 0;
  const skillCount = Array.isArray(skills) ? skills.length : 0;

  const historyData = (Array.isArray(history) ? history : [])
    .slice()
    .sort((a, b) => a.date?.localeCompare(b.date))
    .map((h) => ({
      date: h.date?.slice(5),
      score: parseFloat(h.totalScore) || 0,
    }));

  return (
    <div className="dashboard">
      {/* Greeting */}
      <div className="dash-greeting">
        <div>
          <h1>
            Good {getGreeting()}, {student?.fullName?.split(' ')[0] || 'Student'}
          </h1>
          <p>Here's your placement readiness summary</p>
        </div>
        <Link to="/readiness" className="btn btn-primary">
          <Target size={16} />
          View Readiness
          <ArrowRight size={16} />
        </Link>
      </div>

      {/* Stats row */}
      <div className="stat-grid">
        <div className="stat-card">
          <div className="stat-icon teal">
            <Target size={22} />
          </div>
          <div className="stat-content">
            <div className="stat-label">Readiness Score</div>
            <div className="stat-value">
              {readiness ? parseFloat(readiness.totalScore).toFixed(1) : '—'}
            </div>
            <div className="stat-sub">out of 100</div>
          </div>
        </div>

        <div className="stat-card">
          <div className="stat-icon blue">
            <Code2 size={22} />
          </div>
          <div className="stat-content">
            <div className="stat-label">Problems Solved</div>
            <div className="stat-value">{totalSolved || '—'}</div>
            <div className="stat-sub">LeetCode total</div>
          </div>
        </div>

        <div className="stat-card">
          <div className="stat-icon orange">
            <Flame size={22} />
          </div>
          <div className="stat-content">
            <div className="stat-label">Current Streak</div>
            <div className="stat-value">{latestProgress?.currentStreak ?? '—'}</div>
            <div className="stat-sub">consecutive days</div>
          </div>
        </div>

        <div className="stat-card">
          <div className="stat-icon green">
            <Briefcase size={22} />
          </div>
          <div className="stat-content">
            <div className="stat-label">Applications</div>
            <div className="stat-value">{appCount}</div>
            <div className="stat-sub">companies applied</div>
          </div>
        </div>

        <div className="stat-card">
          <div className="stat-icon teal">
            <GraduationCap size={22} />
          </div>
          <div className="stat-content">
            <div className="stat-label">Academic Score</div>
            <div className="stat-value">{academics ? parseFloat(academics.overallAcademicScore || 0).toFixed(1) : '—'}</div>
            <div className="stat-sub">overall published</div>
          </div>
        </div>
      </div>

      {/* Middle Section */}
      <div className="dash-grid-2">
        {/* Readiness Breakdown */}
        <div className="card">
          <div className="card-header-row">
            <h3>Readiness Breakdown</h3>
            <Link to="/readiness" className="btn btn-ghost btn-sm">
              Details <ArrowRight size={14} />
            </Link>
          </div>
          {breakdown ? (
            <div className="dash-breakdown">
              <BreakdownBar
                label="DSA"
                value={parseFloat(breakdown.dsaScore)}
                max={40}
                color="var(--color-primary)"
              />
              <BreakdownBar
                label="Consistency"
                value={parseFloat(breakdown.consistencyScore)}
                max={25}
                color="var(--color-accent)"
              />
              <BreakdownBar
                label="Academic"
                value={parseFloat(breakdown.academicScore)}
                max={20}
                color="var(--color-success)"
              />
              <BreakdownBar
                label="Skills"
                value={parseFloat(breakdown.skillScore)}
                max={15}
                color="var(--color-skill)"
              />
            </div>
          ) : (
            <p className="text-muted">No readiness data. Compute your score first.</p>
          )}
        </div>

        {/* Readiness Trend */}
        <div className="card">
          <div className="card-header-row">
            <h3>Score Trend</h3>
            <Link to="/readiness" className="btn btn-ghost btn-sm">
              History <ArrowRight size={14} />
            </Link>
          </div>
          {historyData.length > 1 ? (
            <div className="dash-chart">
              <ResponsiveContainer width="100%" height={200}>
                <AreaChart data={historyData}>
                  <defs>
                    <linearGradient id="scoreGrad" x1="0" y1="0" x2="0" y2="1">
                      <stop offset="0%" stopColor="var(--color-accent)" stopOpacity={0.3} />
                      <stop offset="100%" stopColor="var(--color-accent)" stopOpacity={0.02} />
                    </linearGradient>
                  </defs>
                  <CartesianGrid strokeDasharray="3 3" stroke="var(--color-chart-grid)" />
                  <XAxis
                    dataKey="date"
                    tick={{ fontSize: 11, fill: 'var(--color-chart-tick)' }}
                    axisLine={false}
                    tickLine={false}
                  />
                  <YAxis
                    domain={[0, 100]}
                    tick={{ fontSize: 11, fill: 'var(--color-chart-tick)' }}
                    axisLine={false}
                    tickLine={false}
                  />
                  <Tooltip
                    contentStyle={{
                      background: 'var(--color-chart-tooltip-bg)',
                      border: '1px solid var(--color-chart-tooltip-border)',
                      color: 'var(--color-text)',
                      borderRadius: 8,
                      fontSize: 13,
                    }}
                  />
                  <Area
                    type="monotone"
                    dataKey="score"
                    stroke="var(--color-accent)"
                    strokeWidth={2.5}
                    fill="url(#scoreGrad)"
                  />
                </AreaChart>
              </ResponsiveContainer>
            </div>
          ) : (
            <p className="text-muted">Not enough history data yet.</p>
          )}
        </div>
      </div>

      {/* Bottom Section */}
      <div className="dash-grid-2">
        {/* LeetCode Status */}
        <div className="card">
          <div className="card-header-row">
            <h3>LeetCode Status</h3>
            <Link to="/progress" className="btn btn-ghost btn-sm">
              Progress <ArrowRight size={14} />
            </Link>
          </div>
          <div className="dash-leetcode">
            <div className="dash-lc-row">
              <span className="dash-lc-label">Username</span>
              <span className="dash-lc-value">{leetcode?.username || '—'}</span>
            </div>
            <div className="dash-lc-row">
              <span className="dash-lc-label">Verified</span>
              <span className={`badge ${leetcode?.isVerified ? 'badge-success' : 'badge-warning'}`}>
                {leetcode?.isVerified ? 'Verified' : 'Pending'}
              </span>
            </div>
            <div className="dash-lc-row">
              <span className="dash-lc-label">Last Sync</span>
              <span className="dash-lc-value">
                {leetcode?.lastSyncAt
                  ? new Date(leetcode.lastSyncAt).toLocaleString()
                  : 'Never'}
              </span>
            </div>
            <div className="dash-lc-row">
              <span className="dash-lc-label">Contest Rating</span>
              <span className="dash-lc-value">{latestProgress?.contestRating ?? '—'}</span>
            </div>
          </div>
        </div>

        {/* Quick Links / Skills Summary */}
        <div className="card">
          <div className="card-header-row">
            <h3>Skills ({skillCount})</h3>
            <Link to="/skills" className="btn btn-ghost btn-sm">
              Manage <ArrowRight size={14} />
            </Link>
          </div>
          {Array.isArray(skills) && skills.length > 0 ? (
            <div className="dash-skills-list">
              {skills.slice(0, 6).map((s) => (
                <div key={s.skillId} className="dash-skill-chip">
                  <span>{s.skillName}</span>
                  <span className={`badge badge-sm ${s.isVerified ? 'badge-success' : 'badge-neutral'}`}>
                    {s.isVerified ? 'Verified' : `Lvl ${s.proficiencyLevel}`}
                  </span>
                </div>
              ))}
              {skills.length > 6 && (
                <div className="dash-skill-more">+{skills.length - 6} more</div>
              )}
            </div>
          ) : (
            <p className="text-muted">No skills added yet.</p>
          )}
        </div>
      </div>
    </div>
  );
}

/* ─── Helpers ────────────────── */
function getGreeting() {
  const h = new Date().getHours();
  if (h < 12) return 'morning';
  if (h < 17) return 'afternoon';
  return 'evening';
}

function BreakdownBar({ label, value, max, color }) {
  const pct = max > 0 ? Math.min((value / max) * 100, 100) : 0;
  return (
    <div className="breakdown-bar">
      <div className="breakdown-bar-header">
        <span className="breakdown-bar-label">{label}</span>
        <span className="breakdown-bar-value">
          {value.toFixed(1)} / {max}
        </span>
      </div>
      <div className="breakdown-bar-track">
        <div
          className="breakdown-bar-fill"
          style={{ width: `${pct}%`, background: color }}
        />
      </div>
    </div>
  );
}
