import { useState, useEffect } from 'react';
import {
  Gauge,
  RefreshCw,
  TrendingUp,
  TrendingDown,
  Brain,
  Flame,
  GraduationCap,
  Wrench,
  Info,
  CheckCircle,
  AlertTriangle,
  Lightbulb,
} from 'lucide-react';
import {
  ResponsiveContainer,
  AreaChart,
  Area,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
  Legend,
  RadarChart,
  Radar,
  PolarGrid,
  PolarAngleAxis,
  PolarRadiusAxis,
} from 'recharts';
import {
  getLatestReadiness,
  getReadinessBreakdown,
  getReadinessHistory,
  computeReadiness,
} from '../api/student';
import './Readiness.css';

/* ─── Helpers ────────────────── */

function getStatus(score) {
  if (score >= 80) return { label: 'Placement Ready', cls: 'badge-success' };
  if (score >= 60) return { label: 'Good', cls: 'badge-primary' };
  if (score >= 40) return { label: 'Improving', cls: 'badge-warning' };
  return { label: 'Needs Work', cls: 'badge-danger' };
}

function timeAgo(isoString) {
  if (!isoString) return null;
  const diff = Date.now() - new Date(isoString).getTime();
  const mins = Math.floor(diff / 60000);
  if (mins < 1) return 'just now';
  if (mins < 60) return `${mins}m ago`;
  const hrs = Math.floor(mins / 60);
  if (hrs < 24) return `${hrs}h ago`;
  const days = Math.floor(hrs / 24);
  return `${days}d ago`;
}

function buildRecommendations(breakdown) {
  if (!breakdown) return [];
  const tips = [];
  const inp = breakdown.skillInputs || {};
  const verified = parseInt(inp.verified_skill_count ?? 0, 10);
  const total = parseInt(inp.total_skills ?? 0, 10);
  const cats = parseInt(inp.unique_categories ?? 0, 10);
  const dsa = parseFloat(breakdown.dsaScore ?? 0);
  const cons = parseFloat(breakdown.consistencyScore ?? 0);
  const skill = parseFloat(breakdown.skillScore ?? 0);
  const academic = parseFloat(breakdown.academicScore ?? 0);
  const cgpa = parseFloat(breakdown.academicInputs?.cgpa ?? 0);

  if (total < 5)
    tips.push({ icon: Wrench, text: 'Add at least 5 skills to your profile to improve your Skill score.' });
  else if (verified === 0)
    tips.push({ icon: CheckCircle, text: 'Get at least one skill verified (certificate or mentor sign-off) to boost your Skill score.' });
  else if (cats < 3)
    tips.push({ icon: Wrench, text: 'Add skills across more categories — aim for at least 3 distinct areas (e.g., Backend, Databases, DevOps).' });

  if (cons < 10)
    tips.push({ icon: Flame, text: 'Build a coding streak — even 15 minutes of practice daily raises your Consistency score fast.' });

  if (dsa < 20)
    tips.push({ icon: Brain, text: 'Solve more LeetCode problems, focusing on Medium difficulty to push your DSA score above 20.' });
  else if (dsa >= 20 && skill < 7)
    tips.push({ icon: Lightbulb, text: 'Your DSA is strong — focus on filling skill gaps to balance your overall score.' });

  if (academic < 12)
    tips.push({ icon: GraduationCap, text: `Academic signal is currently low (CGPA ${cgpa.toFixed(2)}). Improve semester performance to unlock up to 20 readiness points.` });

  return tips.slice(0, 4);
}

/* ─── Main Component ────────────────── */

