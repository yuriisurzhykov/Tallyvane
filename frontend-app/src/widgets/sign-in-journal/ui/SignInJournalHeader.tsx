"use client";

import { useCallback } from "react";
import { useApi } from "frontend-shared/api";
import { PageHeader } from "frontend-shared/ui/page-header";
import { SecurityActivitySummaryApi, type SecurityActivitySummary } from "@/entities/security-entry";
import { useServerResource } from "@/shared/api/client";
import { useConsoleFormatting, useConsoleStringLookup, useStrings } from "@/shared/i18n";

/** The title of the journal and one line that says whether anything in it is worth a look. */
export function SignInJournalHeader() {
    const api = useApi();
    const format = useConsoleFormatting();
    const strings = useConsoleStringLookup();
    const title = useStrings("signInJournal.title");
    const { state } = useServerResource(useCallback(() => new SecurityActivitySummaryApi(api).read(), [api]));

    const describeSummary = ({ notableCount, days }: SecurityActivitySummary) => {
        const dayWord = format.pluralForm(days, {
            one: strings("signInJournal.dayOne"),
            few: strings("signInJournal.dayFew"),
            many: strings("signInJournal.dayMany"),
            other: strings("signInJournal.dayOther"),
        });
        return notableCount === 0
            ? strings("signInJournal.nothingUnusual", { days, dayWord })
            : strings("signInJournal.somethingUnusual", { days, dayWord });
    };

    return <PageHeader title={title} {...(state.status === "ready" ? { subtitle: describeSummary(state.value) } : {})} />;
}
