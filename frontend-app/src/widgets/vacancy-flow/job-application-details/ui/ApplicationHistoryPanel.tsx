"use client";

import { Panel } from "frontend-shared/ui/panel";
import { Timeline, type TimelineItem } from "frontend-shared/ui/timeline";
import {
    JOB_APPLICATION_STATUS_TONE,
    type JobApplicationDetails,
    type JobApplicationEvent,
} from "@/entities/job-application";
import { useConsoleFormatting, useConsoleStringLookup } from "@/shared/i18n";

export interface ApplicationHistoryPanelProps {
    readonly application: JobApplicationDetails;
}

/** Everything that happened to the application, the oldest first. The last event is the current one. */
export function ApplicationHistoryPanel({ application }: ApplicationHistoryPanelProps) {
    const strings = useConsoleStringLookup();
    const format = useConsoleFormatting();
    const now = new Date();
    const lastPosition = application.history.length - 1;

    const showEvent = (event: JobApplicationEvent, position: number): TimelineItem => {
        const shared = {
            id: String(position),
            date: format.nearbyDay(event.happenedAt, now),
            current: position === lastPosition,
        };
        if (event.kind === "statusChanged") {
            return {
                ...shared,
                title: strings(`applicationStatus.${event.status}`),
                tone: JOB_APPLICATION_STATUS_TONE[event.status],
            };
        }
        return {
            ...shared,
            title: strings(`jobApplicationDetails.${event.kind}`),
            ...(event.kind === "interviewScheduled" && event.interviewAt !== null
                ? { note: format.nearbyDayAndTime(event.interviewAt, now) }
                : {}),
        };
    };

    return (
        <Panel variant="elevated" padding="lg" divided={false} title={strings("jobApplicationDetails.history")}>
            <Timeline label={strings("jobApplicationDetails.history")} items={application.history.map(showEvent)} />
        </Panel>
    );
}
