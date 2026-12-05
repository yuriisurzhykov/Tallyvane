import { describe, expect, it } from "vitest";
import type { VacancyComparison } from "@/entities/vacancy-comparison";
import type { AskedRequirement } from "./AskedRequirement";
import { selectAnsweredStep } from "./selectAnsweredStep";

const OFFLINE_QUESTION: AskedRequirement = {
    requirementId: "req-offline",
    phrase: "design an offline mode",
    progress: { number: 1, totalCount: 2 },
};

function comparisonNextAsking(nextRequirementId: string | null): VacancyComparison {
    return {
        company: "Acme",
        position: "Engineer",
        coveredCount: 1,
        requiredCount: 2,
        openQuestionCount: 1,
        isOutdated: false,
        requirements: [],
        nextQuestion:
            nextRequirementId === null
                ? null
                : { requirementId: nextRequirementId, phrase: "Code review", number: 2, totalCount: 2 },
    };
}

describe("selectAnsweredStep", () => {
    it("says only that it was kept when the question was asked about one requirement", () => {
        const step = selectAnsweredStep(comparisonNextAsking("req-review"), { ...OFFLINE_QUESTION, progress: null });

        expect(step).toEqual({ reply: "kept", next: null });
    });

    it("says every mandatory requirement is answered when no question is left", () => {
        expect(selectAnsweredStep(comparisonNextAsking(null), OFFLINE_QUESTION)).toEqual({
            reply: "keptAndAllAnswered",
            next: null,
        });
    });

    it("says it was kept and asks the next requirement when that one is different", () => {
        const step = selectAnsweredStep(comparisonNextAsking("req-review"), OFFLINE_QUESTION);

        expect(step).toEqual({
            reply: "keptAndNext",
            next: { requirementId: "req-review", phrase: "Code review", progress: { number: 2, totalCount: 2 } },
        });
    });

    it("asks the same requirement again without saying it was kept when it stays open", () => {
        const step = selectAnsweredStep(comparisonNextAsking("req-offline"), OFFLINE_QUESTION);

        expect(step.reply).toBe("questionAgain");
        expect(step.next?.requirementId).toBe("req-offline");
    });
});
