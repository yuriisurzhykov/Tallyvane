import { describe, expect, it } from "vitest";
import type { RequirementFollowUp } from "@/entities/vacancy-comparison";
import { toCompanyQuestion } from "./toCompanyQuestion";

const followUp: RequirementFollowUp = {
    text: "Which company was the project for?",
    entryId: "entry-7",
};

describe("toCompanyQuestion", () => {
    it("asks about the company and keeps the text and the entry of the follow-up", () => {
        expect(toCompanyQuestion(followUp)).toEqual({
            detail: "company",
            text: "Which company was the project for?",
            entryId: "entry-7",
            workplaceId: null,
        });
    });
});
