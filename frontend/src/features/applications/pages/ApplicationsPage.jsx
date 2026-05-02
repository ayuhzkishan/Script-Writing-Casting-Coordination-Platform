import React from 'react';
import Layout from '../../../components/Layout';
import { useQuery } from '@tanstack/react-query';
import { applicationsApi } from '../../../api';
import { StatusBadge } from '../../../components/StatusBadge';

export default function ApplicationsPage() {
  const { data: applications, isLoading } = useQuery({
    queryKey: ['applications', 'my'],
    queryFn: () => applicationsApi.myApplications({ size: 50 }),
  });

  return (
    <Layout>
      <div className="animate-fade-in">
        <h1 style={{ fontSize: '26px', fontWeight: '800', marginBottom: '24px' }}>My Applications</h1>

        {isLoading && (
          <div style={{ display: 'flex', flexDirection: 'column', gap: '12px' }}>
            {[...Array(4)].map((_, i) => <div key={i} className="skeleton" style={{ height: '80px' }} />)}
          </div>
        )}

        {!isLoading && !applications?.length && (
          <div className="glass-card" style={{ padding: '48px', textAlign: 'center' }}>
            <div style={{ fontSize: '48px', marginBottom: '16px' }}>📝</div>
            <h2 style={{ fontWeight: '700', marginBottom: '8px' }}>No applications yet</h2>
            <p style={{ color: 'var(--text-secondary)', marginBottom: '20px' }}>
              Start by browsing open roles and submitting your first application.
            </p>
            <a href="/roles" className="btn-primary" style={{ display: 'inline-block', textDecoration: 'none', padding: '10px 20px' }}>
              Browse Roles
            </a>
          </div>
        )}

        <div style={{ display: 'flex', flexDirection: 'column', gap: '12px' }}>
          {applications?.map(app => (
            <div key={app.id} className="glass-card" style={{ padding: '20px', display: 'flex', alignItems: 'center', gap: '16px' }}>
              <div style={{ flex: 1 }}>
                <h3 style={{ fontSize: '16px', fontWeight: '700', marginBottom: '4px' }}>{app.roleName}</h3>
                <p style={{ color: 'var(--text-muted)', fontSize: '13px' }}>
                  Applied {new Date(app.appliedAt).toLocaleDateString('en-GB', { day: 'numeric', month: 'short', year: 'numeric' })}
                </p>
              </div>
              <StatusBadge status={app.status} type="application" />
            </div>
          ))}
        </div>
      </div>
    </Layout>
  );
}
