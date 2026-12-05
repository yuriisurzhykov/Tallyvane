"use client";

import { useApi } from "frontend-shared/api";
import { Stack } from "frontend-shared/ui/stack";
import { Toggle } from "frontend-shared/ui/toggle";
import { ToggleGroup } from "frontend-shared/ui/toggle-group";
import {
    JOB_APPLICATION_STATUS_TONE,
    JOB_APPLICATION_STATUSES,
    JobApplicationsApi,
    type JobApplication,
    type JobApplicationStatus,
} from "@/entities/job-application";
import { useServerRequest } from "@/shared/api/client";
import { useConsoleStringLookup } from "@/shared/i18n";
import { RequestFailureNotice } from "@/shared/ui";

export interface JobApplicationStatusChooserProps {
    readonly application: Pick<JobApplication, "id" | "status">;
    /** Another status is saved on the server. */
    readonly onChanged: () => void;
    /** The person pressed the status that is already there. */
    readonly onKept?: () => void;
}

/** The six statuses in three columns. Pressing one saves it. */
export function JobApplicationStatusChooser({ application, onChanged, onKept }: JobApplicationStatusChooserProps) {
    const strings = useConsoleStringLookup();
    const api = useApi();
    const changing = useServerRequest();

    const choose = (status: JobApplicationStatus | undefined) => {
        // The group gives an empty list when the pressed status is pressed again.
        if (status === undefined) {
            onKept?.();
            return;
        }
        void changing.send(async () => {
            await new JobApplicationsApi(api).changeStatus(application.id, status);
            onChanged();
        });
    };

    return (
        <Stack gap="inline">
            <ToggleGroup<JobApplicationStatus>
                aria-label={strings("applicationStatus.chooserLabel")}
                layout="columns"
                value={[application.status]}
                disabled={changing.isPending}
                onValueChange={([status]) => { choose(status); }}
            >
                {JOB_APPLICATION_STATUSES.map((status) => (
                    <Toggle key={status} value={status} size="lg" dotTone={JOB_APPLICATION_STATUS_TONE[status]}>
                        {strings(`applicationStatus.${status}`)}
                    </Toggle>
                ))}
            </ToggleGroup>
            <RequestFailureNotice request={changing} message={strings("common.saveFailed")} />
        </Stack>
    );
}
