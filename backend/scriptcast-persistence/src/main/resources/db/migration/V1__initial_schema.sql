-- V1__initial_schema.sql
-- ScriptCast Initial Database Schema
-- All timestamps stored as TIMESTAMP WITH TIME ZONE (UTC)

CREATE EXTENSION IF NOT EXISTS "pgcrypto";

-- ============================================================
-- USERS
-- ============================================================
CREATE TABLE users (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    email VARCHAR(255) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    name VARCHAR(255) NOT NULL,
    role VARCHAR(50) NOT NULL,
    status VARCHAR(50) NOT NULL DEFAULT 'PENDING_VERIFICATION',
    email_verification_token VARCHAR(255),
    refresh_token_hash VARCHAR(255),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    deleted_at TIMESTAMP WITH TIME ZONE,
    version BIGINT NOT NULL DEFAULT 0
);
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_status ON users(status);

-- ============================================================
-- ACTOR PROFILES
-- ============================================================
CREATE TABLE actor_profiles (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL UNIQUE REFERENCES users(id),
    headshot_url VARCHAR(1024),
    bio TEXT,
    date_of_birth DATE,
    location VARCHAR(255),
    height_cm INTEGER,
    gender VARCHAR(100),
    completeness_score INTEGER NOT NULL DEFAULT 0,
    complete_badge BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    deleted_at TIMESTAMP WITH TIME ZONE,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE TABLE actor_skills (
    actor_profile_id UUID NOT NULL REFERENCES actor_profiles(id),
    skill_taxonomy_id VARCHAR(255) NOT NULL,
    PRIMARY KEY (actor_profile_id, skill_taxonomy_id)
);

CREATE TABLE actor_portfolio_urls (
    actor_profile_id UUID NOT NULL REFERENCES actor_profiles(id),
    url VARCHAR(1024) NOT NULL
);

CREATE TABLE actor_experience (
    actor_profile_id UUID NOT NULL REFERENCES actor_profiles(id),
    exp_title VARCHAR(255),
    exp_production VARCHAR(255),
    exp_role VARCHAR(255),
    exp_director VARCHAR(255),
    exp_start_year INTEGER,
    exp_end_year INTEGER,
    exp_description TEXT
);

CREATE TABLE actor_availability (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    actor_profile_id UUID NOT NULL REFERENCES actor_profiles(id),
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    type VARCHAR(50) NOT NULL
);
CREATE INDEX idx_actor_availability_actor ON actor_availability(actor_profile_id);
CREATE INDEX idx_actor_availability_dates ON actor_availability(start_date, end_date);

-- ============================================================
-- SCRIPTS
-- ============================================================
CREATE TABLE scripts (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    title VARCHAR(500) NOT NULL,
    content TEXT,
    author_id UUID NOT NULL REFERENCES users(id),
    status VARCHAR(50) NOT NULL DEFAULT 'DRAFT',
    current_version_number INTEGER NOT NULL DEFAULT 0,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    deleted_at TIMESTAMP WITH TIME ZONE,
    version BIGINT NOT NULL DEFAULT 0
);
CREATE INDEX idx_scripts_author ON scripts(author_id);
CREATE INDEX idx_scripts_status ON scripts(status);

CREATE TABLE script_tags (
    script_id UUID NOT NULL REFERENCES scripts(id),
    tag VARCHAR(100) NOT NULL,
    PRIMARY KEY (script_id, tag)
);

CREATE TABLE script_versions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    script_id UUID NOT NULL REFERENCES scripts(id),
    version_number INTEGER NOT NULL,
    content_snapshot TEXT NOT NULL,
    content_delta TEXT,
    commit_message VARCHAR(500),
    created_by_id UUID REFERENCES users(id),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    UNIQUE (script_id, version_number)
);
CREATE INDEX idx_script_versions_script ON script_versions(script_id);

CREATE TABLE script_collaborators (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    script_id UUID NOT NULL REFERENCES scripts(id),
    user_id UUID NOT NULL REFERENCES users(id),
    permission VARCHAR(50) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    UNIQUE (script_id, user_id)
);

-- ============================================================
-- ROLES
-- ============================================================
CREATE TABLE roles (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    script_id UUID NOT NULL REFERENCES scripts(id),
    role_name VARCHAR(255) NOT NULL,
    description TEXT,
    age_min INTEGER,
    age_max INTEGER,
    gender_specification VARCHAR(255),
    scene_count INTEGER,
    character_notes TEXT,
    visibility VARCHAR(50) NOT NULL DEFAULT 'INTERNAL',
    status VARCHAR(50) NOT NULL DEFAULT 'UNDEFINED',
    public_casting_url VARCHAR(512) UNIQUE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    deleted_at TIMESTAMP WITH TIME ZONE,
    version BIGINT NOT NULL DEFAULT 0
);
CREATE INDEX idx_roles_script ON roles(script_id);
CREATE INDEX idx_roles_status ON roles(status);
CREATE INDEX idx_roles_visibility ON roles(visibility);

