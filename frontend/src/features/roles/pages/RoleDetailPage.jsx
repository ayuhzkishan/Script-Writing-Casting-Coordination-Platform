import React from 'react';
import { useParams } from 'react-router-dom';
import { useQuery, useMutation } from '@tanstack/react-query';
import Layout from '../../../components/Layout';
import { rolesApi, applicationsApi } from '../../../api';
import { StatusBadge } from '../../../components/StatusBadge';
import { useAuth } from '../../../hooks/useAuth';

export default function RoleDetailPage() {
  const { roleId } = useParams();
  const { user } = useAuth();

  const { data: role, isLoading } = useQuery({
    queryKey: ['role', roleId],
    queryFn: () => rolesApi.get(roleId),
  });

  const applyMutation = useMutation({
    mutationFn: () => applicationsApi.apply(roleId, { coverNote: '' }),
    onSuccess: () => alert('Application submitted successfully!'),
    onError: (err) => alert(err?.[0]?.message ?? 'Failed to apply'),
  });

  if (isLoading) return (
    <Layout>
      <div className="skeleton" style={{ height: '400px', borderRadius: '16px' }} />
    </Layout>
  );

  if (!role) return <Layout><p>Role not found.</p></Layout>;

  return (
    <Layout>
      <div className="animate-fade-in" style={{ maxWidth: '720px' }}>
        <div className="glass-card" style={{ padding: '32px', marginBottom: '24px' }}>
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', marginBottom: '20px' }}>
            <div>
              <h1 style={{ fontSize: '26px', fontWeight: '800', marginBottom: '8px' }}>{role.roleName}</h1>
              <StatusBadge status={role.status} type="role" />
            </div>
            {user?.role === 'ACTOR' && role.status === 'OPEN_FOR_APPLICATIONS' && (
              <button
                id="apply-btn"
                className="btn-primary"
                onClick={() => applyMutation.mutate()}
                disabled={applyMutation.isPending}
                style={{ position: 'relative', zIndex: 1 }}
              >
                {applyMutation.isPending ? 'Applying...' : '✨ Apply Now'}
              </button>
            )}
          </div>

          {role.description && (
            <p style={{ color: 'var(--text-secondary)', lineHeight: '1.7', marginBottom: '20px' }}>
              {role.description}
            </p>
          )}

          <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '16px' }}>
            {role.requirements?.ageMin && (
              <div style={{ background: 'rgba(255,255,255,0.03)', borderRadius: '10px', padding: '14px' }}>
                <div style={{ fontSize: '12px', color: 'var(--text-muted)', marginBottom: '4px' }}>Age Range</div>
                <div style={{ fontWeight: '600' }}>{role.requirements.ageMin} – {role.requirements.ageMax ?? '∞'}</div>
              </div>
            )}
            {role.requirements?.genderSpecification && (
              <div style={{ background: 'rgba(255,255,255,0.03)', borderRadius: '10px', padding: '14px' }}>
                <div style={{ fontSize: '12px', color: 'var(--text-muted)', marginBottom: '4px' }}>Gender</div>
                <div style={{ fontWeight: '600' }}>{role.requirements.genderSpecification}</div>
              </div>
            )}
            {role.requirements?.sceneCount && (
              <div style={{ background: 'rgba(255,255,255,0.03)', borderRadius: '10px', padding: '14px' }}>
                <div style={{ fontSize: '12px', color: 'var(--text-muted)', marginBottom: '4px' }}>Scene Count</div>
                <div style={{ fontWeight: '600' }}>{role.requirements.sceneCount}</div>
              </div>
            )}
          </div>

          {role.requirements?.requiredSkills?.length > 0 && (
            <div style={{ marginTop: '20px' }}>
              <div style={{ fontSize: '13px', color: 'var(--text-muted)', marginBottom: '10px' }}>Required Skills</div>
              <div style={{ display: 'flex', flexWrap: 'wrap', gap: '8px' }}>
                {role.requirements.requiredSkills.map(skill => (
                  <span key={skill} style={{
                    background: 'rgba(124,58,237,0.1)', border: '1px solid rgba(124,58,237,0.2)',
                    color: '#a78bfa', borderRadius: '8px', padding: '4px 12px', fontSize: '13px',
                  }}>{skill}</span>
                ))}
              </div>
            </div>
          )}

          {role.requirements?.characterNotes && (
            <div style={{ marginTop: '20px', padding: '16px', background: 'rgba(255,255,255,0.03)', borderRadius: '10px' }}>
              <div style={{ fontSize: '12px', color: 'var(--text-muted)', marginBottom: '8px' }}>Character Notes</div>
              <p style={{ color: 'var(--text-secondary)', fontSize: '14px', lineHeight: '1.6' }}>
                {role.requirements.characterNotes}
              </p>
            </div>
          )}
        </div>
      </div>
    </Layout>
  );
}
