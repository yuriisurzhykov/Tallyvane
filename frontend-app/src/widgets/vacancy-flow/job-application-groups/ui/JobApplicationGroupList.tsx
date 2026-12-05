"use client";

import { useState } from "react";
import { Button } from "frontend-shared/ui/button";
import { Stack } from "frontend-shared/ui/stack";
import type { JobApplicationGroup, JobApplicationGroupName } from "@/entities/job-application";
import { useConsoleStringLookup } from "@/shared/i18n";
import { JobApplicationGroupSection } from "./JobApplicationGroupSection";

export interface JobApplicationGroupListProps {
    readonly groups: readonly JobApplicationGroup[];
    readonly onShowAllAwaiting: () => void;
    readonly onStatusChanged: () => void;
}

/** The groups that have something in them. The closed ones stay folded until asked for. */
export function JobApplicationGroupList({ groups, onShowAllAwaiting, onStatusChanged }: JobApplicationGroupListProps) {
    const strings = useConsoleStringLookup();
    const [statusChooserOf, setStatusChooserOf] = useState<string | null>(null);
    const [showsClosed, setShowsClosed] = useState(false);
    const closeChooserAndRefresh = () => {
        setStatusChooserOf(null);
        onStatusChanged();
    };

    const showGroup = (name: JobApplicationGroupName) => {
        const group = groups.find((candidate) => candidate.name === name);
        if (group === undefined || group.totalCount === 0) return null;
        const hasHiddenRows = name === "awaitingReply" && group.totalCount > group.applications.length;
        return (
            <JobApplicationGroupSection
                group={group}
                statusChooserOf={statusChooserOf}
                onStatusChooserChange={setStatusChooserOf}
                onStatusChanged={closeChooserAndRefresh}
                footer={
                    hasHiddenRows ? (
                        <Button tone="neutral" block onClick={onShowAllAwaiting}>{strings("jobApplications.showMore")}</Button>
                    ) : null
                }
            />
        );
    };

    const hasClosed = groups.some(({ name, totalCount }) => name === "closed" && totalCount > 0);
    return (
        <Stack gap="section-gap">
            {showGroup("needsAction")}
            {showGroup("awaitingReply")}
            {hasClosed ? (
                <Button tone="neutral" block aria-expanded={showsClosed} onClick={() => { setShowsClosed(!showsClosed); }}>
                    {showsClosed ? strings("jobApplications.hideClosed") : strings("jobApplications.showClosed")}
                </Button>
            ) : null}
            {showsClosed ? showGroup("closed") : null}
        </Stack>
    );
}
