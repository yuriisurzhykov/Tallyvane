import { consolePaths } from "@/shared/config";
import { getServerConsoleI18n } from "@/shared/i18n/server";
import { ConsoleFrame } from "@/widgets/console-frame";
import { JobApplicationPanels } from "@/widgets/vacancy-flow/job-application-details";

export interface JobApplicationDetailsPageProps {
    readonly params: Promise<{ readonly applicationId: string }>;
}

/** One application: its status, résumé, vacancy and history. */
export async function JobApplicationDetailsPage({ params }: JobApplicationDetailsPageProps) {
    const [{ applicationId }, { strings }] = await Promise.all([params, getServerConsoleI18n()]);
    const back = { href: consolePaths.jobApplications, label: strings("jobApplicationDetails.backToApplications") };
    return (
        <ConsoleFrame navigation={{ kind: "screen", closeHref: consolePaths.home, back }}>
            <JobApplicationPanels applicationId={applicationId} />
        </ConsoleFrame>
    );
}