export default function Readiness() {
  const [loading, setLoading] = useState(true);
  const [computing, setComputing] = useState(false);
  const [msg, setMsg] = useState(null);
  const [latest, setLatest] = useState(null);
  const [breakdown, setBreakdown] = useState(null);
  const [history, setHistory] = useState([]);

  useEffect(() => { fetchAll(); }, []);

  async function fetchAll() {
    setLoading(true);
    try {
      const [latRes, bdRes, hisRes] = await Promise.allSettled([
        getLatestReadiness(),
        getReadinessBreakdown(),
        getReadinessHistory(),
      ]);
      if (latRes.status === 'fulfilled') setLatest(latRes.value.data);
      if (bdRes.status === 'fulfilled') setBreakdown(bdRes.value.data);
      if (hisRes.status === 'fulfilled') setHistory(hisRes.value.data || []);
    } catch (err) {
      console.error(err);
    } finally {
      setLoading(false);
    }
  }

  const handleCompute = async () => {
    setComputing(true);
    setMsg(null);
    try {
      await computeReadiness();
      setMsg({ type: 'success', text: 'Readiness score recomputed successfully!' });
      fetchAll();
    } catch (err) {
      setMsg({ type: 'danger', text: err.response?.data?.message || 'Failed to compute readiness score.' });
    } finally {
      setComputing(false);
    }
  };

  if (loading) {
    return (
      <div className="loading-container">
        <div className="spinner spinner-lg" />
        <span>Loading readiness data…</span>
      </div>
    );
  }

  const score = latest ? parseFloat(latest.totalScore) : 0;
  const status = getStatus(score);

  // Delta from second-most-recent history entry
  const sortedHistory = [...history].sort((a, b) => (a.date ?? '').localeCompare(b.date ?? ''));
  let delta = null;
  if (sortedHistory.length >= 2) {
    const prev = parseFloat(sortedHistory[sortedHistory.length - 2].totalScore) || 0;
    delta = score - prev;
  }

  const scoreColor = score >= 80
    ? 'var(--color-success)'
    : score >= 60
      ? 'var(--color-primary)'
      : score >= 40
        ? 'var(--color-warning)'
        : 'var(--color-danger)';

  const circumference = 2 * Math.PI * 54; // r=54
  const dash = (score / 100) * circumference;

  // Radar data (normalize each component to 0–100)
  const radarData = breakdown ? [
    { metric: 'DSA',         value: normalize(parseFloat(breakdown.dsaScore), 40) },
    { metric: 'Consistency', value: normalize(parseFloat(breakdown.consistencyScore), 25) },
    { metric: 'Academic',    value: normalize(parseFloat(breakdown.academicScore), 20) },
    { metric: 'Skills',      value: normalize(parseFloat(breakdown.skillScore), 15) },
  ] : [];

  // History chart data
  const historyData = sortedHistory.map((h) => ({
    date:        h.date?.slice(5) ?? '',
    Total:       parseFloat(h.totalScore) || 0,
    DSA:         parseFloat(h.dsaScore) || 0,
    Consistency: parseFloat(h.consistencyScore) || 0,
  }));

  const recs = buildRecommendations(breakdown);

  return (
    <div className="readiness-page">
      {/* ── Header ── */}
      <div className="page-header readiness-page-header">
        <div>
          <h1>Readiness Score</h1>
          <p>Your placement readiness at a glance</p>
        </div>
        <button className="btn btn-accent" onClick={handleCompute} disabled={computing}>
          <RefreshCw size={16} className={computing ? 'spin-icon' : ''} />
          {computing ? 'Computing…' : 'Recompute'}
        </button>
      </div>

      {msg && <div className={`alert alert-${msg.type}`}>{msg.text}</div>}

      {/* ── Row 1: Hero ── */}
      <div className="card readiness-hero">
        {/* Score ring */}
        <div className="readiness-hero-ring">
          <svg width="130" height="130" viewBox="0 0 130 130">
            <circle cx="65" cy="65" r="54" fill="none" stroke="var(--color-surface-alt)" strokeWidth="11" />
            <circle
              cx="65" cy="65" r="54"
              fill="none"
              stroke={scoreColor}
              strokeWidth="11"
              strokeLinecap="round"
              strokeDasharray={`${dash} ${circumference}`}
              transform="rotate(-90 65 65)"
            />
          </svg>
          <div className="readiness-hero-ring-value">
            <span className="readiness-hero-number" style={{ color: scoreColor }}>{score.toFixed(1)}</span>
            <span className="readiness-hero-denom">/ 100</span>
          </div>
        </div>

        {/* Status + meta */}
        <div className="readiness-hero-meta">
          <div className="readiness-hero-status">
            <span className={`badge ${status.cls} readiness-status-badge`}>{status.label}</span>
            {delta !== null && (
              <span className={`readiness-delta ${delta >= 0 ? 'delta-up' : 'delta-down'}`}>
                {delta >= 0 ? <TrendingUp size={14} /> : <TrendingDown size={14} />}
                {delta >= 0 ? '+' : ''}{delta.toFixed(1)} since last compute
              </span>
            )}
          </div>
          {latest && (
            <p className="readiness-hero-updated">
              Last computed {timeAgo(latest.computedAt)} &nbsp;·&nbsp; {latest.scoreFormulaVersion}
            </p>
          )}
          {!latest && (
            <p className="readiness-hero-updated">No score yet — hit Recompute to generate your first score.</p>
          )}
        </div>
      </div>

      {/* ── Row 2: Recommendations ── */}
      {recs.length > 0 && (
        <div className="card readiness-recs">
          <div className="readiness-recs-header">
            <Lightbulb size={17} />
            <h3>How to Improve</h3>
          </div>
          <ul className="readiness-recs-list">
            {recs.map((r, i) => (
              <li key={i} className="readiness-rec-item">
                <r.icon size={15} className="readiness-rec-icon" />
                <span>{r.text}</span>
              </li>
            ))}
          </ul>
        </div>
      )}

      {/* ── Row 3: Breakdown cards ── */}
      <div className="readiness-breakdown-grid">
        <DsaCard data={breakdown} />
        <ConsistencyCard data={breakdown} />
        <SkillsCard data={breakdown} />
        <AcademicCard data={breakdown} />
      </div>

      {/* ── Row 4: Charts ── */}
      <div className="readiness-charts">
        {historyData.length > 1 && (
          <div className="card readiness-chart-card readiness-chart-wide">
            <h3 className="card-title">Score History</h3>
            <ResponsiveContainer width="100%" height={260}>
              <AreaChart data={historyData}>
                <defs>
                  <linearGradient id="totalGrad" x1="0" y1="0" x2="0" y2="1">
                    <stop offset="0%" stopColor="var(--color-accent)" stopOpacity={0.25} />
                    <stop offset="100%" stopColor="var(--color-accent)" stopOpacity={0.02} />
                  </linearGradient>
                </defs>
                <CartesianGrid strokeDasharray="3 3" stroke="var(--color-chart-grid)" />
                <XAxis dataKey="date" tick={{ fontSize: 11, fill: 'var(--color-chart-tick)' }} axisLine={false} tickLine={false} />
                <YAxis domain={[0, 100]} tick={{ fontSize: 11, fill: 'var(--color-chart-tick)' }} axisLine={false} tickLine={false} />
                <Tooltip contentStyle={{ background: 'var(--color-chart-tooltip-bg)', border: '1px solid var(--color-chart-tooltip-border)', color: 'var(--color-text)', borderRadius: 8, fontSize: 13 }} />
                <Legend wrapperStyle={{ fontSize: 12 }} />
                <Area type="monotone" dataKey="Total"       stroke="var(--color-accent)"   strokeWidth={2.5} fill="url(#totalGrad)" />
                <Area type="monotone" dataKey="DSA"         stroke="var(--color-primary)"  strokeWidth={1.5} fill="none" strokeDasharray="4 3" />
                <Area type="monotone" dataKey="Consistency" stroke="var(--color-warning)"  strokeWidth={1.5} fill="none" strokeDasharray="4 3" />
              </AreaChart>
            </ResponsiveContainer>
          </div>
        )}

        {radarData.length > 0 && (
          <div className="card readiness-chart-card">
            <h3 className="card-title">Score Distribution</h3>
            <ResponsiveContainer width="100%" height={260}>
              <RadarChart data={radarData} cx="50%" cy="50%" outerRadius="70%">
                <PolarGrid stroke="var(--color-chart-grid)" />
                <PolarAngleAxis dataKey="metric" tick={{ fontSize: 12, fill: 'var(--color-text-secondary)' }} />
                <PolarRadiusAxis angle={90} domain={[0, 100]} tick={{ fontSize: 10, fill: 'var(--color-chart-tick)' }} />
                <Radar dataKey="value" stroke="var(--color-accent)" fill="var(--color-accent)" fillOpacity={0.2} strokeWidth={2} />
              </RadarChart>
            </ResponsiveContainer>
          </div>
        )}
      </div>

      {/* ── Row 5: Formula (collapsed) ── */}
      <details className="card readiness-formula">
        <summary className="readiness-formula-summary">
          <Info size={16} />
          <span>How Is Your Score Calculated?</span>
        </summary>
        <p className="readiness-formula-desc">
          Your readiness score is a weighted sum of four dimensions (total 100 points):
        </p>
        <div className="readiness-formula-grid">
          <FormulaItem weight="40 pts" label="DSA Proficiency"       color="var(--color-primary)" colorBg="var(--color-primary-ghost)"
            desc="Total problems solved, difficulty distribution, and contest rating" />
          <FormulaItem weight="25 pts" label="Consistency"           color="var(--color-accent)"  colorBg="var(--color-accent-light)"
            desc="Coding streak and daily activity patterns" />
          <FormulaItem weight="20 pts" label="Academic Performance"  color="var(--color-success)" colorBg="var(--color-success-bg)"
            desc="CGPA relative to maximum scale" />
          <FormulaItem weight="15 pts" label="Skill Inventory"       color="var(--color-skill)"   colorBg="var(--color-skill-bg)"
            desc="Skill coverage, category breadth, proficiency, source trust, recency, and verification ratio (top 12 skills)" />
        </div>
      </details>
    </div>
  );
}

