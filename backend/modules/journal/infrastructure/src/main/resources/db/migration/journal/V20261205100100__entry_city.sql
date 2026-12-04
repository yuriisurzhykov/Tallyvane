-- Where the entry was signed in from, as the network named the city; null when it named none.
alter table journal.entries add column device_city text;
