-- The comparison of each saved vacancy with a person's experience, and the coverage of each requirement in it.
--
-- `account_id` names an account of `identity` and is not a foreign key: a schema is one module's own (ADR-059). The
-- primary key `(account_id, vacancy_id)` is one comparison per vacancy, and it also serves a lookup by account.
-- Coverages are kept in the order the vacancy gives its requirements (`ordinal`); a save replaces all of them.
-- `seen_fact_ids` and `fact_ids` hold uuids one after another, separated by a line break; the empty text holds none.

create schema vacancymatching;

create table vacancymatching.comparisons
(
    account_id          uuid        not null,
    vacancy_id          uuid        not null,
    experience_revision bigint      not null,
    outdated            boolean     not null,
    compared_at         timestamptz not null,
    seen_fact_ids       text        not null,
    primary key (account_id, vacancy_id)
);

create table vacancymatching.coverages
(
    account_id     uuid    not null,
    vacancy_id     uuid    not null,
    requirement_id uuid    not null,
    ordinal        integer not null,
    priority       text    not null,
    level          text    not null,
    fact_ids       text    not null,
    note           text,
    answered       boolean not null,
    primary key (account_id, vacancy_id, requirement_id),
    foreign key (account_id, vacancy_id) references vacancymatching.comparisons (account_id, vacancy_id) on delete cascade
);
