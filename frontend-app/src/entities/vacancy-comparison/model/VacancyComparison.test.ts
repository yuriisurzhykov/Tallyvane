import { describe, expect, it } from "vitest";
import { selectRequirementTone } from "./VacancyComparison";

describe("selectRequirementTone", () => {
    it("shows a required requirement the experience covers in success colour", () => {
        expect(selectRequirementTone({ level: "present", column: "requiredCovered" })).toBe("success");
    });

    it("shows a nice-to-have requirement the experience covers in success colour", () => {
        expect(selectRequirementTone({ level: "present", column: "niceToHave" })).toBe("success");
    });

    it("shows a required requirement the experience partly covers in attention colour", () => {
        expect(selectRequirementTone({ level: "partial", column: "requiredMissing" })).toBe("attention");
    });

    it("shows a nice-to-have requirement the experience partly covers in attention colour", () => {
        expect(selectRequirementTone({ level: "partial", column: "niceToHave" })).toBe("attention");
    });

    it("shows a required requirement with nothing told about it in danger colour", () => {
        expect(selectRequirementTone({ level: "missing", column: "requiredMissing" })).toBe("danger");
    });

    it("shows a nice-to-have requirement with nothing told about it in neutral colour", () => {
        expect(selectRequirementTone({ level: "missing", column: "niceToHave" })).toBe("neutral");
    });

    it("shows a required requirement the person has never had in neutral colour", () => {
        expect(selectRequirementTone({ level: "neverHad", column: "requiredMissing" })).toBe("neutral");
    });

    it("shows a nice-to-have requirement the person has never had in neutral colour", () => {
        expect(selectRequirementTone({ level: "neverHad", column: "niceToHave" })).toBe("neutral");
    });
});
