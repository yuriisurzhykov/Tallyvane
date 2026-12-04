import { describe, expect, it } from "vitest";
import { findExperienceFact, formatWorkplaceTitle, type WorkExperience } from "./WorkExperience";

const EXPERIENCE: WorkExperience = {
    workplaces: [
        {
            id: "w-1",
            company: "Bank",
            position: "Android developer",
            startedMonth: "2023-04",
            endedMonth: null,
            facts: [{ id: "f-1", category: "project", quote: "Rebuilt the payments screen" }],
        },
    ],
    factsWithoutWorkplace: [{ id: "f-2", category: "mentoring", quote: "Helped a junior with reviews" }],
};

describe("formatWorkplaceTitle", () => {
    it("joins the company and the position", () => {
        expect(formatWorkplaceTitle({ company: "Bank", position: "Android developer" })).toBe("Bank · Android developer");
    });

    it("gives only the company when the position is not known", () => {
        expect(formatWorkplaceTitle({ company: "Bank", position: null })).toBe("Bank");
    });

    it("gives only the position when the company is not known", () => {
        expect(formatWorkplaceTitle({ company: null, position: "Android developer" })).toBe("Android developer");
    });

    it("gives an empty text when neither is known", () => {
        expect(formatWorkplaceTitle({ company: null, position: null })).toBe("");
    });
});

describe("findExperienceFact", () => {
    it("finds a fact that belongs to a workplace", () => {
        expect(findExperienceFact(EXPERIENCE, "f-1")).toEqual({ id: "f-1", category: "project", quote: "Rebuilt the payments screen" });
    });

    it("finds a fact that belongs to no workplace", () => {
        expect(findExperienceFact(EXPERIENCE, "f-2")).toEqual({
            id: "f-2",
            category: "mentoring",
            quote: "Helped a junior with reviews",
        });
    });

    it("gives null for a fact that is not there", () => {
        expect(findExperienceFact(EXPERIENCE, "f-404")).toBeNull();
    });
});
