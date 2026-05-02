import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import Layout from '../../../components/Layout';
import apiClient from '../../../api/apiClient';
import { roleApi } from '../api';
import { scriptApi } from '../../scripts/api';

const STATUS_META = {
  UNDEFINED:             { label: 'Undefined',   color: '#6b7280' },
  DEFINED:               { label: 'Defined',     color: '#6366f1' },
  OPEN_FOR_APPLICATIONS: { label: 'Open',        color: '#10b981' },
  CLOSED:                { label: 'Closed',      color: '#f59e0b' },
  FILLED:                { label: 'Filled ✓',    color: '#059669' },
  CANCELLED:             { label: 'Cancelled',   color: '#ef4444' },
};

const NEXT_STATUS = {
  UNDEFINED: 'DEFINED',
  DEFINED: 'OPEN_FOR_APPLICATIONS',
  OPEN_FOR_APPLICATIONS: 'CLOSED',
  CLOSED: 'OPEN_FOR_APPLICATIONS',
};

function RoleCard({ role, onTransition, onClone, onDelete }) {
  const meta = STATUS_META[role.status] || STATUS_META.UNDEFINED;
  const next = NEXT_STATUS[role.status];
  return (
    <div style={{
      background: 'var(--bg-secondary)', borderRadius: '12px',
      border: `1px solid var(--border)`, padding: '20px',
      borderLeft: `4px solid ${meta.color}`,
    }}>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', marginBottom: '8px' }}>
        <div>
          <h3 style={{ margin: 0, fontSize: '16px', fontWeight: '700', color: 'var(--text-primary)' }}>
            {role.roleName}
          </h3>
          <span style={{
            display: 'inline-block', marginTop: '4px', padding: '2px 10px', borderRadius: '20px',
            fontSize: '11px', fontWeight: '700', color: '#fff', background: meta.color,
          }}>{meta.label}</span>
        </div>
        <div style={{ display: 'flex', gap: '6px', flexShrink: 0 }}>
          <Link to={`/roles/${role.id}`} style={btnSm}>View</Link>
          {next && (
            <button style={{ ...btnSm, background: 'var(--accent-primary)', color: '#fff', border: 'none' }}
              onClick={() => onTransition(role.id, next)}>
              → {STATUS_META[next]?.label}
            </button>
          )}
          <button style={btnSm} onClick={() => onClone(role.id)} title="Clone">⎘</button>
          <button style={{ ...btnSm, borderColor: '#ef4444', color: '#ef4444' }}
            onClick={() => onDelete(role.id)} title="Delete">✕</button>
        </div>
      </div>
      <p style={{ color: 'var(--text-secondary)', fontSize: '13px', margin: '8px 0' }}>
        {role.description || 'No description provided.'}
      </p>
      <div style={{ display: 'flex', gap: '12px', flexWrap: 'wrap', marginTop: '8px' }}>
        {role.requirements?.ageMin != null && (
          <span style={metaTag}>Age {role.requirements.ageMin}–{role.requirements.ageMax}</span>
        )}
        {role.requirements?.genderSpecification && (
          <span style={metaTag}>{role.requirements.genderSpecification}</span>
        )}
        {role.requirements?.sceneCount && (
          <span style={metaTag}>{role.requirements.sceneCount} scenes</span>
        )}
      </div>
    </div>
  );
}

