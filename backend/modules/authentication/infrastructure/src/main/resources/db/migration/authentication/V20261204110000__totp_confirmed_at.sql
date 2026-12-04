-- The moment a TOTP enrolment's first code was accepted, shown on the settings screen (ADR-093).
--
-- Additive, so the previous release keeps working while this one rolls out (ADR-066). Rows made before this
-- migration stay null: the moment was not kept, and it is not reconstructed from anything else.
alter table authentication.totp_enrollments add column confirmed_at timestamptz;
