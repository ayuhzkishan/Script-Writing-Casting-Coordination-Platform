import React, { useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import Layout from '../../../components/Layout';
import { rolesApi } from '../../../api';
import { StatusBadge } from '../../../components/StatusBadge';
import { Link } from 'react-router-dom';

export default function RolesPage() {
  const [search, setSearch] = useState('');

  const { data: roles, isLoading } = useQuery({
    queryKey: ['roles', 'public', search],
    queryFn: () => rolesApi.list({ status: 'OPEN_FOR_APPLICATIONS', size: 50 }),
  });

  const filtered = roles?.filter(r =>
    r.roleName?.toLowerCase().includes(search.toLowerCase()) ||
    r.description?.toLowerCase().includes(search.toLowerCase())
  ) ?? [];

  return (
    <Layout>
      <div className="animate-fade-in">
        <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', marginBottom: '28px' }}>
          <div>
            <h1 style={{ fontSize: '26px', fontWeight: '800', marginBottom: '6px' }}>Open Roles</h1>
            <p style={{ color: 'var(--text-secondary)', fontSize: '14px' }}>
              {filtered.length} roles available
            </p>
          </div>
        </div>

        <div style={{ marginBottom: '20px' }}>
          <input
            className="input-field"
            placeholder="🔍 Search roles..."
            value={search}
            onChange={e => setSearch(e.target.value)}
            style={{ maxWidth: '400px' }}
          />
        </div>

        {isLoading && (
          <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(300px, 1fr))', gap: '16px' }}>
            {[...Array(6)].map((_, i) => (
              <div key={i} className="skeleton" style={{ height: '160px' }} />
            ))}
          </div>
        )}

        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(300px, 1fr))', gap: '16px' }}>
          {filtered.map(role => (
            <Link key={role.id} to={`/roles/${role.id}`} style={{ textDecoration: 'none' }}>
              <div className="glass-card" style={{ padding: '20px' }}>
                <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: '12px' }}>
                  <StatusBadge status={role.status} type="role" />
                  {role.requirements?.ageMin && (
                    <span style={{ fontSize: '12px', color: 'var(--text-muted)' }}>
                      Age {role.requirements.ageMin}–{role.requirements.ageMax ?? '∞'}
                    </span>
                  )}
                </div>
                <h3 style={{ fontSize: '16px', fontWeight: '700', marginBottom: '6px' }}>{role.roleName}</h3>
                {role.description && (
                  <p style={{ color: 'var(--text-secondary)', fontSize: '13px', lineHeight: '1.5',
                    overflow: 'hidden', display: '-webkit-box', WebkitLineClamp: 2, WebkitBoxOrient: 'vertical' }}>
                    {role.description}
                  </p>
                )}
                {role.requirements?.requiredSkills?.length > 0 && (
                  <div style={{ marginTop: '12px', display: 'flex', flexWrap: 'wrap', gap: '6px' }}>
                    {role.requirements.requiredSkills.slice(0, 3).map(skill => (
                      <span key={skill} style={{
                        background: 'rgba(124,58,237,0.1)',
                        border: '1px solid rgba(124,58,237,0.2)',
                        color: '#a78bfa',
                        borderRadius: '6px', padding: '2px 8px',
                        fontSize: '11px',
                      }}>{skill}</span>
                    ))}
                  </div>
                )}
              </div>
            </Link>
          ))}
        </div>

        {!isLoading && filtered.length === 0 && (
          <div style={{ textAlign: 'center', padding: '64px', color: 'var(--text-muted)' }}>
            <div style={{ fontSize: '48px', marginBottom: '16px' }}>🔭</div>
            <p>No roles match your search.</p>
          </div>
        )}
      </div>
    </Layout>
  );
}