function RoleFormModal({ scriptId, onSave, onClose }) {
  const [form, setForm] = useState({
    roleName: '', description: '', ageMin: '', ageMax: '',
    genderSpecification: '', sceneCount: '', characterNotes: '', visibility: 'INTERNAL',
  });
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState('');
  const set = (k, v) => setForm(f => ({ ...f, [k]: v }));

  const submit = async (e) => {
    e.preventDefault();
    setSaving(true); setError('');
    try {
      await onSave({
        roleName: form.roleName, description: form.description,
        visibility: form.visibility,
        requirements: {
          ageMin: form.ageMin ? +form.ageMin : null,
          ageMax: form.ageMax ? +form.ageMax : null,
          genderSpecification: form.genderSpecification || null,
          sceneCount: form.sceneCount ? +form.sceneCount : null,
          characterNotes: form.characterNotes || null,
          requiredSkills: [],
        },
      });
      onClose();
    } catch { setError('Failed to create role. Please try again.'); }
    finally { setSaving(false); }
  };

  return (
    <div onClick={onClose} style={{
      position: 'fixed', inset: 0, background: 'rgba(0,0,0,.6)',
      display: 'flex', alignItems: 'center', justifyContent: 'center', zIndex: 1000,
    }}>
      <div onClick={e => e.stopPropagation()} style={{
        background: 'var(--bg-secondary)', borderRadius: '16px', padding: '32px',
        width: '100%', maxWidth: '520px', border: '1px solid var(--border)',
        maxHeight: '90vh', overflowY: 'auto',
      }}>
        <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: '24px' }}>
          <h2 style={{ margin: 0, fontWeight: '800' }}>Create New Role</h2>
          <button onClick={onClose} style={{ background: 'none', border: 'none', fontSize: '20px', cursor: 'pointer', color: 'var(--text-secondary)' }}>✕</button>
        </div>
        <form onSubmit={submit} style={{ display: 'flex', flexDirection: 'column', gap: '14px' }}>
          {error && <div style={{ padding: '10px', borderRadius: '8px', background: 'rgba(239,68,68,.1)', color: '#ef4444', fontSize: '13px' }}>{error}</div>}
          {[['Role Name *', 'roleName', 'text', true], ['Description', 'description', 'text', false]].map(([lbl, k, , req]) => (
            <div key={k}>
              <label style={labelSt}>{lbl}</label>
              {k === 'description'
                ? <textarea className="glass-card" value={form[k]} onChange={e => set(k, e.target.value)}
                    rows={3} style={{ width: '100%', padding: '10px', borderRadius: '8px', border: '1px solid var(--border)', background: 'var(--bg-primary)', color: 'var(--text-primary)', resize: 'vertical', boxSizing: 'border-box', fontSize: '14px' }} />
                : <input required={req} value={form[k]} onChange={e => set(k, e.target.value)}
                    style={inputSt} />
              }
            </div>
          ))}
          <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '12px' }}>
            {[['Min Age', 'ageMin'], ['Max Age', 'ageMax'], ['Gender Spec', 'genderSpecification'], ['Scene Count', 'sceneCount']].map(([lbl, k]) => (
              <div key={k}>
                <label style={labelSt}>{lbl}</label>
                <input type={k.includes('Age') || k === 'sceneCount' ? 'number' : 'text'}
                  value={form[k]} onChange={e => set(k, e.target.value)} style={inputSt} />
              </div>
            ))}
          </div>
          <div>
            <label style={labelSt}>Character Notes</label>
            <textarea value={form.characterNotes} onChange={e => set('characterNotes', e.target.value)}
              rows={2} style={{ width: '100%', padding: '10px', borderRadius: '8px', border: '1px solid var(--border)', background: 'var(--bg-primary)', color: 'var(--text-primary)', boxSizing: 'border-box', fontSize: '14px' }} />
          </div>
          <div>
            <label style={labelSt}>Visibility</label>
            <select value={form.visibility} onChange={e => set('visibility', e.target.value)} style={inputSt}>
              <option value="INTERNAL">Internal</option>
              <option value="PUBLIC">Public</option>
              <option value="INVITE_ONLY">Invite Only</option>
            </select>
          </div>
          <div style={{ display: 'flex', gap: '10px', justifyContent: 'flex-end', marginTop: '8px' }}>
            <button type="button" onClick={onClose} style={{ padding: '10px 20px', borderRadius: '8px', border: '1px solid var(--border)', background: 'transparent', color: 'var(--text-secondary)', cursor: 'pointer' }}>Cancel</button>
            <button type="submit" disabled={saving} style={{ padding: '10px 24px', borderRadius: '8px', border: 'none', background: 'var(--accent-primary)', color: '#fff', fontWeight: '700', cursor: 'pointer', opacity: saving ? 0.6 : 1 }}>
              {saving ? 'Saving…' : 'Create Role'}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}

