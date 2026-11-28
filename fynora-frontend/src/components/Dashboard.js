import React, { useContext, useEffect, useState } from 'react';
import { Link } from 'react-router-dom';
import api from '../api';
import { AuthContext } from '../auth/AuthContext';
import DonutChart from './Charts/DonutChart';
import BarChart from './Charts/BarChart';

export default function Dashboard() {
  const { user, isAdmin } = useContext(AuthContext);
  const userId = user?.userId || 1;

  const [summary, setSummary] = useState(null);
  const [budgets, setBudgets] = useState([]);
  const [expenses, setExpenses] = useState([]);
  const [categories, setCategories] = useState([]);
  const [loading, setLoading] = useState(true);
  const [warnings, setWarnings] = useState([]);

  useEffect(() => {
    let active = true;
    async function loadDashboard() {
      setLoading(true);
      const warns = [];
      const [sumRes, budRes, expRes, catRes] = await Promise.allSettled([
        api.get(`/reports/summary/${userId}`),
        api.get(`/budgets/user/${userId}`),
        api.get(`/expenses/user/${userId}`),
        api.get('/categories'),
      ]);

      if (!active) return;

      if (sumRes.status === 'fulfilled') {
        setSummary(sumRes.value.data);
      } else {
        warns.push('Report service unavailable');
      }

      if (budRes.status === 'fulfilled') {
        setBudgets(budRes.value.data?.budgets || []);
      } else if (budRes.reason?.response?.status === 404) {
        setBudgets([]);
      } else {
        warns.push('Budget service unavailable');
      }

      if (expRes.status === 'fulfilled') {
        setExpenses(expRes.value.data?.expenses || []);
      } else if (expRes.reason?.response?.status === 404) {
        setExpenses([]);
      } else {
        warns.push('Expense service unavailable');
      }

      if (catRes.status === 'fulfilled') {
        setCategories(catRes.value.data?.categories || []);
      } else {
        warns.push('Category service unavailable');
      }

      setWarnings(warns);
      setLoading(false);
    }

    loadDashboard();
    return () => {
      active = false;
    };
  }, [userId]);

  const totalBudget = budgets.reduce((acc, b) => acc + Number(b.budgetAmount || 0), 0);
  const totalBudgetSpent = budgets.reduce((acc, b) => acc + Number(b.spentAmount || 0), 0);
  const totalExpenses =
    summary?.totalAmount ??
    expenses.reduce((acc, e) => acc + Number(e.amount || 0), 0);
  const transactionCount = summary?.transactionCount ?? expenses.length;

  const categoryNameById = Object.fromEntries(
    categories.map((c) => [c.categoryId, c.name])
  );

  const categoryChartData = Object.entries(
    expenses.reduce((acc, exp) => {
      const cid = exp.categoryId || 'Other';
      const cname = categoryNameById[cid] || `Category #${cid}`;
      acc[cname] = (acc[cname] || 0) + Number(exp.amount || 0);
      return acc;
    }, {})
  ).map(([label, value]) => ({ label, value }));

  const budgetChartData = budgets.slice(0, 8).map((b) => ({
    label: categoryNameById[b.categoryId] || `#${b.budgetId}`,
    value: Number(b.budgetAmount || 0),
  }));

  return (
    <div className="page">
      <div className="page-header">
        <div>
          <h1>Welcome back, {user?.username || 'User'}</h1>
          <p className="muted">
            User ID: {userId} &middot; Role: <span className="badge">{user?.role || 'USER'}</span>
          </p>
        </div>
        <div className="actions-row">
          <Link to="/expenses/add" className="btn btn-primary">+ Record Expense</Link>
          {isAdmin && (
            <>
              <Link to="/budgets/add" className="btn btn-secondary">+ Add Budget</Link>
              <Link to="/categories/add" className="btn btn-secondary">+ Add Category</Link>
            </>
          )}
        </div>
      </div>

      {warnings.length > 0 && (
        <div className="alert alert-warning">
          Some services could not be reached: {warnings.join(', ')}.
        </div>
      )}

      {loading ? (
        <p className="muted">Loading financial overview...</p>
      ) : (
        <>
          <div className="stats-grid">
            <div className="stat-card">
              <span className="stat-label">Total Expenses</span>
              <strong className="stat-value">₹{Number(totalExpenses).toFixed(2)}</strong>
              <span className="stat-sub">{transactionCount} transactions</span>
            </div>
            <div className="stat-card">
              <span className="stat-label">Total Budget</span>
              <strong className="stat-value">₹{totalBudget.toFixed(2)}</strong>
              <span className="stat-sub">{budgets.length} budgets</span>
            </div>
            <div className="stat-card">
              <span className="stat-label">Budget Remaining</span>
              <strong className="stat-value">
                ₹{(totalBudget - totalBudgetSpent).toFixed(2)}
              </strong>
              <span className="stat-sub">Spent: ₹{totalBudgetSpent.toFixed(2)}</span>
            </div>
            <div className="stat-card">
              <span className="stat-label">Active Categories</span>
              <strong className="stat-value">{categories.length}</strong>
              <span className="stat-sub">
                Highest expense: ₹{Number(summary?.highestExpense || 0).toFixed(2)}
              </span>
            </div>
          </div>

          {/* Graphical Analytics Overview */}
          <div className="two-col" style={{ marginBottom: '1.25rem' }}>
            <div className="card">
              <div className="card-header">
                <h3>Expense Distribution by Category</h3>
              </div>
              <DonutChart
                data={categoryChartData}
                size={190}
                formatValue={(v) => `₹${Number(v).toFixed(0)}`}
              />
            </div>

            <div className="card">
              <div className="card-header">
                <h3>Budget vs Spent</h3>
              </div>
              {budgetChartData.length === 0 ? (
                <p className="muted" style={{ padding: '1rem', textAlign: 'center' }}>No active budgets configured</p>
              ) : (
                <BarChart
                  data={budgetChartData}
                  height={200}
                  formatValue={(v) => `₹${Number(v).toFixed(0)}`}
                />
              )}
            </div>
          </div>

          <div className="two-col">
            <div className="card">
              <div className="card-header">
                <h3>Recent Expenses</h3>
                <Link to="/expenses">View all</Link>
              </div>
              {expenses.length === 0 ? (
                <p className="muted">No expenses recorded yet.</p>
              ) : (
                <table className="data-table">
                  <thead>
                    <tr>
                      <th>Date</th>
                      <th>Category</th>
                      <th>Description</th>
                      <th>Amount</th>
                    </tr>
                  </thead>
                  <tbody>
                    {expenses.slice(0, 5).map((e) => (
                      <tr key={e.expenseId}>
                        <td>{e.expenseDate}</td>
                        <td>{categoryNameById[e.categoryId] || `#${e.categoryId}`}</td>
                        <td>{e.description || '-'}</td>
                        <td>₹{Number(e.amount).toFixed(2)}</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              )}
            </div>

            <div className="card">
              <div className="card-header">
                <h3>Your Budgets</h3>
                <Link to="/budgets">View all</Link>
              </div>
              {budgets.length === 0 ? (
                <p className="muted">No budgets configured yet.</p>
              ) : (
                <table className="data-table">
                  <thead>
                    <tr>
                      <th>Category</th>
                      <th>Budget</th>
                      <th>Spent</th>
                      <th>Status</th>
                    </tr>
                  </thead>
                  <tbody>
                    {budgets.slice(0, 5).map((b) => (
                      <tr key={b.budgetId}>
                        <td>{categoryNameById[b.categoryId] || `#${b.categoryId}`}</td>
                        <td>₹{Number(b.budgetAmount).toFixed(2)}</td>
                        <td>₹{Number(b.spentAmount || 0).toFixed(2)}</td>
                        <td><span className="badge">{b.status}</span></td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              )}
            </div>
          </div>
        </>
      )}
    </div>
  );
}
