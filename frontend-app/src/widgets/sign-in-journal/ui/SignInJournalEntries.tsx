"use client";

import { AsyncState } from "frontend-shared/ui/async-state";
import { Button } from "frontend-shared/ui/button";
import { Callout } from "frontend-shared/ui/callout";
import { EmptyState } from "frontend-shared/ui/empty-state";
import { List } from "frontend-shared/ui/list";
import { Stack } from "frontend-shared/ui/stack";
import { useSecurityActivity } from "@/entities/security-entry";
import { useConsoleStringLookup } from "@/shared/i18n";
import { useJournalEntryWords } from "../model/useJournalEntryWords";
import { SignInJournalEntryRow } from "./SignInJournalEntryRow";

/** The events of the account, newest first, a page at a time. */
export function SignInJournalEntries() {
    const words = useJournalEntryWords();
    const strings = useConsoleStringLookup();
    const { state, showMore, reload } = useSecurityActivity();
    const now = new Date();
    const isEmpty = state.status === "ready" && state.log.isEmpty();

    return (
        <AsyncState
            status={state.status === "failed" ? "error" : isEmpty ? "empty" : state.status}
            loadingLabel={strings("common.loading")}
            errorMessage={strings("common.loadFailed")}
            retryLabel={strings("common.tryAgain")}
            onRetry={reload}
            empty={<EmptyState title={strings("signInJournal.noEntries")} />}
        >
            {state.status === "ready" ? (
                <Stack gap="stack">
                    <List label={strings("signInJournal.title")}>
                        {state.log.map((entry, position) => (
                            <SignInJournalEntryRow key={position} entry={entry} words={words} now={now} />
                        ))}
                    </List>
                    {state.more === "failed" ? <Callout tone="attention">{strings("signInJournal.moreFailed")}</Callout> : null}
                    {state.log.hasMore() ? (
                        <Button tone="neutral" size="lg" block loading={state.more === "loading"} onClick={showMore}>
                            {state.more === "failed" ? strings("common.tryAgain") : strings("signInJournal.showMore")}
                        </Button>
                    ) : null}
                </Stack>
            ) : null}
        </AsyncState>
    );
}
