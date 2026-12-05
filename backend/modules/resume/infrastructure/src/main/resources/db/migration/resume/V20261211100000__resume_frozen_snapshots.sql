-- The copy of each resume kept when its application is sent: the document as it was then, as JSON text.
--
-- `account_id` names an account of `identity` and is not a foreign key: a schema is one module's own (ADR-059). The
-- primary key `(account_id, vacancy_id)` is one copy per vacancy, and it also serves a lookup or a removal by account.
-- The schema `resume` is created by the migration that made the resume tables, so this file only adds the table.

create table resume.frozen_snapshots
(
    account_id uuid        not null,
    vacancy_id uuid        not null,
    document   text        not null,
    frozen_at  timestamptz not null,
    primary key (account_id, vacancy_id)
);
