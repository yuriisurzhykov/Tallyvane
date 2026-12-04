"use client";

import { useCallback } from "react";
import { useApi } from "frontend-shared/api";
import { SecurityActivitySummaryApi } from "@/entities/security-entry";
import { useServerResource } from "@/shared/api/client";
import { useConsoleStringLookup } from "@/shared/i18n";

/** Whether the journal has something worth a look. */
export function SignInJournalVerdict() {
    const strings = useConsoleStringLookup();
        const api = useApi();
    const { state } = useServerResource(useCallback(() => new SecurityActivitySummaryApi(api).read(), [api]));
    if (state.status !== "ready") return null;
    return state.value.notableCount === 0 ? strings("account.nothingNotable") : strings("account.somethingNotable");
}
