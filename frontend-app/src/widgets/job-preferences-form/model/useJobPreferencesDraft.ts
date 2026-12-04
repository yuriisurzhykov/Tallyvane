"use client";

import { useRef, useState } from "react";
import { useApi } from "frontend-shared/api";
import { JobPreferencesApi, type JobPreferences } from "@/entities/job-preference";

export interface JobPreferencesDraft {
    readonly preferences: JobPreferences;
    readonly hasSaveFailed: boolean;
    /** Shows the change at once and saves everything after the saves already on their way. */
    readonly change: (changed: Partial<JobPreferences>) => void;
    readonly saveAgain: () => void;
}

/** The preferences as the person sees them, saved as a whole after every change. */
export function useJobPreferencesDraft(savedPreferences: JobPreferences): JobPreferencesDraft {
    const api = useApi();
    const [preferences, setPreferences] = useState(savedPreferences);
    const [hasSaveFailed, setHasSaveFailed] = useState(false);
    const lastSave = useRef(Promise.resolve());

    const change = (changed: Partial<JobPreferences>) => {
        const changedPreferences = { ...preferences, ...changed };
        setPreferences(changedPreferences);
        lastSave.current = lastSave.current
            .then(() => new JobPreferencesApi(api).save(changedPreferences))
            .then(
                () => { setHasSaveFailed(false); },
                () => { setHasSaveFailed(true); },
            );
    };

    return { preferences, hasSaveFailed, change, saveAgain: () => { change({}); } };
}
