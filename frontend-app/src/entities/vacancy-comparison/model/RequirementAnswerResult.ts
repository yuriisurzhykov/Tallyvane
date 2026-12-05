import type { RequirementFollowUp } from "./RequirementFollowUp";
import type { VacancyComparison } from "./VacancyComparison";

/** The comparison after an answer, and the follow-up question the server owes, or `null` when it owes none. */
export interface RequirementAnswerResult {
    readonly comparison: VacancyComparison;
    readonly followUp: RequirementFollowUp | null;
}
