"use client";

import { AsyncState } from "frontend-shared/ui/async-state";
import { Button } from "frontend-shared/ui/button";
import { Callout } from "frontend-shared/ui/callout";
import { EmptyState } from "frontend-shared/ui/empty-state";
import { List } from "frontend-shared/ui/list";
import { Stack } from "frontend-shared/ui/stack";
import { useSecurityActivity } from "@/entities/security-entry";
import { useConsoleStrings } from "@/shared/i18n";
import { useJournalEntryWords } from "../model/useJournalEntryWords";
import { SignInJournalEntryRow } from "./SignInJournalEntryRow";

/** The events of the account, newest first, a page at a time. */
export function SignInJournalEntries() {
    const t = useConsoleStrings("signInJournal");
    const common = useConsoleStrings("common");
    const words = useJournalEntryWords();
    const { state, showMore, reload } = useSecurityActivity();
    const now = new Date();
    const isEmpty = state.status === "ready" && state.log.isEmpty();

    return (
        <AsyncState
            status={state.status === "failed" ? "error" : isEmpty ? "empty" : state.status}
            loadingLabel={common("loading")}
            errorMessage={common("loadFailed")}
            retryLabel={common("tryAgain")}
            onRetry={reload}
            empty={<EmptyState title={t("noEntries")} />}
        >
            {state.status === "ready" ? (
                <Stack gap="stack">
                    <List label={t("title")}>
                        {state.log.map((entry, position) => (
                            <SignInJournalEntryRow key={position} entry={entry} words={words} now={now} />
                        ))}
                    </List>
                    {state.more === "failed" ? <Callout tone="attention">{t("moreFailed")}</Callout> : null}
                    {state.log.hasMore() ? (
                        <Button tone="neutral" size="lg" block loading={state.more === "loading"} onClick={showMore}>
                            {state.more === "failed" ? common("tryAgain") : t("showMore")}
                        </Button>
                    ) : null}
                </Stack>
            ) : null}
        </AsyncState>
    );
}
