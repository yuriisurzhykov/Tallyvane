-- Whether the model has read the words of an entry: `Processed` or `NotProcessed`. An entry whose words the model
-- could not read is kept all the same, so it can be read later.

alter table experience.entries
    add column processing_state text not null default 'Processed';