export default function RoleManagementPage() {
  const [scripts, setScripts]         = useState([]);
  const [selectedScript, setSelected] = useState('');
  const [roles, setRoles]             = useState([]);
  const [showModal, setShowModal]     = useState(false);
  const [loading, setLoading]         = useState(false);

  useEffect(() => {
    scriptApi.list().then(d => setScripts(Array.isArray(d) ? d : d?.content || []));
  }, []);

  useEffect(() => {
    if (!selectedScript) return;
    setLoading(true);
    apiClient.get(`/scripts/${selectedScript}/roles`)
      .then(d => setRoles(Array.isArray(d) ? d : d?.content || []))
      .catch(() => setRoles([]))
      .finally(() => setLoading(false));
  }, [selectedScript]);

  const createRole = async (payload) => {
    const role = await roleApi.create(selectedScript, payload);
    setRoles(r => [role, ...r]);
  };

  const transition = async (roleId, newStatus) => {
    const updated = await roleApi.transition(roleId, newStatus);
    setRoles(r => r.map(x => x.id === roleId ? updated : x));
  };

  const clone = async (roleId) => {
    const cloned = await roleApi.clone(roleId);
    setRoles(r => [...r, cloned]);
  };

  const remove = async (roleId) => {
    if (!window.confirm('Delete this role?')) return;
    await roleApi.delete(roleId);
    setRoles(r => r.filter(x => x.id !== roleId));
  };

  return (
    <Layout>
      <div className="animate-fade-in">
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '24px' }}>
          <h1 style={{ fontSize: '26px', fontWeight: '800' }}>🎭 Role Management</h1>
          <button onClick={() => setShowModal(true)} disabled={!selectedScript}
            style={{ padding: '10px 20px', borderRadius: '10px', border: 'none', background: 'var(--accent-primary)', color: '#fff', fontWeight: '700', cursor: selectedScript ? 'pointer' : 'not-allowed', opacity: selectedScript ? 1 : 0.5 }}>
            + New Role
          </button>
        </div>

        <div className="glass-card" style={{ marginBottom: '24px', padding: '20px' }}>
          <label style={{ display: 'block', marginBottom: '8px', fontSize: '11px', fontWeight: '700', textTransform: 'uppercase', letterSpacing: '0.06em', color: 'var(--text-secondary)' }}>
            SELECT SCRIPT
          </label>
          <select value={selectedScript} onChange={e => setSelected(e.target.value)}
            style={{ width: '100%', maxWidth: '420px', padding: '10px 14px', borderRadius: '10px', border: '1px solid var(--border)', background: 'var(--bg-primary)', color: 'var(--text-primary)', fontSize: '14px' }}>
            <option value="">— Choose a script —</option>
            {scripts.map(s => <option key={s.id} value={s.id}>{s.title}</option>)}
          </select>
        </div>

        {loading && (
          <div style={{ textAlign: 'center', padding: '40px', color: 'var(--text-secondary)' }}>Loading roles…</div>
        )}

        {!loading && selectedScript && roles.length === 0 && (
          <div style={{ textAlign: 'center', padding: '60px 20px', color: 'var(--text-secondary)' }}>
            <div style={{ fontSize: '40px', marginBottom: '12px' }}>🎭</div>
            <p>No roles defined yet. Click "+ New Role" to get started.</p>
          </div>
        )}

        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(360px, 1fr))', gap: '16px' }}>
          {roles.map(r => (
            <RoleCard key={r.id} role={r}
              onTransition={transition} onClone={clone} onDelete={remove} />
          ))}
        </div>

        {showModal && (
          <RoleFormModal scriptId={selectedScript} onSave={createRole} onClose={() => setShowModal(false)} />
        )}
      </div>
    </Layout>
  );
}

const btnSm = {
  padding: '4px 10px', borderRadius: '6px', border: '1px solid var(--border)',
  background: 'transparent', color: 'var(--text-secondary)', cursor: 'pointer',
  fontSize: '12px', textDecoration: 'none', display: 'inline-block',
};
const metaTag = {
  padding: '3px 10px', borderRadius: '20px', fontSize: '11px',
  background: 'var(--bg-primary)', color: 'var(--text-secondary)',
  border: '1px solid var(--border)',
};
const labelSt = { display: 'block', marginBottom: '5px', fontSize: '12px', fontWeight: '600', color: 'var(--text-secondary)' };
const inputSt = { width: '100%', padding: '10px', borderRadius: '8px', border: '1px solid var(--border)', background: 'var(--bg-primary)', color: 'var(--text-primary)', fontSize: '14px', boxSizing: 'border-box' };
