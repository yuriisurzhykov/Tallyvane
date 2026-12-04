-- The resume built for each vacancy, and its sections and lines.
--
-- `account_id` names an account of `identity` and is not a foreign key: a schema is one module's own (ADR-059). The
-- unique key `(account_id, vacancy_id)` is one resume per vacancy, and it also serves a lookup by account.
-- Sections and lines are kept in the order the resume gives them (`ordinal`); a save replaces all of them, and deleting
-- a resume deletes its sections and their lines.
-- `skills` and `fact_ids` hold their items one after another, separated by a line break; the empty text holds none.

create schema resume;

create table resume.resumes
(
    id          uuid        primary key,
    account_id  uuid        not null,
    vacancy_id  uuid        not null,
    headline    text        not null,
    skills      text        not null,
    template    text        not null,
    frozen_at   timestamptz,
    built_at    timestamptz not null,
    unique (account_id, vacancy_id)
);

create table resume.sections
(
    id           uuid    primary key,
    resume_id    uuid    not null references resume.resumes (id) on delete cascade,
    ordinal      integer not null,
    workplace_id uuid,
    heading      text    not null,
    period       text    not null
);

create index sections_resume_id_idx on resume.sections (resume_id);

create table resume.lines
(
    id         uuid    primary key,
    section_id uuid    not null references resume.sections (id) on delete cascade,
    ordinal    integer not null,
    text       text    not null,
    fact_ids   text    not null,
    style      text    not null
);

create index lines_section_id_idx on resume.lines (section_id);
