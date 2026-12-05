import { ConsoleFrame } from "@/widgets/console-frame";
import { NewVacancyCheck } from "@/widgets/vacancy-flow/vacancy-check";
import { consolePaths } from "@/shared/config";

export interface VacancyCheckPageProps {
    readonly params: Promise<{ readonly vacancyId: string }>;
}

/** A new vacancy on its way to the comparison. */
export async function VacancyCheckPage({ params }: VacancyCheckPageProps) {
    const { vacancyId } = await params;
    return (
        <ConsoleFrame navigation={{ kind: "screen", closeHref: consolePaths.jobApplications }}>
            <NewVacancyCheck vacancyId={vacancyId} />
        </ConsoleFrame>
    );
}
