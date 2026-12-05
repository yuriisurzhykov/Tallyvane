"use client";

import { useState } from "react";
import { useApi } from "frontend-shared/api";
import { DateTimeField } from "frontend-shared/ui/date-field";
import { Field } from "frontend-shared/ui/field";
import { JobApplicationDetailsApi, type JobApplicationDetails } from "@/entities/job-application";
import { useServerRequest } from "@/shared/api/client";
import { useConsoleStringLookup } from "@/shared/i18n";
import { formatLocalDateTime } from "../model/formatLocalDateTime";

export interface InterviewTimeFieldProps {
    readonly application: Pick<JobApplicationDetails, "id" | "interviewAt">;
    readonly onScheduled: () => void;
}

/** When the interview is, in the person's own time. It is saved when the person leaves the field. */
export function InterviewTimeField({ application, onScheduled }: InterviewTimeFieldProps) {
    const strings = useConsoleStringLookup();
    const api = useApi();
    const scheduling = useServerRequest();
    const savedValue = application.interviewAt === null ? "" : formatLocalDateTime(application.interviewAt);
    const [typedValue, setTypedValue] = useState(savedValue);

    const scheduleInterview = () => {
        if (typedValue === "" || typedValue === savedValue) return;
        void scheduling.send(async () => {
            const zone = Intl.DateTimeFormat().resolvedOptions().timeZone;
            await new JobApplicationDetailsApi(api).scheduleInterview(application.id, new Date(typedValue), zone);
            onScheduled();
        });
    };

    return (
        <Field
            label={strings("jobApplicationDetails.interviewAt")}
            {...(scheduling.failure === null ? {} : { error: strings("common.saveFailed") })}
        >
            <DateTimeField
                size="lg"
                value={typedValue}
                onChange={(event) => { setTypedValue(event.target.value); }}
                onBlur={scheduleInterview}
            />
        </Field>
    );
}
