"use client";

import type { ReactNode } from "react";
import { List } from "frontend-shared/ui/list";
import { Section } from "frontend-shared/ui/section";
import type { JobApplicationGroup } from "@/entities/job-application";
import { useConsoleStringLookup } from "@/shared/i18n";
import { JobApplicationRow } from "./JobApplicationRow";

export interface JobApplicationGroupSectionProps {
    readonly group: JobApplicationGroup;
    /** The application whose status is being chosen, in this group or another, or `null`. */
    readonly statusChooserOf: string | null;
    readonly onStatusChooserChange: (applicationId: string | null) => void;
    readonly onStatusChanged: () => void;
    /** A button under the rows. */
    readonly footer?: ReactNode;
}

/** One group of applications under its name. */
export function JobApplicationGroupSection({
    group,
    statusChooserOf,
    onStatusChooserChange,
    onStatusChanged,
    footer = null,
}: JobApplicationGroupSectionProps) {
    const strings = useConsoleStringLookup();
    const groupName = strings(`jobApplications.${group.name}`);
    return (
        <Section title={groupName}>
            <List label={groupName}>
                {group.applications.map((application) => {
                    const isChoosingStatus = statusChooserOf === application.id;
                    return (
                        <JobApplicationRow
                            key={application.id}
                            application={application}
                            isChoosingStatus={isChoosingStatus}
                            onToggleStatusChooser={() => { onStatusChooserChange(isChoosingStatus ? null : application.id); }}
                            onStatusChanged={onStatusChanged}
                        />
                    );
                })}
            </List>
            {footer}
        </Section>
    );
}
