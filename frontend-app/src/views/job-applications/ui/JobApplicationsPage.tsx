import { PageHeader } from "frontend-shared/ui/page-header";
import { NewVacancyPanel } from "@/features/save-new-vacancy";
import { consolePaths } from "@/shared/config";
import { getServerConsoleI18n } from "@/shared/i18n/server";
import { ConsoleFrame } from "@/widgets/console-frame";
import { JobApplicationGroups } from "@/widgets/vacancy-flow/job-application-groups";

/** Every vacancy the person has brought and where each application stands. */
export async function JobApplicationsPage() {
    const { strings } = await getServerConsoleI18n();
    return (
        <ConsoleFrame navigation={{ kind: "screen", closeHref: consolePaths.home }}>
            <PageHeader title={strings("jobApplications.title")} />
            <NewVacancyPanel />
            <JobApplicationGroups />
        </ConsoleFrame>
    );
}
