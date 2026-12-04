-- The application a person has for each saved vacancy, and the history of every change to it.
--
-- `account_id` names an account of `identity` and is not a foreign key: a schema is one module's own (ADR-059). The
-- unique key `(account_id, vacancy_id)` is one application per vacancy, and it also serves a lookup by account.
-- `company` is the one the vacancy names; `entered_company` is the one the person typed and is never overwritten by it.
-- History lines are only ever added. The interview fields are set on an `interview_scheduled` line only.

create schema jobapplications;

create table jobapplications.applications
(
    id                uuid primary key,
    account_id        uuid        not null,
    vacancy_id        uuid        not null,
    company           text,
    position          text,
    entered_company   text,
    status            text        not null,
    status_changed_at timestamptz not null,
    interview_at      timestamptz,
    interview_zone    text,
    has_resume        boolean     not null,
    unique (account_id, vacancy_id)
);

create table jobapplications.history
(
    id           uuid primary key,
    application_id uuid        not null references jobapplications.applications (id) on delete cascade,
    kind         text        not null,
    status       text,
    at           timestamptz not null,
    interview_at timestamptz,
    interview_zone text
);

create index history_application on jobapplications.history (application_id);
