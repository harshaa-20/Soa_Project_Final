import React, { useContext, useState } from 'react';
import { Link } from 'react-router-dom';
import api from '../../api';
import { AuthContext } from '../../auth/AuthContext';

const MONTH_NAMES = [
  'JANUARY', 'FEBRUARY', 'MARCH', 'APRIL', 'MAY', 'JUNE',
  'JULY', 'AUGUST', 'SEPTEMBER', 'OCTOBER', 'NOVEMBER', 'DECEMBER',
];

export default function GenerateReport() {
  const { user, isAdmin } = useContext(AuthContext);
  const ownUserId = user?.userId || 1;
  const now = new Date();

  const [scope, setScope] = useState(isAdmin ? 'user' : 'user');
  const [userId, setUserId] = useState(ownUserId);
  const [reportType, setReportType] = useState('monthly');
  const [selectedYear, setSelectedYear] = useState(now.getFullYear());
  const [selectedMonth, setSelectedMonth] = useState(now.getMonth() + 1);

  const [result, setResult] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const handleGenerate = async (e) => {
    e.preventDefault();
    setLoading(true);
    setError('');
    try {
      if (isAdmin && scope === 'all') {
        const res = await api.get('/expenses');
        const expenses = res.data?.expenses || [];
        if (reportType === 'monthly') {
          const filtered = expenses.filter((exp) => {
            if (!exp.expenseDate) return false;
            const d = new Date(exp.expenseDate);
            return d.getFullYear() === Number(selectedYear) && (d.getMonth() + 1) === Number(selectedMonth);
          });
          const totalAmount = filtered.reduce((s, x) => s + Number(x.amount || 0), 0);
          const highestExpense = filtered.reduce((m, x) => Math.max(m, Number(x.amount || 0)), 0);
          setResult({
            scope: 'ALL_USERS',
            reportType: 'MONTHLY',
            month: MONTH_NAMES[Number(selectedMonth) - 1],
            year: Number(selectedYear),
            transactionCount: filtered.length,
            totalAmount,
            averageAmount: filtered.length ? totalAmount / filtered.length : 0,
            highestExpense,
            expenses: filtered,
          });
        } else {
          const totalAmount = expenses.reduce((s, x) => s + Number(x.amount || 0), 0);
          const highestExpense = expenses.reduce((m, x) => Math.max(m, Number(x.amount || 0)), 0);
          setResult({
            scope: 'ALL_USERS',
            reportType: reportType.toUpperCase(),
            transactionCount: expenses.length,
            totalAmount,
            averageAmount: expenses.length ? totalAmount / expenses.length : 0,
            highestExpense,
            expenses,
          });
        }
      } else {
        const targetId = isAdmin ? userId : ownUserId;
        let endpoint = `/reports/${reportType}/${targetId}`;
        if (reportType === 'monthly') {
          endpoint = `/reports/monthly/${targetId}/${selectedYear}/${selectedMonth}`;
        }
        try {
          const res = await api.get(endpoint);
          setResult(res.data);
        } catch {
          // Fallback if gateway or reportservice endpoint returns 404
          const expRes = await api.get(`/expenses/user/${targetId}`);
          const userExps = expRes.data?.expenses || [];
          const filtered = userExps.filter((exp) => {
            if (!exp.expenseDate) return false;
            const d = new Date(exp.expenseDate);
            return d.getFullYear() === Number(selectedYear) && (d.getMonth() + 1) === Number(selectedMonth);
          });
          const totalAmount = filtered.reduce((s, x) => s + Number(x.amount || 0), 0);
          setResult({
            userId: targetId,
            month: MONTH_NAMES[Number(selectedMonth) - 1],
            year: Number(selectedYear),
            totalAmount,
            transactionCount: filtered.length,
            expenses: filtered,
          });
        }
      }
    } catch (err) {
      setError(err.response?.data?.message || err.message || 'Failed to generate report');
      setResult(null);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="page">
      <div className="page-header">
        <h1>Generate Report</h1>
        <Link to="/reports" className="btn btn-secondary">Back to Reports</Link>
      </div>

      <div className="card form-card">
        {error && <div className="alert alert-error">{error}</div>}
        <form onSubmit={handleGenerate} className="form-stack">
          {isAdmin && (
            <label>
              Scope
              <select value={scope} onChange={(e) => setScope(e.target.value)}>
                <option value="user">Specific User Report</option>
                <option value="all">Entire Report (All Users)</option>
              </select>
            </label>
          )}

          {isAdmin && scope === 'user' && (
            <label>
              User ID
              <input
                type="number"
                value={userId}
                onChange={(e) => setUserId(e.target.value)}
                min="1"
                required
              />
            </label>
          )}

          <label>
            Report Type
            <select value={reportType} onChange={(e) => setReportType(e.target.value)}>
              <option value="monthly">Monthly Report (Select Month &amp; Year)</option>
              <option value="yearly">Yearly Report</option>
              <option value="summary">All-Time Summary Report</option>
            </select>
          </label>

          {reportType === 'monthly' && (
            <div className="two-col">
              <label>
                Select Month
                <select
                  value={selectedMonth}
                  onChange={(e) => setSelectedMonth(Number(e.target.value))}
                >
                  {MONTH_NAMES.map((name, idx) => (
                    <option key={name} value={idx + 1}>
                      {name}
                    </option>
                  ))}
                </select>
              </label>
              <label>
                Year
                <input
                  type="number"
                  value={selectedYear}
                  onChange={(e) => setSelectedYear(Number(e.target.value))}
                  min="2000"
                  max="2100"
                  required
                />
              </label>
            </div>
          )}

          <button type="submit" className="btn btn-primary" disabled={loading}>
            {loading ? 'Generating...' : 'Run Report'}
          </button>
        </form>
      </div>

      {result && (
        <div className="card" style={{ marginTop: '1rem' }}>
          <h3>Report Result</h3>
          <pre className="code-block">{JSON.stringify(result, null, 2)}</pre>
        </div>
      )}
    </div>
  );
}
