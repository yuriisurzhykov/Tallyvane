-- The job a person is looking for (kept and shown, never used to pick a vacancy): one row for each account.
--
-- `account_id` is the key, so an account has one set of preferences and a lookup by account needs no index of its own.
-- The lists are kept line by line in one text column each: an item is never empty and never holds a line break.

create schema jobpreferences;

create table jobpreferences.preferences
(
    account_id        uuid primary key,
    salary_from_cents bigint,
    regions           text        not null,
    positions         text        not null,
    updated_at        timestamptz not null default now()
);
