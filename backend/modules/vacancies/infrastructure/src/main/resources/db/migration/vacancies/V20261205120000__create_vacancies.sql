-- The vacancies a person saved, and the requirements read from each of them.
--
-- A vacancy is kept once per account and text: `(account_id, fingerprint)` is unique, and that index also serves a lookup
-- by account. A requirement is a row of its own, in the order the text gives it by `ordinal`; deleting a vacancy deletes
-- its requirements.

create schema vacancies;

create table vacancies.vacancies
(
    id          uuid primary key,
    account_id  uuid        not null,
    text        text        not null,
    link        text,
    company     text,
    position    text,
    fingerprint text        not null,
    added_at    timestamptz not null,
    unique (account_id, fingerprint)
);

create table vacancies.requirements
(
    id         uuid primary key,
    vacancy_id uuid    not null references vacancies.vacancies (id) on delete cascade,
    ordinal    integer not null,
    phrase     text    not null,
    start_at   integer not null,
    end_at     integer not null,
    summary    text    not null,
    priority   text    not null,
    skills     text    not null
);

create index requirements_vacancy on vacancies.requirements (vacancy_id);
