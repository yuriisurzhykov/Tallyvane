import type { VacancyComparison } from "@/entities/vacancy-comparison";
import type { AskedRequirement } from "./AskedRequirement";
import { selectNextQuestion } from "./selectNextQuestion";

/** What the screen says after an answer, and what it asks next. */
export type AnsweredStep =
    | { readonly reply: "kept"; readonly next: null }
    | { readonly reply: "keptAndAllAnswered"; readonly next: null }
    | { readonly reply: "keptAndNext"; readonly next: AskedRequirement }
    | { readonly reply: "questionAgain"; readonly next: AskedRequirement };

/**
 * The step after an answer to `answered`, given the comparison that came with it. A requirement asked on its own
 * ends the screen. Otherwise the next mandatory question follows; when it is the same requirement, its words gave
 * no fact and it stays open, so only the question is said again.
 */
export function selectAnsweredStep(comparison: VacancyComparison, answered: AskedRequirement): AnsweredStep {
    if (answered.progress === null) return { reply: "kept", next: null };
    const next = selectNextQuestion(comparison);
    if (next === null) return { reply: "keptAndAllAnswered", next: null };
    if (next.requirementId === answered.requirementId) return { reply: "questionAgain", next };
    return { reply: "keptAndNext", next };
}
