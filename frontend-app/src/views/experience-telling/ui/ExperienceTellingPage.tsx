import { selectExperienceQuestionKey } from "@/features/start-experience-telling";
import { consolePaths } from "@/shared/config";
import { getServerConsoleI18n } from "@/shared/i18n/server";
import { ConsoleFrame } from "@/widgets/console-frame";
import { ExperienceTelling } from "@/widgets/experience-telling";

export interface ExperienceTellingPageProps {
    /** A repeated parameter arrives as an array; only a single value is read. */
    readonly searchParams: Promise<{ readonly mode?: string | string[]; readonly question?: string | string[] }>;
}

/** A conversation about the person's work, opened by the question in the address. */
export async function ExperienceTellingPage({ searchParams }: ExperienceTellingPageProps) {
    const { mode, question } = await searchParams;
    const { strings } = await getServerConsoleI18n();
    const questionKey = selectExperienceQuestionKey(typeof question === "string" ? question : undefined);
    const closeHref = questionKey === "addition" ? consolePaths.workExperience : consolePaths.home;
    return (
        <ConsoleFrame navigation={{ kind: "screen", closeHref }}>
            <ExperienceTelling
                openingQuestion={strings(`experienceQuestions.${questionKey}`)}
                initialMode={mode === "voice" ? "voice" : "text"}
            />
        </ConsoleFrame>
    );
}
