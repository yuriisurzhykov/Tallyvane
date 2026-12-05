"use client";

import { ChipButton } from "frontend-shared/ui/chip-button";
import { Icon } from "frontend-shared/ui/icon";
import { JOB_APPLICATION_STATUS_TONE, type JobApplicationStatus } from "@/entities/job-application";
import { useConsoleStringLookup } from "@/shared/i18n";

export interface JobApplicationStatusButtonProps {
    readonly status: JobApplicationStatus;
    readonly company: string;
    readonly isChoosingStatus: boolean;
    /** Opens the status chooser of this row, or closes it. */
    readonly onToggle: () => void;
}

/** The status of one application as a chip that opens the status chooser. Every such chip has the same width. */
export function JobApplicationStatusButton({ status, company, isChoosingStatus, onToggle }: JobApplicationStatusButtonProps) {
    const strings = useConsoleStringLookup();
    const statusName = strings(`applicationStatus.${status}`);
    return (
        <ChipButton
            tone={JOB_APPLICATION_STATUS_TONE[status]}
            fixedWidth
            aria-expanded={isChoosingStatus}
            aria-label={strings("jobApplications.changeStatus", { company, status: statusName })}
            trailingIcon={<Icon name="chevronDown" />}
            onClick={onToggle}
        >
            {statusName}
        </ChipButton>
    );
}
