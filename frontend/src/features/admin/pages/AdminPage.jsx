import React, { useState, useEffect } from 'react';
import Layout from '../../../components/Layout';
import { adminApi } from '../api';

const STATUS_COLORS = {
  ACTIVE: '#10b981', SUSPENDED: '#f59e0b',
  DEACTIVATED: '#ef4444', PENDING_VERIFICATION: '#6366f1',
};

export default function AdminPage() {
  const [tab, setTab]           = useState('users');
  const [users, setUsers]       = useState([]);
  const [auditLog, setAuditLog] = useState([]);
  const [loading, setLoading]   = useState(false);
  const [page, setPage]         = useState(0);
  const [total, setTotal]       = useState(0);
  const PAGE_SIZE = 20;

  useEffect(() => {
    setLoading(true);
    const promise = tab === 'users'
      ? adminApi.users({ page, size: PAGE_SIZE })
          .then(d => { setUsers(Array.isArray(d) ? d : d?.content || []); setTotal(d?.totalElements || 0); })
      : adminApi.auditLog({ page, size: PAGE_SIZE })
          .then(d => { setAuditLog(Array.isArray(d) ? d : d?.content || []); setTotal(d?.totalElements || 0); });
    promise.finally(() => setLoading(false));
  }, [tab, page]);

  const changeStatus = async (id, status) => {
    if (!window.confirm(`Change user status to ${status}?`)) return;
    const updated = await adminApi.changeStatus(id, status, 'Admin action');
    setUsers(u => u.map(x => x.id === id ? { ...x, status: updated.status } : x));
  };

  const deleteUser = async (id) => {
    if (!window.confirm('Soft-delete this user? They can be reinstated.')) return;
    await adminApi.deleteUser(id);
    setUsers(u => u.filter(x => x.id !== id));
  };

  return (
    <Layout>
      <div className="animate-fade-in">
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '24px' }}>
          <h1 style={{ fontSize: '26px', fontWeight: '800' }}>⚙️ Admin Panel</h1>
          <span style={{ color: 'var(--text-secondary)', fontSize: '14px' }}>
            {total} {tab === 'users' ? 'users' : 'entries'}
          </span>
        </div>

        {/* Tabs */}
        <div style={{ display: 'flex', gap: '8px', marginBottom: '20px' }}>
          {['users', 'audit'].map(t => (
            <button key={t}
              onClick={() => { setTab(t); setPage(0); }}
              style={{
                padding: '8px 20px', borderRadius: '8px', border: 'none', cursor: 'pointer',
                background: tab === t ? 'var(--accent-primary)' : 'var(--bg-secondary)',
                color: tab === t ? '#fff' : 'var(--text-secondary)',
                fontWeight: 600, transition: 'all .2s',
              }}>
              {t === 'users' ? '👥 Users' : '📋 Audit Log'}
            </button>
          ))}
        </div>

        <div className="glass-card" style={{ padding: 0, overflow: 'hidden' }}>
          {loading ? (
            <div style={{ padding: '48px', textAlign: 'center', color: 'var(--text-secondary)' }}>
              Loading…
            </div>
          ) : (
            <div style={{ overflowX: 'auto' }}>
              <table style={{ width: '100%', borderCollapse: 'collapse' }}>
                <thead>
                  <tr style={{ borderBottom: '1px solid var(--border)' }}>
                    {tab === 'users'
                      ? ['Name', 'Email', 'Role', 'Status', 'Actions'].map(h => (
                          <th key={h} style={{ padding: '12px 16px', textAlign: 'left', fontSize: '11px',
                            fontWeight: 700, letterSpacing: '0.06em', textTransform: 'uppercase',
                            color: 'var(--text-secondary)' }}>{h}</th>
                        ))
                      : ['Time', 'Actor', 'Entity', 'Action', 'Detail'].map(h => (
                          <th key={h} style={{ padding: '12px 16px', textAlign: 'left', fontSize: '11px',
                            fontWeight: 700, letterSpacing: '0.06em', textTransform: 'uppercase',
                            color: 'var(--text-secondary)' }}>{h}</th>
                        ))
                    }
                  </tr>
                </thead>
                <tbody>
                  {tab === 'users' ? users.map(u => (
                    <tr key={u.id} style={{ borderBottom: '1px solid var(--border)', transition: 'background .15s' }}
                      onMouseEnter={e => e.currentTarget.style.background = 'var(--bg-secondary)'}
                      onMouseLeave={e => e.currentTarget.style.background = 'transparent'}>
                      <td style={{ padding: '12px 16px', fontWeight: 600 }}>{u.name}</td>
                      <td style={{ padding: '12px 16px', fontSize: '13px', color: 'var(--text-secondary)' }}>{u.email}</td>
                      <td style={{ padding: '12px 16px' }}>
                        <span style={{ padding: '3px 10px', borderRadius: '20px', fontSize: '11px',
                          fontWeight: 700, background: 'var(--bg-secondary)', color: 'var(--accent-primary)' }}>
                          {u.role}
                        </span>
                      </td>
                      <td style={{ padding: '12px 16px' }}>
                        <span style={{ display: 'inline-flex', alignItems: 'center', gap: '6px', fontSize: '13px' }}>
                          <span style={{ width: '8px', height: '8px', borderRadius: '50%',
                            background: STATUS_COLORS[u.status] || '#999', flexShrink: 0 }} />
                          {u.status}
                        </span>
                      </td>
                      <td style={{ padding: '12px 16px' }}>
                        <div style={{ display: 'flex', gap: '6px' }}>
                          {u.status !== 'SUSPENDED' && (
                            <button onClick={() => changeStatus(u.id, 'SUSPENDED')}
                              style={{ padding: '4px 10px', borderRadius: '6px', border: '1px solid #f59e0b',
                                color: '#f59e0b', background: 'transparent', cursor: 'pointer', fontSize: '12px' }}>
                              Suspend
                            </button>
                          )}
                          {u.status === 'SUSPENDED' && (
                            <button onClick={() => changeStatus(u.id, 'ACTIVE')}
                              style={{ padding: '4px 10px', borderRadius: '6px', border: '1px solid #10b981',
                                color: '#10b981', background: 'transparent', cursor: 'pointer', fontSize: '12px' }}>
                              Reinstate
                            </button>
                          )}
                          <button onClick={() => deleteUser(u.id)}
                            style={{ padding: '4px 10px', borderRadius: '6px', border: '1px solid #ef4444',
                              color: '#ef4444', background: 'transparent', cursor: 'pointer', fontSize: '12px' }}>
                            Delete
                          </button>
                        </div>
                      </td>
                    </tr>
                  )) : auditLog.map(e => (
                    <tr key={e.id} style={{ borderBottom: '1px solid var(--border)' }}>
                      <td style={{ padding: '10px 16px', fontSize: '12px', color: 'var(--text-secondary)' }}>
                        {new Date(e.timestamp).toLocaleString()}
                      </td>
                      <td style={{ padding: '10px 16px', fontSize: '12px', fontFamily: 'monospace' }}>
                        {e.actorId?.slice(0, 8)}…
                      </td>
                      <td style={{ padding: '10px 16px' }}>
                        <span style={{ padding: '2px 8px', borderRadius: '12px', fontSize: '11px',
                          background: 'var(--bg-secondary)', color: 'var(--text-secondary)' }}>
                          {e.entityType}
                        </span>
                      </td>
                      <td style={{ padding: '10px 16px', color: '#6366f1', fontWeight: 700, fontSize: '13px' }}>
                        {e.action}
                      </td>
                      <td style={{ padding: '10px 16px', fontSize: '12px', color: 'var(--text-secondary)',
                        maxWidth: '280px', overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' }}>
                        {e.after || '—'}
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}

          {/* Pagination */}
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center',
            padding: '12px 16px', borderTop: '1px solid var(--border)' }}>
            <button disabled={page === 0} onClick={() => setPage(p => p - 1)}
              style={{ padding: '6px 14px', borderRadius: '7px', border: '1px solid var(--border)',
                background: 'transparent', color: 'var(--text-secondary)', cursor: 'pointer',
                opacity: page === 0 ? 0.4 : 1 }}>← Prev</button>
            <span style={{ fontSize: '13px', color: 'var(--text-secondary)' }}>
              Page {page + 1} of {Math.max(1, Math.ceil(total / PAGE_SIZE))}
            </span>
            <button disabled={(page + 1) * PAGE_SIZE >= total} onClick={() => setPage(p => p + 1)}
              style={{ padding: '6px 14px', borderRadius: '7px', border: '1px solid var(--border)',
                background: 'transparent', color: 'var(--text-secondary)', cursor: 'pointer',
                opacity: (page + 1) * PAGE_SIZE >= total ? 0.4 : 1 }}>Next →</button>
          </div>
        </div>
      </div>
    </Layout>
  );
}
