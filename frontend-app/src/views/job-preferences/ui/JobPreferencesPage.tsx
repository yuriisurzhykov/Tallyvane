import { PageHeader } from "frontend-shared/ui/page-header";
import { ConsoleFrame } from "@/widgets/console-frame";
import { JobPreferencesForm } from "@/widgets/job-preferences-form";
import { consolePaths } from "@/shared/config";
import { getServerConsoleI18n } from "@/shared/i18n/server";

/** What the person wants from the next job. */
export async function JobPreferencesPage() {
    const { strings } = await getServerConsoleI18n();
    return (
        <ConsoleFrame navigation={{ kind: "screen", closeHref: consolePaths.home }}>
            <PageHeader title={strings("jobPreferences.title")} />
            <JobPreferencesForm />
        </ConsoleFrame>
    );
}
