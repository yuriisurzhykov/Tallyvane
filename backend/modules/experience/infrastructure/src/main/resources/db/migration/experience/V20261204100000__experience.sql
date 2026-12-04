-- A person's work in their own words, and the facts those words prove.
--
-- `account_id` names an account of `identity` and is not a foreign key: a schema is one module's own (ADR-059).
-- An entry is only ever added. A fact is never rewritten: a corrected one stays, with `replaced_by` naming the
-- fact that replaced it. `figures`, `technologies` and `skills` are lists kept one item a line.

create schema experience;

create table experience.entries
(
    id         uuid primary key,
    account_id uuid        not null,
    words      text        not null check (length(words) between 1 and 20000),
    channel    text        not null,
    said_at    timestamptz not null
);

create table experience.workplaces
(
    id            uuid primary key,
    account_id    uuid not null,
    company       text,
    position      text,
    started_month text,
    ended_month   text
);

create table experience.facts
(
    id           uuid primary key,
    account_id   uuid not null,
    workplace_id uuid references experience.workplaces (id),
    category     text not null,
    text         text not null,
    figures      text not null,
    technologies text not null,
    skills       text not null,
    replaced_by  uuid
);

create table experience.fact_quotes
(
    fact_id  uuid    not null references experience.facts (id) on delete cascade,
    ordinal  integer not null,
    entry_id uuid    not null references experience.entries (id),
    fragment text    not null,
    start_at integer not null,
    end_at   integer not null,
    primary key (fact_id, ordinal)
);

create table experience.revisions
(
    account_id uuid primary key,
    revision   bigint not null
);

create table experience.declared_missing
(
    account_id  uuid        not null,
    topic       text        not null,
    declared_at timestamptz not null,
    primary key (account_id, topic)
);

create index entries_account on experience.entries (account_id);
create index workplaces_account on experience.workplaces (account_id);
create index facts_account on experience.facts (account_id);
