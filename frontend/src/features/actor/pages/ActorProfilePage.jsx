import React from 'react';
import Layout from '../../../components/Layout';

export default function ActorProfilePage() {
  return (
    <Layout>
      <div className="animate-fade-in">
        <h1 style={{ fontSize: '26px', fontWeight: '800', marginBottom: '24px' }}>My Profile</h1>
        <div className="glass-card" style={{ padding: '32px', textAlign: 'center' }}>
          <div style={{ fontSize: '48px', marginBottom: '16px' }}>👤</div>
          <p style={{ color: 'var(--text-secondary)' }}>Profile management coming soon.</p>
        </div>
      </div>
    </Layout>
  );
}
