import { describe, expect, it } from "vitest";
import type { ExperienceFact } from "./WorkExperience";
import { markFactsInWords, type ExperienceEntry } from "./ExperienceEntry";

const BILLING_FACT: ExperienceFact = { id: "f-1", category: "project", quote: "billing API" };
const TEAM_FACT: ExperienceFact = { id: "f-2", category: "mentoring", quote: "Led a team of four" };
const COSTS_FACT: ExperienceFact = { id: "f-3", category: "result", quote: "Cut costs by 30 percent" };

function entryWithWords(words: string, factPositions: ExperienceEntry["factPositions"]): ExperienceEntry {
    return { id: "e-1", saidAt: new Date("2026-12-02T10:00:00Z"), channel: "voice", words, factPositions };
}

describe("markFactsInWords", () => {
    it("finds the fact whose quote is the text at the position and marks that place", () => {
        const entry = entryWithWords("I built the billing API.", [{ start: 12, end: 23 }]);

        expect(markFactsInWords(entry, [BILLING_FACT])).toEqual([{ start: 12, end: 23, meaning: BILLING_FACT }]);
    });

    it("skips a position whose text is the quote of no fact", () => {
        const entry = entryWithWords("I built the billing API.", [{ start: 0, end: 1 }]);

        expect(markFactsInWords(entry, [BILLING_FACT])).toEqual([]);
    });

    it("keeps two facts in the order of their places in the words", () => {
        const words = "Led a team of four. Cut costs by 30 percent.";
        const entry = entryWithWords(words, [
            { start: 0, end: "Led a team of four".length },
            { start: words.indexOf("Cut costs"), end: words.indexOf("Cut costs") + "Cut costs by 30 percent".length },
        ]);

        const marks = markFactsInWords(entry, [COSTS_FACT, TEAM_FACT]);

        expect(marks.map(({ meaning }) => meaning)).toEqual([TEAM_FACT, COSTS_FACT]);
    });
});
