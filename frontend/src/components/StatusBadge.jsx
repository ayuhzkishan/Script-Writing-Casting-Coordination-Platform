import React from 'react';
import { APPLICATION_STATUS_META, ROLE_STATUS_META, SCRIPT_STATUS_META } from '../utils/constants';

export function StatusBadge({ status, type = 'application' }) {
  const meta = type === 'application'
    ? APPLICATION_STATUS_META[status]
    : type === 'role'
    ? ROLE_STATUS_META[status]
    : SCRIPT_STATUS_META[status];

  if (!meta) return null;

  return (
    <span className={`badge badge-${meta.color}`}>
      {meta.label}
    </span>
  );
}
