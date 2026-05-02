import React from 'react';
import { useQuery } from '@tanstack/react-query';
import Layout from '../../../components/Layout';
import { useAuth } from '../../../hooks/useAuth';
import { rolesApi, applicationsApi, scriptsApi } from '../../../api';
import { StatusBadge } from '../../../components/StatusBadge';

const statCard = (label, value, icon, color) => (
  <div key={label} className="glass-card" style={{ padding: '24px' }}>
    <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', marginBottom: '12px' }}>
      <span style={{ fontSize: '28px' }}>{icon}</span>
      <div style={{
        width: '8px', height: '8px', borderRadius: '50%',
        background: color, boxShadow: `0 0 8px ${color}`,
      }} />
    </div>
    <div style={{ fontSize: '32px', fontWeight: '800', marginBottom: '4px' }}>{value ?? '—'}</div>
    <div style={{ color: 'var(--text-secondary)', fontSize: '13px' }}>{label}</div>
  </div>
);

export default function DashboardPage() {
  const { user } = useAuth();

  const { data: openRoles } = useQuery({
    queryKey: ['roles', 'public'],
    queryFn: () => rolesApi.list({ status: 'OPEN_FOR_APPLICATIONS', size: 5 }),
  });

  const { data: myApps } = useQuery({
    queryKey: ['applications', 'my'],
    queryFn: () => applicationsApi.myApplications({ size: 5 }),
    enabled: user?.role === 'ACTOR',
  });

  const { data: myScripts } = useQuery({
    queryKey: ['scripts', 'my'],
    queryFn: () => scriptsApi.list({ size: 5 }),
    enabled: ['WRITER', 'DIRECTOR'].includes(user?.role),
  });

  return (
    <Layout>
      <div className="animate-fade-in">
        {/* Header */}
        <div style={{ marginBottom: '32px' }}>
          <h1 style={{ fontSize: '28px', fontWeight: '800', marginBottom: '8px' }}>
            Welcome back, <span className="gradient-text">{user?.name?.split(' ')[0]}</span> 👋
          </h1>
          <p style={{ color: 'var(--text-secondary)', fontSize: '15px' }}>
            {user?.role === 'ACTOR' && "Track your applications and discover new roles."}
            {user?.role === 'WRITER' && "Manage your scripts and collaborate with your team."}
            {user?.role === 'DIRECTOR' && "Review applications and make your casting decisions."}
            {user?.role === 'CASTING_COORDINATOR' && "Coordinate your auditions and schedules."}
            {user?.role === 'ADMIN' && "Platform overview and system management."}
            {user?.role === 'PRODUCER' && "Cross-production overview."}
          </p>
        </div>

        {/* Stats row */}
        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(180px, 1fr))', gap: '16px', marginBottom: '32px' }}>
          {user?.role === 'ACTOR' && [
            statCard('Applications', myApps?.length ?? 0, '📝', '#7c3aed'),
            statCard('Open Roles', openRoles?.length ?? 0, '🎭', '#4f46e5'),
          ]}
          {['WRITER', 'DIRECTOR'].includes(user?.role) && [
            statCard('My Scripts', myScripts?.length ?? 0, '📄', '#7c3aed'),
            statCard('Open Roles', openRoles?.length ?? 0, '🎭', '#4f46e5'),
          ]}
        </div>

        {/* Content grid */}
        <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '24px' }}>
          {/* Open Roles */}
          <div className="glass-card" style={{ padding: '24px' }}>
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '20px' }}>
              <h2 style={{ fontSize: '16px', fontWeight: '700' }}>Open Roles</h2>
              <a href="/roles" style={{ color: '#a78bfa', fontSize: '12px', textDecoration: 'none' }}>View all →</a>
            </div>
            {openRoles?.length === 0 && (
              <p style={{ color: 'var(--text-muted)', fontSize: '13px', textAlign: 'center', padding: '20px 0' }}>No open roles right now</p>
            )}
            {openRoles?.slice(0, 5).map(role => (
              <div key={role.id} style={{
                display: 'flex', justifyContent: 'space-between', alignItems: 'center',
                padding: '12px 0', borderBottom: '1px solid var(--border-color)',
              }}>
                <div>
                  <div style={{ fontSize: '14px', fontWeight: '600', marginBottom: '2px' }}>{role.roleName}</div>
                  <div style={{ fontSize: '12px', color: 'var(--text-muted)' }}>Script: {role.scriptTitle ?? 'Unknown'}</div>
                </div>
                <StatusBadge status={role.status} type="role" />
              </div>
            ))}
          </div>

          {/* My Activity */}
          {user?.role === 'ACTOR' && (
            <div className="glass-card" style={{ padding: '24px' }}>
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '20px' }}>
                <h2 style={{ fontSize: '16px', fontWeight: '700' }}>My Applications</h2>
                <a href="/applications" style={{ color: '#a78bfa', fontSize: '12px', textDecoration: 'none' }}>View all →</a>
              </div>
              {!myApps?.length && (
                <p style={{ color: 'var(--text-muted)', fontSize: '13px', textAlign: 'center', padding: '20px 0' }}>
                  You haven't applied to any roles yet.{' '}
                  <a href="/roles" style={{ color: '#a78bfa', textDecoration: 'none' }}>Browse roles</a>
                </p>
              )}
              {myApps?.slice(0, 5).map(app => (
                <div key={app.id} style={{
                  display: 'flex', justifyContent: 'space-between', alignItems: 'center',
                  padding: '12px 0', borderBottom: '1px solid var(--border-color)',
                }}>
                  <div>
                    <div style={{ fontSize: '14px', fontWeight: '600', marginBottom: '2px' }}>{app.roleName}</div>
                    <div style={{ fontSize: '12px', color: 'var(--text-muted)' }}>
                      Applied {new Date(app.appliedAt).toLocaleDateString()}
                    </div>
                  </div>
                  <StatusBadge status={app.status} type="application" />
                </div>
              ))}
            </div>
          )}

          {['WRITER', 'DIRECTOR'].includes(user?.role) && (
            <div className="glass-card" style={{ padding: '24px' }}>
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '20px' }}>
                <h2 style={{ fontSize: '16px', fontWeight: '700' }}>Recent Scripts</h2>
                <a href="/scripts" style={{ color: '#a78bfa', fontSize: '12px', textDecoration: 'none' }}>View all →</a>
              </div>
              {!myScripts?.length && (
                <p style={{ color: 'var(--text-muted)', fontSize: '13px', textAlign: 'center', padding: '20px 0' }}>
                  No scripts yet. <a href="/scripts" style={{ color: '#a78bfa', textDecoration: 'none' }}>Create one</a>
                </p>
              )}
              {myScripts?.slice(0, 5).map(script => (
                <div key={script.id} style={{
                  display: 'flex', justifyContent: 'space-between', alignItems: 'center',
                  padding: '12px 0', borderBottom: '1px solid var(--border-color)',
                }}>
                  <div>
                    <div style={{ fontSize: '14px', fontWeight: '600', marginBottom: '2px' }}>{script.title}</div>
                    <div style={{ fontSize: '12px', color: 'var(--text-muted)' }}>v{script.currentVersionNumber}</div>
                  </div>
                  <StatusBadge status={script.status} type="script" />
                </div>
              ))}
            </div>
          )}
        </div>
      </div>
    </Layout>
  );
}