CREATE TABLE role_required_skills (
    role_id UUID NOT NULL REFERENCES roles(id),
    skill VARCHAR(255) NOT NULL,
    PRIMARY KEY (role_id, skill)
);

-- ============================================================
-- APPLICATIONS
-- ============================================================
CREATE TABLE applications (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    actor_id UUID NOT NULL REFERENCES users(id),
    role_id UUID NOT NULL REFERENCES roles(id),
    status VARCHAR(50) NOT NULL DEFAULT 'SUBMITTED',
    cover_note TEXT,
    applied_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    reopen_flag BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    deleted_at TIMESTAMP WITH TIME ZONE,
    version BIGINT NOT NULL DEFAULT 0,
    UNIQUE (actor_id, role_id)
);
CREATE INDEX idx_applications_actor ON applications(actor_id);
CREATE INDEX idx_applications_role ON applications(role_id);
CREATE INDEX idx_applications_status ON applications(status);

-- ============================================================
-- AUDITION SLOTS
-- ============================================================
CREATE TABLE audition_slots (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    coordinator_id UUID NOT NULL REFERENCES users(id),
    date DATE NOT NULL,
    time TIME NOT NULL,
    duration_minutes INTEGER NOT NULL,
    location VARCHAR(500),
    virtual_link VARCHAR(1024),
    max_actors INTEGER NOT NULL,
    current_bookings INTEGER NOT NULL DEFAULT 0,
    status VARCHAR(50) NOT NULL DEFAULT 'OPEN',
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    deleted_at TIMESTAMP WITH TIME ZONE,
    version BIGINT NOT NULL DEFAULT 0
);
CREATE INDEX idx_audition_slots_date ON audition_slots(date);
CREATE INDEX idx_audition_slots_coordinator ON audition_slots(coordinator_id);

-- ============================================================
-- AUDITIONS
-- ============================================================
CREATE TABLE auditions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    application_id UUID NOT NULL UNIQUE REFERENCES applications(id),
    slot_id UUID NOT NULL REFERENCES audition_slots(id),
    status VARCHAR(50) NOT NULL DEFAULT 'SCHEDULED',
    result VARCHAR(50),
    actor_confirmed BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    deleted_at TIMESTAMP WITH TIME ZONE,
    version BIGINT NOT NULL DEFAULT 0
);
CREATE INDEX idx_auditions_slot ON auditions(slot_id);
CREATE INDEX idx_auditions_application ON auditions(application_id);

-- ============================================================
-- FEEDBACK
-- ============================================================
CREATE TABLE feedback (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    audition_id UUID NOT NULL UNIQUE REFERENCES auditions(id),
    rating_performance INTEGER,
    rating_physical_fit INTEGER,
    rating_range INTEGER,
    rating_direction_responsiveness INTEGER,
    rating_overall_impression INTEGER,
    comments TEXT,
    director_rationale TEXT,
    status VARCHAR(50) NOT NULL DEFAULT 'PENDING',
    visible_to_actor BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    deleted_at TIMESTAMP WITH TIME ZONE,
    version BIGINT NOT NULL DEFAULT 0
);

-- ============================================================
-- NOTIFICATIONS
-- ============================================================
CREATE TABLE notifications (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    recipient_id UUID NOT NULL REFERENCES users(id),
    event_type VARCHAR(100) NOT NULL,
    payload JSONB NOT NULL DEFAULT '{}',
    status VARCHAR(50) NOT NULL DEFAULT 'UNREAD',
    email_status VARCHAR(50) NOT NULL DEFAULT 'PENDING',
    sent_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    deleted_at TIMESTAMP WITH TIME ZONE,
    version BIGINT NOT NULL DEFAULT 0
);
CREATE INDEX idx_notifications_recipient ON notifications(recipient_id);
CREATE INDEX idx_notifications_status ON notifications(status);
CREATE INDEX idx_notifications_email_status ON notifications(email_status);

-- ============================================================
-- AUDIT LOG (append-only)
-- ============================================================
CREATE TABLE audit_log (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    actor_id UUID NOT NULL,
    entity_type VARCHAR(100) NOT NULL,
    entity_id VARCHAR(255) NOT NULL,
    action VARCHAR(50) NOT NULL,
    before_state TEXT,
    after_state TEXT,
    timestamp TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);
CREATE INDEX idx_audit_log_actor ON audit_log(actor_id);
CREATE INDEX idx_audit_log_entity ON audit_log(entity_type, entity_id);
CREATE INDEX idx_audit_log_timestamp ON audit_log(timestamp);
