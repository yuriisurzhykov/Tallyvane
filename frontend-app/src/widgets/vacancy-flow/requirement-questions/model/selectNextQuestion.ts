import type { VacancyComparison } from "@/entities/vacancy-comparison";
import type { AskedRequirement } from "./AskedRequirement";

/** The next mandatory question of the comparison, or `null` when there is none. */
export function selectNextQuestion({ nextQuestion }: VacancyComparison): AskedRequirement | null {
    if (nextQuestion === null) return null;
    return {
        requirementId: nextQuestion.requirementId,
        phrase: nextQuestion.phrase,
        progress: { number: nextQuestion.number, totalCount: nextQuestion.totalCount },
    };
}
