import { useState, useEffect } from 'react';
import {
  Gauge,
  RefreshCw,
  TrendingUp,
  Brain,
  Flame,
  GraduationCap,
  Wrench,
  Info,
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

export default function Readiness() {
  const [loading, setLoading] = useState(true);
  const [computing, setComputing] = useState(false);
  const [msg, setMsg] = useState(null);
  const [latest, setLatest] = useState(null);
  const [breakdown, setBreakdown] = useState(null);
  const [history, setHistory] = useState([]);

  useEffect(() => {
    fetchAll();
  }, []);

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
      setMsg({
        type: 'danger',
        text: err.response?.data?.message || 'Failed to compute readiness score.',
      });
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
  const scoreColor = score >= 80 ? 'var(--color-success)' : score >= 60 ? 'var(--color-warning)' : 'var(--color-danger)';

  // Radar data
  const radarData = breakdown
    ? [
        { metric: 'DSA', value: normalize(parseFloat(breakdown.dsaScore), 40), fullMark: 100 },
        { metric: 'Consistency', value: normalize(parseFloat(breakdown.consistencyScore), 25), fullMark: 100 },
        { metric: 'Academic', value: normalize(parseFloat(breakdown.academicScore), 20), fullMark: 100 },
        { metric: 'Skills', value: normalize(parseFloat(breakdown.skillScore), 15), fullMark: 100 },
      ]
    : [];

  // History chart
  const historyData = [...history]
    .sort((a, b) => a.date?.localeCompare(b.date))
    .map((h) => ({
      date: h.date?.slice(5),
      Total: parseFloat(h.totalScore) || 0,
      DSA: parseFloat(h.dsaScore) || 0,
      Consistency: parseFloat(h.consistencyScore) || 0,
      Academic: parseFloat(h.academicScore) || 0,
      Skills: parseFloat(h.skillScore) || 0,
    }));

  return (
    <div className="readiness-page">
      <div className="page-header" style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', flexWrap: 'wrap', gap: '1rem' }}>
        <div>
          <h1>Readiness Score</h1>
          <p>Your placement readiness analysis</p>
        </div>
        <button
          className="btn btn-accent"
          onClick={handleCompute}
          disabled={computing}
        >
          <RefreshCw size={16} className={computing ? 'spin-icon' : ''} />
          {computing ? 'Computing…' : 'Recompute Score'}
        </button>
      </div>

      {msg && <div className={`alert alert-${msg.type}`}>{msg.text}</div>}

      {/* Score Ring + Breakdown */}
      <div className="readiness-top">
        {/* Score Ring */}
        <div className="card readiness-score-card">
          <div className="score-ring">
            <div className="score-ring-circle">
              <svg width="140" height="140" viewBox="0 0 140 140">
                <circle
                  cx="70"
                  cy="70"
                  r="60"
                  fill="none"
                  stroke="var(--color-surface-alt)"
                  strokeWidth="12"
                />
                <circle
                  cx="70"
                  cy="70"
                  r="60"
                  fill="none"
                  stroke={scoreColor}
                  strokeWidth="12"
                  strokeLinecap="round"
                  strokeDasharray={`${(score / 100) * 377} 377`}
                />
              </svg>
              <div className="score-ring-value">
                <span className="number" style={{ color: scoreColor }}>
                  {score.toFixed(1)}
                </span>
                <span className="label">out of 100</span>
              </div>
            </div>
          </div>
          {latest && (
            <div className="readiness-meta">
              <span>Formula: {latest.scoreFormulaVersion}</span>
              <span>Computed: {new Date(latest.computedAt).toLocaleString()}</span>
            </div>
          )}
        </div>

        {/* Breakdown cards */}
        <div className="readiness-breakdown-grid">
          <BreakdownCard
            icon={Brain}
            label="DSA"
            value={breakdown?.dsaScore}
            max={40}
            color="var(--color-primary)"
            inputs={breakdown?.dsaInputs}
          />
          <BreakdownCard
            icon={Flame}
            label="Consistency"
            value={breakdown?.consistencyScore}
            max={25}
            color="var(--color-accent)"
            inputs={breakdown?.consistencyInputs}
          />
          <BreakdownCard
            icon={GraduationCap}
            label="Academic"
            value={breakdown?.academicScore}
            max={20}
            color="var(--color-success)"
            inputs={breakdown?.academicInputs}
          />
          <BreakdownCard
            icon={Wrench}
            label="Skills"
            value={breakdown?.skillScore}
            max={15}
            color="var(--color-skill)"
            inputs={breakdown?.skillInputs}
          />
        </div>
      </div>

      {/* Radar + History */}
      <div className="readiness-charts">
        {radarData.length > 0 && (
          <div className="card">
            <h3 className="card-title">Score Distribution</h3>
            <ResponsiveContainer width="100%" height={300}>
              <RadarChart data={radarData} cx="50%" cy="50%" outerRadius="75%">
                <PolarGrid stroke="var(--color-chart-grid)" />
                <PolarAngleAxis
                  dataKey="metric"
                  tick={{ fontSize: 12, fill: 'var(--color-text-secondary)' }}
                />
                <PolarRadiusAxis
                  angle={90}
                  domain={[0, 100]}
                  tick={{ fontSize: 10, fill: 'var(--color-chart-tick)' }}
                />
                <Radar
                  dataKey="value"
                  stroke="var(--color-accent)"
                  fill="var(--color-accent)"
                  fillOpacity={0.2}
                  strokeWidth={2}
                />
              </RadarChart>
            </ResponsiveContainer>
          </div>
        )}

        {historyData.length > 1 && (
          <div className="card">
            <h3 className="card-title">Score History</h3>
            <ResponsiveContainer width="100%" height={300}>
              <AreaChart data={historyData}>
                <defs>
                  <linearGradient id="totalGrad" x1="0" y1="0" x2="0" y2="1">
                    <stop offset="0%" stopColor="var(--color-accent)" stopOpacity={0.25} />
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
                <Legend wrapperStyle={{ fontSize: 12 }} />
                <Area
                  type="monotone"
                  dataKey="Total"
                  stroke="var(--color-accent)"
                  strokeWidth={2.5}
                  fill="url(#totalGrad)"
                />
                <Area
                  type="monotone"
                  dataKey="DSA"
                  stroke="var(--color-primary)"
                  strokeWidth={1.5}
                  fill="none"
                  strokeDasharray="4 3"
                />
                <Area
                  type="monotone"
                  dataKey="Consistency"
                  stroke="var(--color-warning)"
                  strokeWidth={1.5}
                  fill="none"
                  strokeDasharray="4 3"
                />
              </AreaChart>
            </ResponsiveContainer>
          </div>
        )}
      </div>

      {/* Formula info */}
      <div className="card readiness-formula">
        <div className="readiness-formula-header">
          <Info size={18} />
          <h3>How Is Your Score Calculated?</h3>
        </div>
        <p>
          Your readiness score is a weighted sum of four key dimensions:
        </p>
        <div className="readiness-formula-grid">
          <div className="readiness-formula-item">
            <span className="readiness-formula-weight" style={{ background: 'var(--color-primary-ghost)', color: 'var(--color-primary)' }}>40%</span>
            <div>
              <strong>DSA Proficiency</strong>
              <p>Based on total problems solved, difficulty distribution, and contest rating</p>
            </div>
          </div>
          <div className="readiness-formula-item">
            <span className="readiness-formula-weight" style={{ background: 'var(--color-accent-light)', color: 'var(--color-accent)' }}>25%</span>
            <div>
              <strong>Consistency</strong>
              <p>Based on your current coding streak and daily activity</p>
            </div>
          </div>
          <div className="readiness-formula-item">
            <span className="readiness-formula-weight" style={{ background: 'var(--color-success-bg)', color: 'var(--color-success)' }}>20%</span>
            <div>
              <strong>Academic Performance</strong>
              <p>Based on your CGPA relative to the maximum scale</p>
            </div>
          </div>
          <div className="readiness-formula-item">
            <span className="readiness-formula-weight" style={{ background: 'var(--color-skill-bg)', color: 'var(--color-skill)' }}>15%</span>
            <div>
              <strong>Skill Inventory</strong>
              <p>Based on number of verified skills and proficiency levels</p>
            </div>
          </div>
        </div>
      </div>
    </div>
  );
}

/* ─── Helpers ────────────────── */
function normalize(value, max) {
  return max > 0 ? Math.round((value / max) * 100) : 0;
}

function BreakdownCard({ icon: Icon, label, value, max, color, inputs }) {
  const val = value ? parseFloat(value) : 0;
  const pct = max > 0 ? Math.min((val / max) * 100, 100) : 0;

  return (
    <div className="readiness-bd-card card-flat">
      <div className="readiness-bd-header">
        <div className="readiness-bd-icon" style={{ background: `${color}15`, color }}>
          <Icon size={18} />
        </div>
        <span className="readiness-bd-label">{label}</span>
      </div>
      <div className="readiness-bd-value" style={{ color }}>
        {val.toFixed(1)} <span className="readiness-bd-max">/ {max}</span>
      </div>
      <div className="breakdown-bar-track">
        <div
          className="breakdown-bar-fill"
          style={{ width: `${pct}%`, background: color }}
        />
      </div>
      {inputs && Object.keys(inputs).length > 0 && (
        <div className="readiness-bd-inputs">
          {Object.entries(inputs).map(([k, v]) => (
            <div key={k} className="readiness-bd-input-row">
              <span>{k.replace(/([A-Z])/g, ' $1').trim()}</span>
              <span>{typeof v === 'number' ? v.toFixed?.(1) ?? v : String(v)}</span>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
