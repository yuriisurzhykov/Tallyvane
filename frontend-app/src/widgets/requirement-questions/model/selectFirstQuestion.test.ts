import { describe, expect, it } from "vitest";
import type { ComparedRequirement, VacancyComparison } from "@/entities/vacancy-comparison";
import { selectFirstQuestion } from "./selectFirstQuestion";

const VACANCY_TEXT = "We need someone to design an offline mode for the app and to test it.";
const OFFLINE_PHRASE = "design an offline mode";

function requirementWith(overrides: Partial<ComparedRequirement>): ComparedRequirement {
    return {
        id: "req-offline",
        column: "requiredMissing",
        summary: "Offline mode design",
        level: "missing",
        evidence: null,
        start: VACANCY_TEXT.indexOf(OFFLINE_PHRASE),
        end: VACANCY_TEXT.indexOf(OFFLINE_PHRASE) + OFFLINE_PHRASE.length,
        ...overrides,
    };
}

function comparisonWith(overrides: Partial<VacancyComparison>): VacancyComparison {
    return {
        company: "Acme",
        position: "Engineer",
        coveredCount: 0,
        requiredCount: 2,
        openQuestionCount: 2,
        isOutdated: false,
        requirements: [requirementWith({})],
        nextQuestion: { requirementId: "req-offline", phrase: "Offline mode design", number: 1, totalCount: 2 },
        ...overrides,
    };
}

describe("selectFirstQuestion", () => {
    it("asks the next mandatory question with its number when nothing was chosen", () => {
        const question = selectFirstQuestion(comparisonWith({}), VACANCY_TEXT, null);

        expect(question).toEqual({
            requirementId: "req-offline",
            phrase: "Offline mode design",
            progress: { number: 1, totalCount: 2 },
        });
    });

    it("gives null when nothing was chosen and no mandatory question is left", () => {
        expect(selectFirstQuestion(comparisonWith({ nextQuestion: null }), VACANCY_TEXT, null)).toBeNull();
    });

    it("asks the chosen requirement in the vacancy's own words, without a number", () => {
        const question = selectFirstQuestion(comparisonWith({}), VACANCY_TEXT, "req-offline");

        expect(question).toEqual({ requirementId: "req-offline", phrase: OFFLINE_PHRASE, progress: null });
    });

    it("asks the chosen requirement even when another mandatory question is next", () => {
        const comparison = comparisonWith({
            requirements: [requirementWith({}), requirementWith({ id: "req-other", start: 0, end: 2 })],
            nextQuestion: { requirementId: "req-other", phrase: "Something else", number: 1, totalCount: 2 },
        });

        expect(selectFirstQuestion(comparison, VACANCY_TEXT, "req-offline")?.requirementId).toBe("req-offline");
    });

    it("gives null for a chosen requirement whose level is present", () => {
        const comparison = comparisonWith({ requirements: [requirementWith({ level: "present", evidence: "Built it" })] });

        expect(selectFirstQuestion(comparison, VACANCY_TEXT, "req-offline")).toBeNull();
    });

    it("asks a chosen requirement whose level is partial", () => {
        const comparison = comparisonWith({ requirements: [requirementWith({ level: "partial" })] });

        expect(selectFirstQuestion(comparison, VACANCY_TEXT, "req-offline")?.phrase).toBe(OFFLINE_PHRASE);
    });

    it("gives null for a chosen requirement the comparison does not know", () => {
        expect(selectFirstQuestion(comparisonWith({}), VACANCY_TEXT, "req-unknown")).toBeNull();
    });
});
