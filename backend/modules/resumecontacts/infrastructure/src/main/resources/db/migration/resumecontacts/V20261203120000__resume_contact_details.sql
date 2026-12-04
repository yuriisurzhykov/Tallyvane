-- The contact details a person puts in the header of their résumé: one row for each account.
--
-- `account_id` is the key, so an account has one set of details and a lookup by account needs no index of its own.
-- Every field is optional and is kept as it was typed; a field the person left empty is null.

create schema resumecontacts;

create table resumecontacts.details
(
    account_id uuid primary key,
    name       text,
    email      text,
    phone      text,
    city       text,
    address    text,
    github     text,
    linkedin   text,
    updated_at timestamptz not null default now()
);