/* ─── Breakdown Card Components ────────────────── */

function Metric({ label, value, unit = '' }) {
  return (
    <div className="readiness-metric-row">
      <span className="readiness-metric-label">{label}</span>
      <span className="readiness-metric-value">{value != null ? `${value}${unit}` : '—'}</span>
    </div>
  );
}

function RawRow({ label, value }) {
  return (
    <div className="readiness-bd-input-row">
      <span>{label}</span>
      <span>{typeof value === 'number' ? (Number.isInteger(value) ? value : value.toFixed(3)) : String(value ?? '—')}</span>
    </div>
  );
}

function BdCard({ icon: Icon, label, value, max, color, colorBg, children, rawInputs }) {
  const val = value ? parseFloat(value) : 0;
  const pct = max > 0 ? Math.min((val / max) * 100, 100) : 0;
  const rawEntries = rawInputs ? Object.entries(rawInputs) : [];
  return (
    <div className="readiness-bd-card card-flat">
      <div className="readiness-bd-header">
        <div className="readiness-bd-icon" style={{ background: colorBg, color }}>
          <Icon size={18} />
        </div>
        <span className="readiness-bd-label">{label}</span>
        <span className={`badge ${val >= max * 0.75 ? 'badge-success' : val >= max * 0.4 ? 'badge-warning' : 'badge-danger'} readiness-bd-badge`}>
          {val.toFixed(1)} / {max}
        </span>
      </div>
      <div className="breakdown-bar-track">
        <div className="breakdown-bar-fill" style={{ width: `${pct}%`, background: color }} />
      </div>
      {children && <div className="readiness-metrics">{children}</div>}
      {rawEntries.length > 0 && (
        <details className="bd-details">
          <summary className="bd-details-summary">
            <span className="bd-details-summary-copy">
              <span className="bd-details-summary-title">Raw inputs</span>
              <span className="bd-details-summary-subtitle">Values used to compute this score</span>
            </span>
            <span className="bd-details-summary-actions">
              <span className="bd-details-summary-pill">{rawEntries.length} fields</span>
              <span className="bd-details-summary-arrow" aria-hidden="true">⌄</span>
            </span>
          </summary>
          <div className="readiness-bd-inputs">
            {rawEntries.map(([k, v]) => (
              <RawRow key={k} label={k.replace(/([A-Z])/g, ' $1').trim()} value={v} />
            ))}
          </div>
        </details>
      )}
    </div>
  );
}

