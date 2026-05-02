import React from 'react';
import Layout from '../../../components/Layout';
import { useQuery, useMutation } from '@tanstack/react-query';
import { notificationsApi } from '../../../api';
import { useDispatch } from 'react-redux';
import { markAllRead, markRead } from '../slice';

export default function NotificationsPage() {
  const dispatch = useDispatch();
  const { data: notifications, isLoading, refetch } = useQuery({
    queryKey: ['notifications'],
    queryFn: () => notificationsApi.list({ size: 50 }),
  });

  const markAllMut = useMutation({
    mutationFn: () => notificationsApi.markAllRead(),
    onSuccess: () => { dispatch(markAllRead()); refetch(); },
  });

  return (
    <Layout>
      <div className="animate-fade-in">
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '24px' }}>
          <h1 style={{ fontSize: '26px', fontWeight: '800' }}>Notifications</h1>
          <button onClick={() => markAllMut.mutate()} className="btn-secondary" style={{ fontSize: '13px' }}>
            Mark all read
          </button>
        </div>

        {isLoading && (
          <div style={{ display: 'flex', flexDirection: 'column', gap: '8px' }}>
            {[...Array(5)].map((_, i) => <div key={i} className="skeleton" style={{ height: '72px' }} />)}
          </div>
        )}

        {!isLoading && !notifications?.length && (
          <div className="glass-card" style={{ padding: '48px', textAlign: 'center' }}>
            <div style={{ fontSize: '48px', marginBottom: '16px' }}>🔔</div>
            <p style={{ color: 'var(--text-muted)' }}>You're all caught up!</p>
          </div>
        )}

        <div style={{ display: 'flex', flexDirection: 'column', gap: '8px' }}>
          {notifications?.map(notif => (
            <div
              key={notif.id}
              className="glass-card"
              style={{
                padding: '16px 20px',
                display: 'flex', gap: '14px', alignItems: 'flex-start',
                opacity: notif.status === 'READ' ? 0.6 : 1,
                borderLeftColor: notif.status === 'UNREAD' ? 'var(--accent-primary)' : 'transparent',
                borderLeftWidth: '3px',
                borderLeftStyle: 'solid',
              }}
            >
              <div style={{ flex: 1 }}>
                <div style={{ fontSize: '14px', fontWeight: notif.status === 'UNREAD' ? '600' : '400', marginBottom: '4px' }}>
                  {notif.eventType?.replace(/_/g, ' ')}
                </div>
                <div style={{ fontSize: '12px', color: 'var(--text-muted)' }}>
                  {new Date(notif.createdAt).toLocaleString()}
                </div>
              </div>
              {notif.status === 'UNREAD' && (
                <div style={{ width: '8px', height: '8px', borderRadius: '50%', background: '#7c3aed', flexShrink: 0, marginTop: '4px' }} />
              )}
            </div>
          ))}
        </div>
      </div>
    </Layout>
  );
}
