"use client";

import { Dot } from "frontend-shared/ui/dot";
import { ListItem } from "frontend-shared/ui/list-item";
import type { EntryWords, SecurityEntry } from "@/entities/security-entry";
import { useConsoleFormatting } from "@/shared/i18n";

export interface SignInJournalEntryRowProps {
    readonly entry: SecurityEntry;
    readonly words: EntryWords;
    readonly now: Date;
}

/** One event on one line. The dot of a notable event also says in words why it stands out. */
export function SignInJournalEntryRow({ entry, words, now }: SignInJournalEntryRowProps) {
    const format = useConsoleFormatting();
    const device = entry.device(words);
    const title = entry.title(words);
    const reason = entry.badge(words);
    const tone = entry.tone();

    return (
        <ListItem
            density="slim"
            leading={<Dot tone={tone === "neutral" ? "success" : tone} {...(reason === undefined ? {} : { label: reason })} />}
            title={device === undefined ? title : `${title} · ${device}`}
            meta={format.nearbyDayAndTime(entry.occurredAt(), now)}
        />
    );
}
