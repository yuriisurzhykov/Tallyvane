import { ConsoleFrame } from "@/widgets/console-frame";
import { VacancyComparisonBoard } from "@/widgets/vacancy-flow/vacancy-comparison-board";
import { consolePaths } from "@/shared/config";
import { getServerConsoleI18n } from "@/shared/i18n/server";

export interface VacancyComparisonPageProps {
    readonly params: Promise<{ readonly vacancyId: string }>;
}

/** What the vacancy asks for and what the person has. */
export async function VacancyComparisonPage({ params }: VacancyComparisonPageProps) {
    const { vacancyId } = await params;
    const { strings } = await getServerConsoleI18n();
    return (
        <ConsoleFrame
            navigation={{
                kind: "screen",
                closeHref: consolePaths.home,
                back: { href: consolePaths.jobApplications, label: strings("vacancyComparison.backToApplications") },
                backPlacement: "header",
            }}
            width="product-wide"
            leavesRoomForDock
        >
            <VacancyComparisonBoard vacancyId={vacancyId} />
        </ConsoleFrame>
    );
}