function DsaCard({ data }) {
  const inp = data?.dsaInputs || {};
  const easyCount = Number(inp.easy_count ?? 0);
  const mediumCount = Number(inp.medium_count ?? 0);
  const hardCount = Number(inp.hard_count ?? 0);
  const totalSolved = easyCount + mediumCount + hardCount;
  return (
    <BdCard icon={Brain} label="DSA Proficiency" value={data?.dsaScore} max={40}
      color="var(--color-primary)" colorBg="var(--color-primary-ghost)" rawInputs={inp}>
      <Metric label="Easy solved" value={easyCount} />
      <Metric label="Medium solved" value={mediumCount} />
      <Metric label="Hard solved" value={hardCount} />
      <Metric label="Total solved" value={totalSolved} />
    </BdCard>
  );
}

function ConsistencyCard({ data }) {
  const inp = data?.consistencyInputs || {};
  const activeDays = Number(inp.total_active_days ?? 0);
  const daysSpan = Number(inp.total_days_span ?? 0);
  const averageGap = inp.average_gap != null ? parseFloat(inp.average_gap) : null;
  const totalProblemsSolved = Number(inp.total_problems_solved ?? 0);
  return (
    <BdCard icon={Flame} label="Consistency" value={data?.consistencyScore} max={25}
      color="var(--color-accent)" colorBg="var(--color-accent-light)" rawInputs={inp}>
      <Metric label="Active days" value={activeDays} />
      <Metric label="Span tracked" value={daysSpan} unit=" days" />
      <Metric label="Average gap" value={averageGap != null ? averageGap.toFixed(1) : null} unit=" days" />
      <Metric label="Problems solved" value={totalProblemsSolved} />
    </BdCard>
  );
}

