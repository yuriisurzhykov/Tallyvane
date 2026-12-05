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

/** Joins the parts that are known, skipping the unknown ones. */
function joinKnownParts(parts: readonly (string | null | undefined)[]): string {
    return parts.filter((part): part is string => Boolean(part)).join(" · ");
}

/** One event on one line. The dot of a notable event also says in words why it stands out. */
export function SignInJournalEntryRow({ entry, words, now }: SignInJournalEntryRowProps) {
    const format = useConsoleFormatting();
    const reason = entry.badge(words);
    const tone = entry.tone();

    return (
        <ListItem
            density="slim"
            leading={<Dot tone={tone === "neutral" ? "success" : tone} {...(reason === undefined ? {} : { label: reason })} />}
            title={joinKnownParts([entry.title(words), entry.device(words), entry.city()])}
            meta={format.nearbyDayAndTime(entry.occurredAt(), now)}
        />
    );
}
