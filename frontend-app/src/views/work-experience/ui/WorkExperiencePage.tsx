import { PageHeader } from "frontend-shared/ui/page-header";
import { ExperienceTellingDock } from "@/features/start-experience-telling";
import { consolePaths } from "@/shared/config";
import { getServerConsoleI18n } from "@/shared/i18n/server";
import { ConsoleFrame } from "@/widgets/console-frame";
import { WorkExperienceList } from "@/widgets/work-experience-list";

/** Everything the person has told about their work. */
export async function WorkExperiencePage() {
    const { strings } = await getServerConsoleI18n();
    return (
        <ConsoleFrame navigation={{ kind: "screen", closeHref: consolePaths.home }} leavesRoomForDock>
            <PageHeader title={strings("workExperience.title")} />
            <WorkExperienceList />
            <ExperienceTellingDock questionKey="addition" />
        </ConsoleFrame>
    );
}
