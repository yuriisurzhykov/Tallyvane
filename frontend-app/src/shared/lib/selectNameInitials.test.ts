import { describe, expect, it } from "vitest";
import { selectNameInitials } from "./selectNameInitials";

describe("selectNameInitials", () => {
    it("takes the first letter of each of two words in capitals", () => {
        expect(selectNameInitials("Northwind Pay")).toBe("NP");
    });

    it("takes the first two letters of a single word", () => {
        expect(selectNameInitials("Proseware")).toBe("Pr");
    });

    it("gives an empty text for an empty name", () => {
        expect(selectNameInitials("")).toBe("");
    });

    it("ignores spaces around and between the words", () => {
        expect(selectNameInitials("  Northwind   Pay  ")).toBe("NP");
    });
});
