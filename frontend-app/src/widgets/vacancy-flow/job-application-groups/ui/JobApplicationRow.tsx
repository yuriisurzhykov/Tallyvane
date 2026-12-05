"use client";

import Link from "next/link";
import { ListItem } from "frontend-shared/ui/list-item";
import { Tile } from "frontend-shared/ui/tile";
import type { JobApplication } from "@/entities/job-application";
import { JobApplicationStatusChooser } from "@/features/change-application-status";
import { consolePaths } from "@/shared/config";
import { useConsoleFormatting, useConsoleStringLookup } from "@/shared/i18n";
import { selectNameInitials } from "@/shared/lib";
import { JobApplicationStatusButton } from "./JobApplicationStatusButton";

export interface JobApplicationRowProps {
    readonly application: JobApplication;
    readonly isChoosingStatus: boolean;
    /** Opens the status chooser of this row, or closes it. */
    readonly onToggleStatusChooser: () => void;
    readonly onStatusChanged: () => void;
}

/** One application: the company and the role, which link to it, and its status, which is changed in place. */
export function JobApplicationRow({
    application,
    isChoosingStatus,
    onToggleStatusChooser,
    onStatusChanged,
}: JobApplicationRowProps) {
    const strings = useConsoleStringLookup();
    const format = useConsoleFormatting();
    const { status, interviewAt, position } = application;
    const company = application.company ?? strings("jobApplications.unnamedCompany");
    const interviewTime =
        status === "interview" && interviewAt !== null ? format.nearbyDayAndTime(interviewAt, new Date()) : undefined;

    return (
        <ListItem
            title={company}
            {...(position === null ? {} : { subtitle: position })}
            {...(interviewTime === undefined ? {} : { meta: interviewTime })}
            leading={<Tile size="lg" aria-hidden>{selectNameInitials(company)}</Tile>}
            render={<Link href={consolePaths.jobApplicationDetails(application.id)} />}
            actions={
                <JobApplicationStatusButton
                    status={status}
                    company={company}
                    isChoosingStatus={isChoosingStatus}
                    onToggle={onToggleStatusChooser}
                />
            }
            panel={
                isChoosingStatus ? (
                    <JobApplicationStatusChooser
                        application={application}
                        onChanged={onStatusChanged}
                        onKept={onToggleStatusChooser}
                    />
                ) : null
            }
        />
    );
}
