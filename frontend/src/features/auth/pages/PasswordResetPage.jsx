import React, { useState } from 'react';
import { Link, useSearchParams, useNavigate } from 'react-router-dom';
import apiClient from '../../../api/apiClient';

export default function PasswordResetPage() {
  const [params]    = useSearchParams();
  const navigate    = useNavigate();
  const token       = params.get('token');

  const [email, setEmail]       = useState('');
  const [password, setPassword] = useState('');
  const [confirm, setConfirm]   = useState('');
  const [status, setStatus]     = useState('idle'); // idle | loading | success | error
  const [message, setMessage]   = useState('');

  const requestReset = async (e) => {
    e.preventDefault();
    setStatus('loading');
    try {
      await apiClient.post('/auth/password-reset/request', { email });
      setStatus('success');
      setMessage('If that email exists, a reset link has been sent. Check your inbox.');
    } catch {
      setStatus('error');
      setMessage('Something went wrong. Please try again.');
    }
  };

  const confirmReset = async (e) => {
    e.preventDefault();
    if (password !== confirm) {
      setStatus('error');
      setMessage('Passwords do not match.');
      return;
    }
    setStatus('loading');
    try {
      await apiClient.post('/auth/password-reset/confirm', { token, newPassword: password });
      setStatus('success');
      setMessage('Password updated! Redirecting to login…');
      setTimeout(() => navigate('/login'), 2000);
    } catch {
      setStatus('error');
      setMessage('Invalid or expired link. Please request a new one.');
    }
  };

  return (
    <div style={{
      minHeight: '100vh', display: 'flex', alignItems: 'center', justifyContent: 'center',
      background: 'var(--bg-primary)', padding: '24px',
    }}>
      <div style={{
        width: '100%', maxWidth: '420px',
        background: 'var(--bg-secondary)', borderRadius: '16px',
        border: '1px solid var(--border)', padding: '40px',
      }}>
        <div style={{ textAlign: 'center', marginBottom: '32px' }}>
          <div style={{ fontSize: '40px', marginBottom: '8px' }}>🔑</div>
          <h1 style={{ fontSize: '22px', fontWeight: '800', color: 'var(--text-primary)', margin: 0 }}>
            {token ? 'Set New Password' : 'Reset Password'}
          </h1>
          <p style={{ color: 'var(--text-secondary)', fontSize: '14px', marginTop: '6px' }}>
            {token ? 'Enter your new password below.' : "We'll send you a reset link."}
          </p>
        </div>

        {status === 'success' ? (
          <div style={{
            padding: '16px', borderRadius: '10px',
            background: 'rgba(16,185,129,.1)', border: '1px solid rgba(16,185,129,.3)',
            color: '#10b981', textAlign: 'center', fontSize: '14px',
          }}>
            {message}
          </div>
        ) : (
          <form onSubmit={token ? confirmReset : requestReset}>
            {!token ? (
              <div style={{ marginBottom: '16px' }}>
                <label style={labelStyle}>Email address</label>
                <input
                  type="email" required value={email}
                  onChange={e => setEmail(e.target.value)}
                  placeholder="you@example.com"
                  style={inputStyle}
                />
              </div>
            ) : (
              <>
                <div style={{ marginBottom: '16px' }}>
                  <label style={labelStyle}>New password</label>
                  <input
                    type="password" required minLength={8} value={password}
                    onChange={e => setPassword(e.target.value)}
                    placeholder="At least 8 characters"
                    style={inputStyle}
                  />
                </div>
                <div style={{ marginBottom: '16px' }}>
                  <label style={labelStyle}>Confirm password</label>
                  <input
                    type="password" required value={confirm}
                    onChange={e => setConfirm(e.target.value)}
                    placeholder="Repeat password"
                    style={inputStyle}
                  />
                </div>
              </>
            )}

            {status === 'error' && (
              <div style={{
                padding: '10px 14px', borderRadius: '8px', marginBottom: '16px',
                background: 'rgba(239,68,68,.1)', border: '1px solid rgba(239,68,68,.3)',
                color: '#ef4444', fontSize: '13px',
              }}>{message}</div>
            )}

            <button type="submit" disabled={status === 'loading'} style={{
              width: '100%', padding: '12px', borderRadius: '10px', border: 'none',
              background: 'var(--accent-primary)', color: '#fff', fontSize: '15px',
              fontWeight: '700', cursor: 'pointer', opacity: status === 'loading' ? 0.6 : 1,
            }}>
              {status === 'loading' ? 'Please wait…' : token ? 'Update Password' : 'Send Reset Link'}
            </button>
          </form>
        )}

        <div style={{ textAlign: 'center', marginTop: '20px' }}>
          <Link to="/login" style={{ color: 'var(--accent-primary)', fontSize: '13px', textDecoration: 'none' }}>
            ← Back to Login
          </Link>
        </div>
      </div>
    </div>
  );
}

const labelStyle = {
  display: 'block', marginBottom: '6px',
  fontSize: '12px', fontWeight: '600', color: 'var(--text-secondary)',
};
const inputStyle = {
  width: '100%', padding: '10px 14px', borderRadius: '10px',
  border: '1px solid var(--border)', background: 'var(--bg-primary)',
  color: 'var(--text-primary)', fontSize: '14px', boxSizing: 'border-box',
  outline: 'none',
};
