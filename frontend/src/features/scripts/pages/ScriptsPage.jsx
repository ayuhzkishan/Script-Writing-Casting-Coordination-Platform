import React from 'react';
import Layout from '../../../components/Layout';
import { useQuery } from '@tanstack/react-query';
import { scriptsApi } from '../../../api';
import { StatusBadge } from '../../../components/StatusBadge';
import { Link } from 'react-router-dom';

export default function ScriptsPage() {
  const { data: scripts, isLoading } = useQuery({
    queryKey: ['scripts', 'my'],
    queryFn: () => scriptsApi.list({ size: 50 }),
  });

  return (
    <Layout>
      <div className="animate-fade-in">
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '28px' }}>
          <h1 style={{ fontSize: '26px', fontWeight: '800' }}>My Scripts</h1>
          <Link to="/scripts/new" className="btn-primary" style={{ textDecoration: 'none', padding: '10px 20px', position: 'relative', zIndex: 1 }}>
            + New Script
          </Link>
        </div>

        {isLoading && (
          <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(280px, 1fr))', gap: '16px' }}>
            {[...Array(4)].map((_, i) => <div key={i} className="skeleton" style={{ height: '140px' }} />)}
          </div>
        )}

        {!isLoading && !scripts?.length && (
          <div className="glass-card" style={{ padding: '48px', textAlign: 'center' }}>
            <div style={{ fontSize: '48px', marginBottom: '16px' }}>📄</div>
            <h2 style={{ fontWeight: '700', marginBottom: '8px' }}>No scripts yet</h2>
            <p style={{ color: 'var(--text-secondary)', marginBottom: '20px' }}>
              Create your first script and start building your production.
            </p>
          </div>
        )}

        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(280px, 1fr))', gap: '16px' }}>
          {scripts?.map(script => (
            <Link key={script.id} to={`/scripts/${script.id}`} style={{ textDecoration: 'none' }}>
              <div className="glass-card" style={{ padding: '20px' }}>
                <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: '12px' }}>
                  <StatusBadge status={script.status} type="script" />
                  <span style={{ fontSize: '12px', color: 'var(--text-muted)' }}>v{script.currentVersionNumber}</span>
                </div>
                <h3 style={{ fontSize: '16px', fontWeight: '700', marginBottom: '8px' }}>{script.title}</h3>
                <div style={{ display: 'flex', flexWrap: 'wrap', gap: '6px' }}>
                  {script.tags?.slice(0, 3).map(tag => (
                    <span key={tag} style={{
                      background: 'rgba(255,255,255,0.05)',
                      border: '1px solid var(--border-color)',
                      borderRadius: '6px', padding: '2px 8px',
                      fontSize: '11px', color: 'var(--text-muted)',
                    }}>{tag}</span>
                  ))}
                </div>
                <div style={{ marginTop: '12px', fontSize: '12px', color: 'var(--text-muted)' }}>
                  Updated {new Date(script.updatedAt).toLocaleDateString()}
                </div>
              </div>
            </Link>
          ))}
        </div>
      </div>
    </Layout>
  );
}
