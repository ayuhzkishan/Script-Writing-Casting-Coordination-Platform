import React from 'react';
import { useParams } from 'react-router-dom';
import { useQuery } from '@tanstack/react-query';
import Layout from '../../../components/Layout';
import { scriptsApi } from '../../../api';
import { StatusBadge } from '../../../components/StatusBadge';

export default function ScriptDetailPage() {
  const { scriptId } = useParams();

  const { data: script, isLoading } = useQuery({
    queryKey: ['script', scriptId],
    queryFn: () => scriptsApi.get(scriptId),
  });

  if (isLoading) return <Layout><div className="skeleton" style={{ height: '60vh', borderRadius: '16px' }} /></Layout>;
  if (!script) return <Layout><p>Script not found.</p></Layout>;

  return (
    <Layout>
      <div className="animate-fade-in">
        <div style={{ display: 'flex', alignItems: 'center', gap: '16px', marginBottom: '24px' }}>
          <div>
            <h1 style={{ fontSize: '26px', fontWeight: '800', marginBottom: '6px' }}>{script.title}</h1>
            <div style={{ display: 'flex', gap: '8px', alignItems: 'center' }}>
              <StatusBadge status={script.status} type="script" />
              <span style={{ color: 'var(--text-muted)', fontSize: '13px' }}>Version {script.currentVersionNumber}</span>
            </div>
          </div>
        </div>

        <div className="glass-card" style={{ padding: '24px' }}>
          <pre style={{
            whiteSpace: 'pre-wrap',
            fontFamily: 'Courier New, monospace',
            fontSize: '14px',
            color: 'var(--text-primary)',
            lineHeight: '1.7',
            margin: 0,
          }}>
            {script.content ?? 'No content yet.'}
          </pre>
        </div>
      </div>
    </Layout>
  );
}
