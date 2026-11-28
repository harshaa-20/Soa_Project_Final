import React, { useContext } from 'react';
import { NavLink, Outlet, useNavigate } from 'react-router-dom';
import { AuthContext } from '../auth/AuthContext';

export default function Layout() {
  const { user, logout, isAdmin } = useContext(AuthContext);
  const navigate = useNavigate();

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  return (
    <div className="app-shell">
      <header className="topbar">
        <div className="topbar-left">
          <span className="brand-title">Fynora</span>
          <nav className="nav-links">
            <NavLink to="/" end>Dashboard</NavLink>
            <NavLink to="/budgets">Budgets</NavLink>
            <NavLink to="/categories">Categories</NavLink>
            <NavLink to="/expenses">Expenses</NavLink>
            <NavLink to="/reports">Reports</NavLink>
          </nav>
        </div>
        <div className="topbar-right">
          <span className="user-pill">
            {user?.username || 'User'} {isAdmin ? '(ADMIN)' : ''}
          </span>
          <button type="button" onClick={handleLogout} className="btn btn-secondary btn-sm">
            Logout
          </button>
        </div>
      </header>
      <main className="main-content">
        <Outlet />
      </main>
    </div>
  );
}
