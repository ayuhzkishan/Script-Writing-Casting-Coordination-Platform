export const APPLICATION_STATUS_META = {
  SUBMITTED:            { label: 'Applied',            color: 'blue' },
  UNDER_REVIEW:         { label: 'Under Review',       color: 'yellow' },
  SHORTLISTED:          { label: 'Shortlisted',        color: 'purple' },
  REJECTED:             { label: 'Not Progressed',     color: 'red' },
  AUDITION_SCHEDULED:   { label: 'Audition Scheduled', color: 'indigo' },
  AUDITION_ATTENDED:    { label: 'Audition Attended',  color: 'cyan' },
  SELECTED:             { label: 'Selected ✓',         color: 'green' },
  NOT_SELECTED:         { label: 'Not Selected',       color: 'gray' },
  WITHDRAWN:            { label: 'Withdrawn',          color: 'gray' },
};

export const ROLE_STATUS_META = {
  UNDEFINED:             { label: 'Undefined',             color: 'gray' },
  DEFINED:               { label: 'Defined',               color: 'blue' },
  OPEN_FOR_APPLICATIONS: { label: 'Open',                  color: 'green' },
  CLOSED:                { label: 'Closed',                color: 'yellow' },
  FILLED:                { label: 'Filled',                color: 'purple' },
  CANCELLED:             { label: 'Cancelled',             color: 'red' },
};

export const SCRIPT_STATUS_META = {
  DRAFT:        { label: 'Draft',        color: 'gray' },
  UNDER_REVIEW: { label: 'Under Review', color: 'yellow' },
  REVISED:      { label: 'Revised',      color: 'indigo' },
  PUBLISHED:    { label: 'Published',    color: 'green' },
  ARCHIVED:     { label: 'Archived',     color: 'gray' },
};

export const USER_ROLES = {
  ACTOR: 'ACTOR',
  WRITER: 'WRITER',
  DIRECTOR: 'DIRECTOR',
  CASTING_COORDINATOR: 'CASTING_COORDINATOR',
  ADMIN: 'ADMIN',
  PRODUCER: 'PRODUCER',
};
