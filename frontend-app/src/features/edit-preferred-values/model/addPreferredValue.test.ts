import { describe, expect, it } from "vitest";
import { addPreferredValue } from "./addPreferredValue";

describe("addPreferredValue", () => {
    it("adds the value at the end of the list", () => {
        expect(addPreferredValue(["Seattle"], "Portland")).toEqual(["Seattle", "Portland"]);
    });

    it("removes the spaces around the typed value", () => {
        expect(addPreferredValue(["Seattle"], "  Portland  ")).toEqual(["Seattle", "Portland"]);
    });

    it("does not change the list when the typed value is blank", () => {
        const values = ["Seattle"];

        expect(addPreferredValue(values, "   ")).toBe(values);
    });

    it("does not change the list when the value is already there in another letter case", () => {
        const values = ["Seattle"];

        expect(addPreferredValue(values, "SEATTLE")).toBe(values);
    });
});
