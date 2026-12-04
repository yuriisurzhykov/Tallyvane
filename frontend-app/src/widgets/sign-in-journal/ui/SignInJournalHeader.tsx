"use client";

import { useCallback } from "react";
import { useApi } from "frontend-shared/api";
import { PageHeader } from "frontend-shared/ui/page-header";
import { SecurityActivitySummaryApi, type SecurityActivitySummary } from "@/entities/security-entry";
import { useServerResource } from "@/shared/api/client";
import { useConsoleStrings } from "@/shared/i18n";
import { selectPluralForm } from "@/shared/lib";

/** The title of the journal and one line that says whether anything in it is worth a look. */
export function SignInJournalHeader() {
    const t = useConsoleStrings("signInJournal");
    const api = useApi();
    const { state } = useServerResource(useCallback(() => new SecurityActivitySummaryApi(api).read(), [api]));

    const describeSummary = ({ notableCount, days }: SecurityActivitySummary) => {
        const dayWord = selectPluralForm(days, { one: t("dayOne"), few: t("dayFew"), many: t("dayMany") });
        return notableCount === 0 ? t("nothingUnusual", { days, dayWord }) : t("somethingUnusual", { days, dayWord });
    };

    return <PageHeader title={t("title")} {...(state.status === "ready" ? { subtitle: describeSummary(state.value) } : {})} />;
}
