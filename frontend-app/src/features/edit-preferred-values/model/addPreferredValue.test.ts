import { describe, expect, it } from "vitest";
import { addPreferredValue } from "./addPreferredValue";

describe("addPreferredValue", () => {
    it("adds the value at the end of the list", () => {
        expect(addPreferredValue(["Москва"], "Берлин")).toEqual(["Москва", "Берлин"]);
    });

    it("removes the spaces around the typed value", () => {
        expect(addPreferredValue(["Москва"], "  Берлин  ")).toEqual(["Москва", "Берлин"]);
    });

    it("does not change the list when the typed value is blank", () => {
        const values = ["Москва"];

        expect(addPreferredValue(values, "   ")).toBe(values);
    });

    it("does not change the list when the value is already there in another letter case", () => {
        const values = ["Москва"];

        expect(addPreferredValue(values, "МОСКВА")).toBe(values);
    });
});