function SkillsCard({ data }) {
  const inp = data?.skillInputs || {};
  return (
    <BdCard icon={Wrench} label="Skill Inventory" value={data?.skillScore} max={15}
      color="var(--color-skill)" colorBg="var(--color-skill-bg)" rawInputs={inp}>
      <Metric label="Total skills"    value={inp.total_skills} />
      <Metric label="Verified skills" value={inp.verified_skill_count} />
      <Metric label="Categories"      value={inp.unique_categories} />
      <Metric label="Top-12 avg quality" value={inp.avg_top12_quality != null ? `${(parseFloat(inp.avg_top12_quality) * 100).toFixed(0)}%` : null} />
    </BdCard>
  );
}

function AcademicCard({ data }) {
  const inp = data?.academicInputs || {};
  const cgpa = inp.cgpa != null ? parseFloat(inp.cgpa) : null;
  const totalSubjects = Number(inp.total_subjects_considered ?? 0);
  const passedSubjects = Number(inp.total_subjects_passed ?? 0);
  const failedSubjects = Number(inp.total_subjects_failed ?? 0);
  const absentSubjects = Number(inp.total_subjects_absent ?? 0);
  const incompleteSubjects = Number(inp.total_subjects_incomplete ?? 0);

  return (
    <BdCard icon={GraduationCap} label="Academic Performance" value={data?.academicScore} max={20}
      color="var(--color-success)" colorBg="var(--color-success-bg)" rawInputs={inp}>
      <Metric label="CGPA" value={cgpa != null ? cgpa.toFixed(2) : null} unit=" / 10" />
      <Metric label="Subjects considered" value={totalSubjects} />
      <Metric label="Passed subjects" value={passedSubjects} />
      <Metric label="Failed subjects" value={failedSubjects} />
      <Metric label="Absent subjects" value={absentSubjects} />
      <Metric label="Incomplete subjects" value={incompleteSubjects} />
    </BdCard>
  );
}

function FormulaItem({ weight, label, color, colorBg, desc }) {
  return (
    <div className="readiness-formula-item">
      <span className="readiness-formula-weight" style={{ background: colorBg, color }}>{weight}</span>
      <div>
        <strong>{label}</strong>
        <p>{desc}</p>
      </div>
    </div>
  );
}

/* ─── Util ────────────────── */
function normalize(value, max) {
  return max > 0 ? Math.round((value / max) * 100) : 0;
}
