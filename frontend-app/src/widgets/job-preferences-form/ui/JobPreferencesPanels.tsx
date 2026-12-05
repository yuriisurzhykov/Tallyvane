"use client";

import { Button } from "frontend-shared/ui/button";
import { Callout } from "frontend-shared/ui/callout";
import { Row } from "frontend-shared/ui/row";
import { Stack } from "frontend-shared/ui/stack";
import type { JobPreferences } from "@/entities/job-preference";
import { PreferredValuesPanel } from "@/features/edit-preferred-values";
import { useStrings } from "@/shared/i18n";
import { useJobPreferencesDraft } from "../model/useJobPreferencesDraft";
import { MinimumSalaryPanel } from "./MinimumSalaryPanel";

/** The preferences once they are read, each in its card. */
export function JobPreferencesPanels({ savedPreferences }: { readonly savedPreferences: JobPreferences }) {
    const { preferences, hasSaveFailed, change, saveAgain } = useJobPreferencesDraft(savedPreferences);

    return (
        <Stack gap="stack">
            {hasSaveFailed ? <PreferencesNotSavedNotice onRetry={saveAgain} /> : null}
            <MinimumSalaryPanel
                savedCents={preferences.minimumSalaryCents}
                onCommit={(minimumSalaryCents) => { change({ minimumSalaryCents }); }}
            />
            <PreferredValuesPanel
                title={useStrings("jobPreferences.regions")}
                addLabel={useStrings("jobPreferences.addRegion")}
                values={preferences.regions}
                onChange={(regions) => { change({ regions }); }}
            />
            <PreferredValuesPanel
                title={useStrings("jobPreferences.positions")}
                addLabel={useStrings("jobPreferences.addPosition")}
                values={preferences.positions}
                onChange={(positions) => { change({ positions }); }}
            />
        </Stack>
    );
}

function PreferencesNotSavedNotice({ onRetry }: { readonly onRetry: () => void }) {
    return (
        <Callout tone="danger">
            <Row gap="inline" className="flex-wrap">
                {useStrings("common.saveFailed")}
                <Button tone="ghost" size="sm" onClick={onRetry}>{useStrings("common.tryAgain")}</Button>
            </Row>
        </Callout>
    );
}
