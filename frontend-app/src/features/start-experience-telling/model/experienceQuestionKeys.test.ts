import { describe, expect, it } from "vitest";
import { selectExperienceQuestionKey } from "./experienceQuestionKeys";

describe("selectExperienceQuestionKey", () => {
    it("returns the known question key named in the address", () => {
        expect(selectExperienceQuestionKey("newAtWork")).toBe("newAtWork");
    });

    it("falls back to the addition for an unknown question key", () => {
        expect(selectExperienceQuestionKey("notAQuestion")).toBe("addition");
    });

    it("falls back to the addition when the address names no question", () => {
        expect(selectExperienceQuestionKey(undefined)).toBe("addition");
    });
});
