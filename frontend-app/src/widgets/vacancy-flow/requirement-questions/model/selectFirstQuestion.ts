import type { VacancyComparison } from "@/entities/vacancy-comparison";
import type { AskedRequirement } from "./AskedRequirement";
import { selectNextQuestion } from "./selectNextQuestion";

/**
 * What to ask when the screen opens: the requirement the person pressed, or the next mandatory one. A pressed
 * requirement is asked in the vacancy's own words, and one the experience already covers is not asked at all.
 */
export function selectFirstQuestion(
    comparison: VacancyComparison,
    vacancyText: string,
    chosenRequirementId: string | null,
): AskedRequirement | null {
    if (chosenRequirementId === null) return selectNextQuestion(comparison);
    const chosen = comparison.requirements.find(({ id }) => id === chosenRequirementId);
    if (chosen === undefined || chosen.level === "present") return null;
    return { requirementId: chosen.id, phrase: vacancyText.slice(chosen.start, chosen.end), progress: null };
}
