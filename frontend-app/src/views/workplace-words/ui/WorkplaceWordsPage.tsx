import { ExperienceTellingDock } from "@/features/start-experience-telling";
import { consolePaths } from "@/shared/config";
import { getServerConsoleI18n } from "@/shared/i18n/server";
import { ConsoleFrame } from "@/widgets/console-frame";
import { WorkplaceWords } from "@/widgets/workplace-words";

export interface WorkplaceWordsPageProps {
    readonly params: Promise<{ readonly workplaceId: string }>;
    /** Next gives an array when the address repeats the parameter, so only a single value is taken. */
    readonly searchParams: Promise<{ readonly fact?: string | readonly string[] }>;
}

/** What the person said about one workplace. */
export async function WorkplaceWordsPage({ params, searchParams }: WorkplaceWordsPageProps) {
    const { workplaceId } = await params;
    const { fact } = await searchParams;
    const { strings } = await getServerConsoleI18n();
    const back = { href: consolePaths.workExperience, label: strings("workplaceWords.backToExperience") };
    return (
        <ConsoleFrame navigation={{ kind: "screen", closeHref: consolePaths.home, back }} leavesRoomForDock>
            <WorkplaceWords workplaceId={workplaceId} activeFactId={typeof fact === "string" ? fact : null} />
            <ExperienceTellingDock questionKey="addition" />
        </ConsoleFrame>
    );
}
