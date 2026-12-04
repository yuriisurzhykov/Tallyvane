import { PageHeader } from "frontend-shared/ui/page-header";
import { ConsoleFrame } from "@/widgets/console-frame";
import { JobPreferencesForm } from "@/widgets/job-preferences-form";
import { consolePaths } from "@/shared/config";
import { useConsoleStrings } from "@/shared/i18n";

/** What the person wants from the next job. */
export function JobPreferencesPage() {
    const t = useConsoleStrings("jobPreferences");
    return (
        <ConsoleFrame navigation={{ kind: "screen", closeHref: consolePaths.home }}>
            <PageHeader title={t("title")} />
            <JobPreferencesForm />
        </ConsoleFrame>
    );
}
