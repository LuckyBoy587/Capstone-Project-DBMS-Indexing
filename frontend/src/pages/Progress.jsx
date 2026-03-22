import { useState, useEffect, useCallback } from 'react';
import {
  Code2,
  RefreshCw,
  Flame,
  Trophy,
  TrendingUp,
  CheckCircle2,
  Zap,
  ChevronLeft,
  ChevronRight,
} from 'lucide-react';
import {
  ResponsiveContainer,
  BarChart,
  Bar,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
  Legend,
  LineChart,
  Line,
} from 'recharts';
import { getProgress, syncProgress, getLeetCodeStatus } from '../api/student';
import './Progress.css';

export default function Progress() {
  const [loading, setLoading] = useState(true);
  const [syncing, setSyncing] = useState(false);
  const [syncMsg, setSyncMsg] = useState(null);
  const [page, setPage] = useState(0);
  const [progress, setProgress] = useState(null);
  const [leetcode, setLeetcode] = useState(null);

  const fetchData = useCallback(async (p = 0) => {
    setLoading(true);
    try {
      const [progRes, lcRes] = await Promise.all([
        getProgress(p, 30),
        getLeetCodeStatus(),
      ]);
      setProgress(progRes.data);
      setLeetcode(lcRes.data);
    } catch (err) {
      console.error(err);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    fetchData(page);
  }, [page, fetchData]);

  const handleSync = async () => {
    setSyncing(true);
    setSyncMsg(null);
    try {
      const { data } = await syncProgress();
      setSyncMsg({
        type: 'success',
        text: `Synced! ${data.problemsSolvedToday} problem(s) today. Streak: ${data.currentStreak}`,
      });
      fetchData(page);
    } catch (err) {
      const msg =
        err.response?.status === 429
          ? 'Rate limited — please wait 1 hour between syncs.'
          : err.response?.data?.message || 'Sync failed. Please try again.';
      setSyncMsg({ type: 'danger', text: msg });
    } finally {
      setSyncing(false);
    }
  };

  if (loading && !progress) {
    return (
      <div className="loading-container">
        <div className="spinner spinner-lg" />
        <span>Loading progress…</span>
      </div>
    );
  }

  const records = progress?.content || [];
  const latest = records[0];
  const totalSolved =
    (latest?.easySolvedTotal || 0) +
    (latest?.mediumSolvedTotal || 0) +
    (latest?.hardSolvedTotal || 0);

  // Chart data — reverse so oldest is left
  const chartData = [...records].reverse().map((r) => ({
    date: r.progressDate?.slice(5),
    Easy: r.easySolvedTotal,
    Medium: r.mediumSolvedTotal,
    Hard: r.hardSolvedTotal,
    solved: r.problemsSolvedToday,
    streak: r.currentStreak,
  }));

  return (
    <div className="progress-page">
      <div className="page-header" style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', flexWrap: 'wrap', gap: '1rem' }}>
        <div>
          <h1>Coding Progress</h1>
          <p>Your LeetCode journey at a glance</p>
        </div>
        <button
          className="btn btn-accent"
          onClick={handleSync}
          disabled={syncing}
        >
          <RefreshCw size={16} className={syncing ? 'spin-icon' : ''} />
          {syncing ? 'Syncing…' : 'Sync Now'}
        </button>
      </div>

      {syncMsg && (
        <div className={`alert alert-${syncMsg.type}`}>
          {syncMsg.text}
        </div>
      )}

      {/* Stats */}
      <div className="stat-grid">
        <div className="stat-card">
          <div className="stat-icon blue">
            <Code2 size={22} />
          </div>
          <div className="stat-content">
            <div className="stat-label">Total Solved</div>
            <div className="stat-value">{totalSolved}</div>
            <div className="stat-sub">
              E: {latest?.easySolvedTotal || 0} &middot; M: {latest?.mediumSolvedTotal || 0} &middot; H: {latest?.hardSolvedTotal || 0}
            </div>
          </div>
        </div>

        <div className="stat-card">
          <div className="stat-icon green">
            <Zap size={22} />
          </div>
          <div className="stat-content">
            <div className="stat-label">Today</div>
            <div className="stat-value">{latest?.problemsSolvedToday ?? '—'}</div>
            <div className="stat-sub">problems solved</div>
          </div>
        </div>

        <div className="stat-card">
          <div className="stat-icon orange">
            <Flame size={22} />
          </div>
          <div className="stat-content">
            <div className="stat-label">Current Streak</div>
            <div className="stat-value">{latest?.currentStreak ?? '—'}</div>
            <div className="stat-sub">consecutive days</div>
          </div>
        </div>

        <div className="stat-card">
          <div className="stat-icon purple">
            <Trophy size={22} />
          </div>
          <div className="stat-content">
            <div className="stat-label">Contest Rating</div>
            <div className="stat-value">{latest?.contestRating ?? '—'}</div>
            <div className="stat-sub">LeetCode contest</div>
          </div>
        </div>
      </div>

      {/* Charts */}
      {chartData.length > 0 && (
        <div className="progress-charts">
          <div className="card">
            <h3 className="card-title">Cumulative Problems by Difficulty</h3>
            <ResponsiveContainer width="100%" height={300}>
              <BarChart data={chartData} barCategoryGap="20%">
                <CartesianGrid strokeDasharray="3 3" stroke="var(--color-chart-grid)" />
                <XAxis
                  dataKey="date"
                  tick={{ fontSize: 11, fill: 'var(--color-chart-tick)' }}
                  axisLine={false}
                  tickLine={false}
                />
                <YAxis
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
                <Bar dataKey="Easy" fill="var(--color-success)" radius={[4, 4, 0, 0]} />
                <Bar dataKey="Medium" fill="var(--color-warning)" radius={[4, 4, 0, 0]} />
                <Bar dataKey="Hard" fill="var(--color-danger)" radius={[4, 4, 0, 0]} />
              </BarChart>
            </ResponsiveContainer>
          </div>

          <div className="card">
            <h3 className="card-title">Daily Activity & Streak</h3>
            <ResponsiveContainer width="100%" height={300}>
              <LineChart data={chartData}>
                <CartesianGrid strokeDasharray="3 3" stroke="var(--color-chart-grid)" />
                <XAxis
                  dataKey="date"
                  tick={{ fontSize: 11, fill: 'var(--color-chart-tick)' }}
                  axisLine={false}
                  tickLine={false}
                />
                <YAxis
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
                <Line
                  type="monotone"
                  dataKey="solved"
                  name="Solved Today"
                  stroke="var(--color-accent)"
                  strokeWidth={2.5}
                  dot={{ r: 4 }}
                />
                <Line
                  type="monotone"
                  dataKey="streak"
                  name="Streak"
                  stroke="var(--color-warning)"
                  strokeWidth={2}
                  strokeDasharray="5 3"
                  dot={{ r: 3 }}
                />
              </LineChart>
            </ResponsiveContainer>
          </div>
        </div>
      )}

      {/* History Table */}
      <div className="card">
        <h3 className="card-title">Progress History</h3>
        {records.length > 0 ? (
          <>
            <div className="table-wrap">
              <table>
                <thead>
                  <tr>
                    <th>Date</th>
                    <th>Solved Today</th>
                    <th>Easy</th>
                    <th>Medium</th>
                    <th>Hard</th>
                    <th>Streak</th>
                    <th>Rating</th>
                  </tr>
                </thead>
                <tbody>
                  {records.map((r, i) => (
                    <tr key={i}>
                      <td>{r.progressDate}</td>
                      <td>
                        <span className="badge badge-info">{r.problemsSolvedToday}</span>
                      </td>
                      <td>{r.easySolvedTotal}</td>
                      <td>{r.mediumSolvedTotal}</td>
                      <td>{r.hardSolvedTotal}</td>
                      <td>
                        <span className="badge badge-warning">{r.currentStreak}</span>
                      </td>
                      <td>{r.contestRating}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
            {/* Pagination */}
            {progress?.totalPages > 1 && (
              <div className="pagination">
                <button
                  onClick={() => setPage(Math.max(0, page - 1))}
                  disabled={page === 0}
                >
                  <ChevronLeft size={16} />
                </button>
                <span className="pagination-info">
                  Page {page + 1} of {progress.totalPages}
                </span>
                <button
                  onClick={() => setPage(Math.min(progress.totalPages - 1, page + 1))}
                  disabled={page >= progress.totalPages - 1}
                >
                  <ChevronRight size={16} />
                </button>
              </div>
            )}
          </>
        ) : (
          <div className="empty-state">
            <Code2 />
            <h3>No progress records yet</h3>
            <p>Sync your LeetCode account to start tracking your progress.</p>
          </div>
        )}
      </div>
    </div>
  );
}
