-- ============================================================
-- ScriptCast V2 — Trigram Search + Skill Taxonomy
-- ============================================================

-- Enable trigram extension for fast LIKE/ILIKE search on role names
CREATE EXTENSION IF NOT EXISTS "pg_trgm";

-- Trigram indexes on roles for full-text search
CREATE INDEX IF NOT EXISTS idx_roles_name_trgm ON roles USING gin (role_name gin_trgm_ops)
    WHERE deleted_at IS NULL;

CREATE INDEX IF NOT EXISTS idx_roles_desc_trgm ON roles USING gin (description gin_trgm_ops)
    WHERE deleted_at IS NULL;

-- ── Skill Taxonomy (controlled vocabulary for actor skills) ──
CREATE TABLE IF NOT EXISTS skill_taxonomy (
    id       VARCHAR(100) PRIMARY KEY,
    label    VARCHAR(255) NOT NULL,
    category VARCHAR(100),
    active   BOOLEAN NOT NULL DEFAULT TRUE
);

INSERT INTO skill_taxonomy (id, label, category) VALUES
    ('acting.dramatic',        'Dramatic Acting',        'Acting'),
    ('acting.comedy',          'Comedy Acting',          'Acting'),
    ('acting.improv',          'Improvisation',          'Acting'),
    ('acting.shakespeare',     'Shakespearean Acting',   'Acting'),
    ('acting.musical_theatre', 'Musical Theatre',        'Acting'),
    ('movement.dance',         'Dance',                  'Movement'),
    ('movement.stage_combat',  'Stage Combat',           'Movement'),
    ('movement.mime',          'Mime',                   'Movement'),
    ('movement.acrobatics',    'Acrobatics',             'Movement'),
    ('voice.singing',          'Singing',                'Voice'),
    ('voice.accents',          'Accents & Dialects',     'Voice'),
    ('voice.projection',       'Voice Projection',       'Voice'),
    ('voice.opera',            'Opera',                  'Voice'),
    ('language.french',        'French',                 'Languages'),
    ('language.spanish',       'Spanish',                'Languages'),
    ('language.mandarin',      'Mandarin',               'Languages'),
    ('language.arabic',        'Arabic',                 'Languages'),
    ('language.german',        'German',                 'Languages'),
    ('sport.horse_riding',     'Horse Riding',           'Sport & Stunts'),
    ('sport.swimming',         'Swimming',               'Sport & Stunts'),
    ('sport.martial_arts',     'Martial Arts',           'Sport & Stunts'),
    ('sport.gymnastics',       'Gymnastics',             'Sport & Stunts'),
    ('tech.motion_capture',    'Motion Capture',         'Technical'),
    ('tech.wire_work',         'Wire Work',              'Technical'),
    ('tech.puppetry',          'Puppetry',               'Technical')
ON CONFLICT (id) DO NOTHING;

-- ── Additional performance indexes ───────────────────────────
-- Fast lookup for re-casting flow (reopen_flag queries)
CREATE INDEX IF NOT EXISTS idx_applications_reopen
    ON applications (reopen_flag, role_id)
    WHERE reopen_flag = TRUE AND deleted_at IS NULL;

-- Fast unread notification count per user
CREATE INDEX IF NOT EXISTS idx_notifications_unread
    ON notifications (recipient_id, status)
    WHERE status = 'UNREAD' AND deleted_at IS NULL;

-- Fast email retry query
CREATE INDEX IF NOT EXISTS idx_notifications_email_failed
    ON notifications (email_status)
    WHERE email_status = 'FAILED';
