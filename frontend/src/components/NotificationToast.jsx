import React, { useEffect, useState } from 'react';
import { useSelector } from 'react-redux';

const EVENT_ICONS = {
  APPLICATION_RECEIVED:     '📝',
  APPLICATION_SHORTLISTED:  '⭐',
  APPLICATION_REJECTED:     '❌',
  AUDITION_SCHEDULED:       '📅',
  AUDITION_RESULT_RECORDED: '🏆',
  ROLE_PUBLISHED:           '🎭',
  ROLE_FILLED:              '✅',
  SCRIPT_UPDATED:           '📄',
  FEEDBACK_PUBLISHED:       '💬',
  USER_SUSPENDED:           '⚠️',
};

const EVENT_LABELS = {
  APPLICATION_RECEIVED:     'Application received',
  APPLICATION_SHORTLISTED:  "You've been shortlisted!",
  APPLICATION_REJECTED:     'Application update',
  AUDITION_SCHEDULED:       'Audition scheduled',
  AUDITION_RESULT_RECORDED: 'Audition result recorded',
  ROLE_PUBLISHED:           'New role published',
  ROLE_FILLED:              'Role has been filled',
  SCRIPT_UPDATED:           'Script updated',
  FEEDBACK_PUBLISHED:       'Feedback ready',
  USER_SUSPENDED:           'Account status changed',
};

function Toast({ notification, onDismiss }) {
  useEffect(() => {
    const timer = setTimeout(() => onDismiss(notification.id), 5000);
    return () => clearTimeout(timer);
  }, [notification.id, onDismiss]);

  return (
    <div
      className="glass animate-fade-in"
      style={{
        display: 'flex', alignItems: 'flex-start', gap: '12px',
        padding: '14px 18px',
        borderRadius: '12px',
        borderLeft: '3px solid var(--accent-primary)',
        marginBottom: '10px',
        minWidth: '300px',
        maxWidth: '380px',
        cursor: 'pointer',
      }}
      onClick={() => onDismiss(notification.id)}
    >
      <span style={{ fontSize: '20px', flexShrink: 0 }}>
        {EVENT_ICONS[notification.eventType] ?? '🔔'}
      </span>
      <div>
        <div style={{ fontSize: '13px', fontWeight: '600', marginBottom: '2px' }}>
          {EVENT_LABELS[notification.eventType] ?? notification.eventType}
        </div>
        <div style={{ fontSize: '11px', color: 'var(--text-muted)' }}>
          Click to dismiss
        </div>
      </div>
    </div>
  );
}

export default function NotificationToast() {
  const notifications = useSelector((s) => s.notifications.items);
  const [toasts, setToasts] = useState([]);
  const shownIds = React.useRef(new Set());

  useEffect(() => {
    const latest = notifications[0];
    if (latest && !shownIds.current.has(latest.id) && latest.status === 'UNREAD') {
      shownIds.current.add(latest.id);
      setToasts((prev) => [latest, ...prev].slice(0, 5));
    }
  }, [notifications]);

  const dismiss = (id) => setToasts((prev) => prev.filter((t) => t.id !== id));

  if (!toasts.length) return null;

  return (
    <div style={{
      position: 'fixed', bottom: '24px', right: '24px',
      zIndex: 9999, display: 'flex', flexDirection: 'column-reverse',
    }}>
      {toasts.map((t) => (
        <Toast key={t.id} notification={t} onDismiss={dismiss} />
      ))}
    </div>
  );
}
