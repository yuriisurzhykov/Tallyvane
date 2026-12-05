"use client";

import { Panel } from "frontend-shared/ui/panel";
import { Stack } from "frontend-shared/ui/stack";
import type { JobApplicationDetails } from "@/entities/job-application";
import { JobApplicationStatusChooser } from "@/features/change-application-status";
import { InterviewTimeField } from "@/features/schedule-job-interview";
import { useConsoleStringLookup } from "@/shared/i18n";

export interface ApplicationStatusPanelProps {
    readonly application: JobApplicationDetails;
    readonly onChanged: () => void;
}

/** Where the application stands, and the time of the interview while it is at that stage. */
export function ApplicationStatusPanel({ application, onChanged }: ApplicationStatusPanelProps) {
    const strings = useConsoleStringLookup();
    return (
        <Panel variant="elevated" padding="lg" divided={false} title={strings("jobApplicationDetails.status")}>
            <Stack gap="stack">
                <JobApplicationStatusChooser application={application} onChanged={onChanged} />
                {application.status === "interview" ? (
                    <InterviewTimeField application={application} onScheduled={onChanged} />
                ) : null}
            </Stack>
        </Panel>
    );
}
