import React, { useEffect, useState, useCallback } from 'react';
import { useParams, useNavigate } from 'react-router-dom';
import { useEditor, EditorContent } from '@tiptap/react';
import StarterKit from '@tiptap/starter-kit';
import Placeholder from '@tiptap/extension-placeholder';
import { scriptApi } from '../api';
import '../../../styles/editor.css';

const STATUS_FLOW = ['DRAFT', 'UNDER_REVIEW', 'PUBLISHED', 'ARCHIVED'];
const STATUS_COLORS = {
  DRAFT: '#6366f1', UNDER_REVIEW: '#f59e0b',
  PUBLISHED: '#10b981', ARCHIVED: '#6b7280',
};

function MenuBar({ editor, onSave, onExportPdf, saving, script }) {
  if (!editor) return null;
  return (
    <div className="editor-menubar">
      <div className="editor-tools">
        <button className={editor.isActive('bold') ? 'active' : ''}
          onClick={() => editor.chain().focus().toggleBold().run()} title="Bold">B</button>
        <button className={editor.isActive('italic') ? 'active' : ''}
          onClick={() => editor.chain().focus().toggleItalic().run()} title="Italic">I</button>
        <button className={editor.isActive('heading', { level: 1 }) ? 'active' : ''}
          onClick={() => editor.chain().focus().toggleHeading({ level: 1 }).run()} title="Scene">H1</button>
        <button className={editor.isActive('heading', { level: 2 }) ? 'active' : ''}
          onClick={() => editor.chain().focus().toggleHeading({ level: 2 }).run()} title="Action">H2</button>
        <button className={editor.isActive('bulletList') ? 'active' : ''}
          onClick={() => editor.chain().focus().toggleBulletList().run()} title="List">☰</button>
        <span className="divider" />
        <button onClick={() => editor.chain().focus().undo().run()} title="Undo">↩</button>
        <button onClick={() => editor.chain().focus().redo().run()} title="Redo">↪</button>
      </div>
      <div className="editor-actions">
        {script && (
          <span className="status-badge" style={{ background: STATUS_COLORS[script.status] }}>
            {script.status}
          </span>
        )}
        <button className="btn-ghost" onClick={onExportPdf} title="Export PDF">⬇ PDF</button>
        <button className="btn-primary" onClick={onSave} disabled={saving}>
          {saving ? 'Saving…' : '💾 Save'}
        </button>
      </div>
    </div>
  );
}

export default function ScriptEditorPage() {
  const { scriptId } = useParams();
  const navigate = useNavigate();
  const isNew = !scriptId || scriptId === 'new';

  const [script, setScript] = useState(null);
  const [title, setTitle] = useState('');
  const [commitMessage, setCommitMessage] = useState('');
  const [saving, setSaving] = useState(false);
  const [loading, setLoading] = useState(!isNew);
  const [error, setError] = useState(null);
  const [lastSaved, setLastSaved] = useState(null);
  const [versionHistory, setVersionHistory] = useState([]);
  const [showHistory, setShowHistory] = useState(false);

  const editor = useEditor({
    extensions: [
      StarterKit,
      Placeholder.configure({ placeholder: 'Begin your screenplay…' }),
    ],
    content: '',
  });

  // Load existing script
  useEffect(() => {
    if (isNew || !editor) return;
    setLoading(true);
    scriptApi.get(scriptId)
      .then(s => {
        setScript(s);
        setTitle(s.title);
        editor.commands.setContent(s.content || '');
      })
      .catch(() => setError('Failed to load script.'))
      .finally(() => setLoading(false));
  }, [scriptId, isNew, editor]);

  const handleSave = useCallback(async () => {
    setSaving(true);
    setError(null);
    const content = editor.getHTML();
    try {
      if (isNew) {
        const created = await scriptApi.create({ title: title || 'Untitled', content });
        navigate(`/scripts/${created.id}/edit`, { replace: true });
      } else {
        const updated = await scriptApi.update(scriptId, { title, content, commitMessage });
        setScript(updated);
        setLastSaved(new Date().toLocaleTimeString());
      }
    } catch {
      setError('Failed to save. Please try again.');
    } finally {
      setSaving(false);
    }
  }, [editor, isNew, title, scriptId, commitMessage, navigate]);

  // Autosave every 30s
  useEffect(() => {
    if (isNew) return;
    const t = setInterval(handleSave, 30_000);
    return () => clearInterval(t);
  }, [handleSave, isNew]);

  const handleExportPdf = async () => {
    if (isNew) return alert('Save the script first to export PDF.');
    try {
      const blob = await scriptApi.exportPdf(scriptId);
      const url = URL.createObjectURL(blob);
      const a = document.createElement('a');
      a.href = url; a.download = `script-${scriptId}.pdf`;
      a.click(); URL.revokeObjectURL(url);
    } catch { setError('PDF export failed.'); }
  };

  if (loading) return (
    <div className="editor-loading">
      <div className="spinner" />
      <span>Loading script…</span>
    </div>
  );

  return (
    <div className="editor-layout">
      {/* Sidebar */}
      <aside className="editor-sidebar">
        <div className="sidebar-section">
          <h3>Script Details</h3>
          <label>Title</label>
          <input className="input" value={title}
            onChange={e => setTitle(e.target.value)} placeholder="Untitled Script" />
          <label style={{ marginTop: '12px' }}>Version Note</label>
          <input className="input" value={commitMessage}
            onChange={e => setCommitMessage(e.target.value)}
            placeholder="What changed?" />
        </div>

        {script && (
          <div className="sidebar-section">
            <h3>Status</h3>
            {STATUS_FLOW.map(s => (
              <button key={s}
                className={`status-btn ${script.status === s ? 'active' : ''}`}
                style={{ '--color': STATUS_COLORS[s] }}
                onClick={() => scriptApi.status(scriptId, s).then(setScript)}>
                {s}
              </button>
            ))}
          </div>
        )}

        <div className="sidebar-section">
          <button className="btn-ghost full" onClick={() => setShowHistory(!showHistory)}>
            📋 {showHistory ? 'Hide' : 'Show'} History
          </button>
          {showHistory && (
            <div className="version-list">
              {script?.currentVersionNumber ?
                Array.from({ length: script.currentVersionNumber }, (_, i) => i + 1).reverse().map(v => (
                  <div key={v} className="version-item">
                    <span>v{v}</span>
                    <button onClick={() => scriptApi.revert(scriptId, v).then(() => window.location.reload())}>
                      Revert
                    </button>
                  </div>
                )) : <p style={{ color: 'var(--text-muted)', fontSize: '12px' }}>No versions yet.</p>
              }
            </div>
          )}
        </div>
      </aside>

      {/* Editor area */}
      <main className="editor-main">
        <MenuBar editor={editor} onSave={handleSave} onExportPdf={handleExportPdf}
          saving={saving} script={script} />
        {error && <div className="editor-error">{error}</div>}
        {lastSaved && <div className="autosave-badge">✓ Autosaved at {lastSaved}</div>}
        <div className="editor-canvas">
          <EditorContent editor={editor} className="tiptap-editor" />
        </div>
      </main>
    </div>
  );
}
