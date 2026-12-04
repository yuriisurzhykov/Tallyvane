-- The reminder settings of each account, and the reminders already sent to it.
--
-- `account_id` names an account of `identity` and is not a foreign key: a schema is one module's own (ADR-059).
-- `reminder_settings` has one row per account. `sent_reminders` has one row per account, kind and day, so a reminder
-- of each kind may go out on the same day; its primary key starts with `account_id`, which also serves a lookup by
-- account.
-- `frequency` never holds a pause: a pause lives in `paused_until`, and the frequency kept under it comes back alone.
-- `day` is the day in the zone of the person, written as yyyy-mm-dd, so the text order is the day order.

create schema nextstep;

create table nextstep.reminder_settings
(
    account_id   uuid primary key,
    frequency    text        not null,
    channel      text        not null,
    zone         text        not null,
    paused_until timestamptz
);

create table nextstep.sent_reminders
(
    account_id uuid not null,
    kind       text not null,
    day        text not null,
    primary key (account_id, kind, day)
);
