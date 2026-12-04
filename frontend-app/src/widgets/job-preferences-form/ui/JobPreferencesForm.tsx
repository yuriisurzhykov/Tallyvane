"use client";

import { useCallback } from "react";
import { useApi } from "frontend-shared/api";
import { JobPreferencesApi } from "@/entities/job-preference";
import { useServerResource } from "@/shared/api/client";
import { ServerResourceView } from "@/shared/ui";
import { JobPreferencesPanels } from "./JobPreferencesPanels";

/** Reads the person's preferences and lets them be changed in place. */
export function JobPreferencesForm() {
    const api = useApi();
    const preferences = useServerResource(useCallback(() => new JobPreferencesApi(api).read(), [api]));

    return (
        <ServerResourceView resource={preferences}>
            {(savedPreferences) => <JobPreferencesPanels savedPreferences={savedPreferences} />}
        </ServerResourceView>
    );
}
