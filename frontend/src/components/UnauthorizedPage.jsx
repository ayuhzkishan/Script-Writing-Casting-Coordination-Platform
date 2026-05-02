import React from 'react';
import { Link } from 'react-router-dom';

export default function UnauthorizedPage() {
  return (
    <div style={{
      minHeight: '100vh', display: 'flex', alignItems: 'center',
      justifyContent: 'center', background: 'var(--bg-primary)',
    }}>
      <div className="glass-card animate-fade-in" style={{ padding: '48px', textAlign: 'center', maxWidth: '400px' }}>
        <div style={{ fontSize: '64px', marginBottom: '16px' }}>🚫</div>
        <h1 style={{ fontSize: '24px', fontWeight: '800', marginBottom: '8px' }}>Access Denied</h1>
        <p style={{ color: 'var(--text-secondary)', marginBottom: '24px' }}>
          You don't have permission to view this page.
        </p>
        <Link to="/dashboard" className="btn-primary" style={{ textDecoration: 'none', padding: '12px 24px', position: 'relative', zIndex: 1 }}>
          Go to Dashboard
        </Link>
      </div>
    </div>
  );
}
