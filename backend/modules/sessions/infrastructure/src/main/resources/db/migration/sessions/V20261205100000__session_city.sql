-- The city the network named for the request that began the session; null when it named none.
alter table sessions.sessions add column device_city text;
