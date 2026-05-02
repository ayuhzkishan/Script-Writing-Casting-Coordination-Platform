import React, { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { authApi } from '../../../api';

const roles = [
  { value: 'ACTOR', label: '🎭 Actor' },
  { value: 'WRITER', label: '✍️ Writer' },
  { value: 'DIRECTOR', label: '🎬 Director' },
  { value: 'CASTING_COORDINATOR', label: '📋 Casting Coordinator' },
];

const registerSchema = z.object({
  name: z.string().min(2, 'Name must be at least 2 characters'),
  email: z.string().email('Enter a valid email'),
  password: z.string().min(8, 'Password must be at least 8 characters'),
  role: z.enum(['ACTOR', 'WRITER', 'DIRECTOR', 'CASTING_COORDINATOR']),
});

export default function RegisterPage() {
  const navigate = useNavigate();
  const [error, setError] = useState(null);
  const [success, setSuccess] = useState(false);
  const [loading, setLoading] = useState(false);

  const { register, handleSubmit, formState: { errors } } = useForm({
    resolver: zodResolver(registerSchema),
    defaultValues: { role: 'ACTOR' },
  });

  const onSubmit = async (data) => {
    setLoading(true);
    setError(null);
    try {
      await authApi.register(data);
      setSuccess(true);
    } catch (errs) {
      setError(errs?.[0]?.message ?? 'Registration failed. Please try again.');
    } finally {
      setLoading(false);
    }
  };

  if (success) {
    return (
      <div style={{ minHeight: '100vh', display: 'flex', alignItems: 'center', justifyContent: 'center', background: 'var(--bg-primary)' }}>
        <div className="glass-card animate-fade-in" style={{ maxWidth: '420px', padding: '40px', textAlign: 'center' }}>
          <div style={{ fontSize: '48px', marginBottom: '16px' }}>✉️</div>
          <h2 style={{ fontSize: '22px', fontWeight: '700', marginBottom: '8px' }}>Check your email</h2>
          <p style={{ color: 'var(--text-secondary)', marginBottom: '24px' }}>
            We sent a verification link. Please check your inbox and verify your account before logging in.
          </p>
          <Link to="/login" className="btn-primary" style={{ display: 'inline-block', textDecoration: 'none', padding: '12px 24px' }}>
            Go to Login
          </Link>
        </div>
      </div>
    );
  }

  return (
    <div style={{
      minHeight: '100vh',
      display: 'flex',
      alignItems: 'center',
      justifyContent: 'center',
      background: 'radial-gradient(ellipse at top right, rgba(79,70,229,0.15) 0%, transparent 50%), var(--bg-primary)',
    }}>
      <div className="glass-card animate-fade-in" style={{ width: '100%', maxWidth: '460px', padding: '40px', margin: '16px' }}>
        <div style={{ textAlign: 'center', marginBottom: '32px' }}>
          <div style={{
            width: '56px', height: '56px',
            background: 'linear-gradient(135deg, #7c3aed, #4f46e5)',
            borderRadius: '14px',
            display: 'flex', alignItems: 'center', justifyContent: 'center',
            margin: '0 auto 16px', fontSize: '24px',
            boxShadow: '0 8px 24px rgba(124,58,237,0.4)',
          }}>
            🎬
          </div>
          <h1 className="gradient-text" style={{ fontSize: '28px', fontWeight: '800', marginBottom: '8px' }}>Join ScriptCast</h1>
          <p style={{ color: 'var(--text-secondary)', fontSize: '14px' }}>Create your account</p>
        </div>

        <form onSubmit={handleSubmit(onSubmit)}>
          {[
            { id: 'reg-name', label: 'Full Name', name: 'name', type: 'text', placeholder: 'Jane Smith' },
            { id: 'reg-email', label: 'Email', name: 'email', type: 'email', placeholder: 'jane@example.com' },
            { id: 'reg-password', label: 'Password', name: 'password', type: 'password', placeholder: '8+ characters' },
          ].map(({ id, label, name, type, placeholder }) => (
            <div key={name} style={{ marginBottom: '16px' }}>
              <label style={{ display: 'block', marginBottom: '6px', color: 'var(--text-secondary)', fontSize: '13px', fontWeight: '500' }}>
                {label}
              </label>
              <input id={id} type={type} className="input-field" placeholder={placeholder} {...register(name)} />
              {errors[name] && <p style={{ color: 'var(--error)', fontSize: '12px', marginTop: '4px' }}>{errors[name].message}</p>}
            </div>
          ))}

          <div style={{ marginBottom: '24px' }}>
            <label style={{ display: 'block', marginBottom: '8px', color: 'var(--text-secondary)', fontSize: '13px', fontWeight: '500' }}>
              I am a...
            </label>
            <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '8px' }}>
              {roles.map(({ value, label }) => (
                <label key={value} style={{
                  display: 'flex', alignItems: 'center', gap: '8px',
                  padding: '10px 14px', borderRadius: '10px',
                  border: '1px solid var(--border-color)',
                  cursor: 'pointer', fontSize: '13px',
                  transition: 'all 0.2s',
                }}>
                  <input type="radio" value={value} {...register('role')} style={{ accentColor: '#7c3aed' }} />
                  {label}
                </label>
              ))}
            </div>
            {errors.role && <p style={{ color: 'var(--error)', fontSize: '12px', marginTop: '4px' }}>{errors.role.message}</p>}
          </div>

          {error && (
            <div style={{ background: 'rgba(239,68,68,0.1)', border: '1px solid rgba(239,68,68,0.3)', borderRadius: '8px', padding: '12px', marginBottom: '16px', color: '#f87171', fontSize: '13px' }}>
              {error}
            </div>
          )}

          <button id="register-submit" type="submit" className="btn-primary" disabled={loading} style={{ width: '100%', padding: '13px', fontSize: '15px', position: 'relative', zIndex: 1 }}>
            {loading ? 'Creating account...' : 'Create Account'}
          </button>
        </form>

        <p style={{ textAlign: 'center', marginTop: '20px', color: 'var(--text-secondary)', fontSize: '13px' }}>
          Already have an account?{' '}
          <Link to="/login" style={{ color: '#a78bfa', textDecoration: 'none', fontWeight: '600' }}>Sign in</Link>
        </p>
      </div>
    </div>
  );
}
