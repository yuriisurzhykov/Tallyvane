import { ConsoleFrame } from "@/widgets/console-frame";
import { RequirementQuestionsOfVacancy } from "@/widgets/vacancy-flow/requirement-questions";
import { consolePaths } from "@/shared/config";

export interface RequirementQuestionsPageProps {
    readonly params: Promise<{ readonly vacancyId: string }>;
    readonly searchParams: Promise<{ readonly requirement?: string }>;
}

/** Questions about what the vacancy asks for and the person has not told yet. */
export async function RequirementQuestionsPage({ params, searchParams }: RequirementQuestionsPageProps) {
    const { vacancyId } = await params;
    const { requirement } = await searchParams;
    return (
        <ConsoleFrame navigation={{ kind: "screen", closeHref: consolePaths.vacancyComparison(vacancyId) }}>
            <RequirementQuestionsOfVacancy vacancyId={vacancyId} chosenRequirementId={requirement ?? null} />
        </ConsoleFrame>
    );
}
