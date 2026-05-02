import React from 'react';
import { Link, useNavigate, useLocation } from 'react-router-dom';
import { useDispatch, useSelector } from 'react-redux';
import { clearCredentials } from '../features/auth/slice';
import { authApi } from '../api';
import { useAuth } from '../hooks/useAuth';

const navItems = [
  { path: '/dashboard',    label: 'Dashboard',    icon: '⊞',  roles: null },
  { path: '/scripts',      label: 'Scripts',      icon: '📄',  roles: ['WRITER', 'DIRECTOR', 'ADMIN', 'PRODUCER'] },
  { path: '/scripts/new',  label: 'New Script',   icon: '✏️',  roles: ['WRITER', 'DIRECTOR', 'ADMIN'] },
  { path: '/roles',        label: 'Browse Roles', icon: '🎭',  roles: null },
  { path: '/roles/manage', label: 'Manage Roles', icon: '🎬',  roles: ['DIRECTOR', 'CASTING_COORDINATOR', 'ADMIN'] },
  { path: '/applications', label: 'Applications', icon: '📝',  roles: null },
  { path: '/profile',      label: 'My Profile',   icon: '👤',  roles: ['ACTOR'] },
  { path: '/notifications',label: 'Notifications',icon: '🔔',  roles: null },
  { path: '/admin',        label: 'Admin',         icon: '⚙️', roles: ['ADMIN'] },
];

export default function Layout({ children }) {
  const { user } = useAuth();
  const dispatch = useDispatch();
  const navigate = useNavigate();
  const location = useLocation();
  const unreadCount = useSelector(s => s.notifications.unreadCount);

  const handleLogout = async () => {
    try { await authApi.logout(); } catch (_) {}
    dispatch(clearCredentials());
    navigate('/login');
  };

  const visibleNav = navItems.filter(item =>
    !item.roles || item.roles.includes(user?.role)
  );

  return (
    <div style={{ display: 'flex', minHeight: '100vh' }}>
      {/* Sidebar */}
      <aside style={{
        width: '240px', flexShrink: 0,
        background: 'var(--bg-secondary)',
        borderRight: '1px solid var(--border-color)',
        display: 'flex', flexDirection: 'column',
        padding: '24px 16px',
        position: 'fixed', top: 0, bottom: 0, left: 0, zIndex: 50,
      }}>
        {/* Logo */}
        <div style={{ display: 'flex', alignItems: 'center', gap: '10px', marginBottom: '32px', padding: '0 8px' }}>
          <div style={{
            width: '36px', height: '36px',
            background: 'linear-gradient(135deg, #7c3aed, #4f46e5)',
            borderRadius: '10px',
            display: 'flex', alignItems: 'center', justifyContent: 'center',
            fontSize: '18px', boxShadow: '0 4px 12px rgba(124,58,237,0.4)',
          }}>🎬</div>
          <span style={{ fontWeight: '800', fontSize: '18px' }} className="gradient-text">ScriptCast</span>
        </div>

        {/* Nav */}
        <nav style={{ flex: 1 }}>
          {visibleNav.map(({ path, label, icon }) => {
            const active = location.pathname === path || location.pathname.startsWith(path + '/');
            return (
              <Link
                key={path}
                to={path}
                style={{
                  display: 'flex', alignItems: 'center', gap: '10px',
                  padding: '10px 12px', borderRadius: '10px',
                  marginBottom: '4px',
                  textDecoration: 'none',
                  color: active ? 'var(--text-primary)' : 'var(--text-secondary)',
                  background: active ? 'rgba(124,58,237,0.15)' : 'transparent',
                  border: active ? '1px solid rgba(124,58,237,0.3)' : '1px solid transparent',
                  fontSize: '14px', fontWeight: active ? '600' : '400',
                  transition: 'all 0.2s',
                  position: 'relative',
                }}
              >
                <span>{icon}</span>
                <span>{label}</span>
                {path === '/notifications' && unreadCount > 0 && (
                  <span style={{
                    marginLeft: 'auto',
                    background: '#7c3aed', color: 'white',
                    borderRadius: '999px', padding: '1px 7px',
                    fontSize: '11px', fontWeight: '700',
                  }}>{unreadCount}</span>
                )}
              </Link>
            );
          })}
        </nav>

        {/* User info */}
        <div style={{
          borderTop: '1px solid var(--border-color)',
          paddingTop: '16px',
          marginTop: '16px',
        }}>
          <div style={{ display: 'flex', alignItems: 'center', gap: '10px', marginBottom: '12px', padding: '0 4px' }}>
            <div style={{
              width: '36px', height: '36px',
              background: 'linear-gradient(135deg, #4f46e5, #7c3aed)',
              borderRadius: '50%',
              display: 'flex', alignItems: 'center', justifyContent: 'center',
              fontSize: '14px', fontWeight: '700', color: 'white',
              flexShrink: 0,
            }}>
              {user?.name?.[0]?.toUpperCase()}
            </div>
            <div style={{ overflow: 'hidden' }}>
              <div style={{ fontSize: '13px', fontWeight: '600', overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' }}>
                {user?.name}
              </div>
              <div style={{ fontSize: '11px', color: 'var(--text-muted)' }}>{user?.role}</div>
            </div>
          </div>
          <button onClick={handleLogout} className="btn-secondary" style={{ width: '100%', fontSize: '13px', padding: '8px' }}>
            Sign Out
          </button>
        </div>
      </aside>

      {/* Main content */}
      <main style={{ marginLeft: '240px', flex: 1, padding: '32px', minHeight: '100vh' }}>
        {children}
      </main>
    </div>
  );
}
