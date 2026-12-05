"use client";

import { useCallback } from "react";
import { useApi } from "frontend-shared/api";
import { PageHeader } from "frontend-shared/ui/page-header";
import { JobApplicationDetailsApi } from "@/entities/job-application";
import { VacanciesApi } from "@/entities/vacancy";
import { useServerResource } from "@/shared/api/client";
import { useConsoleStringLookup } from "@/shared/i18n";
import { ServerResourceView } from "@/shared/ui";
import { ApplicationHistoryPanel } from "./ApplicationHistoryPanel";
import { ApplicationResumePanel } from "./ApplicationResumePanel";
import { ApplicationStatusPanel } from "./ApplicationStatusPanel";
import { VacancyTextPanel } from "./VacancyTextPanel";

export interface JobApplicationPanelsProps {
    readonly applicationId: string;
}

/** One application and the vacancy it is for: the header and every card of the screen. */
export function JobApplicationPanels({ applicationId }: JobApplicationPanelsProps) {
    const strings = useConsoleStringLookup();
    const api = useApi();
    const readApplication = useCallback(async () => {
        const application = await new JobApplicationDetailsApi(api).read(applicationId);
        const vacancy = await new VacanciesApi(api).read(application.vacancyId);
        return { application, vacancy };
    }, [api, applicationId]);
    const details = useServerResource(readApplication);

    return (
        <ServerResourceView resource={details}>
            {({ application, vacancy }) => (
                <>
                    <PageHeader
                        title={application.company ?? strings("jobApplications.unnamedCompany")}
                        {...(application.position === null ? {} : { subtitle: application.position })}
                    />
                    <ApplicationStatusPanel application={application} onChanged={details.refresh} />
                    <ApplicationResumePanel vacancyId={application.vacancyId} />
                    <VacancyTextPanel vacancyText={vacancy.text} />
                    <ApplicationHistoryPanel application={application} />
                </>
            )}
        </ServerResourceView>
    );
}
