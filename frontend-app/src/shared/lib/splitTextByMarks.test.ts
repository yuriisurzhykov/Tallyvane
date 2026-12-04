import { describe, expect, it } from "vitest";
import { splitTextByMarks } from "./splitTextByMarks";

const TEXT = "abcdef";

describe("splitTextByMarks", () => {
    it("gives one plain part for a text without marks", () => {
        expect(splitTextByMarks(TEXT, [])).toEqual([{ start: 0, text: "abcdef", meaning: null }]);
    });

    it("cuts out a mark at the start, in the middle and at the end", () => {
        const parts = splitTextByMarks(TEXT, [
            { start: 0, end: 1, meaning: "first" },
            { start: 2, end: 4, meaning: "middle" },
            { start: 5, end: 6, meaning: "last" },
        ]);

        expect(parts).toEqual([
            { start: 0, text: "a", meaning: "first" },
            { start: 1, text: "b", meaning: null },
            { start: 2, text: "cd", meaning: "middle" },
            { start: 4, text: "e", meaning: null },
            { start: 5, text: "f", meaning: "last" },
        ]);
    });

    it("skips a mark that begins before the previous mark ends", () => {
        const parts = splitTextByMarks(TEXT, [
            { start: 0, end: 3, meaning: "kept" },
            { start: 2, end: 5, meaning: "skipped" },
        ]);

        expect(parts).toEqual([
            { start: 0, text: "abc", meaning: "kept" },
            { start: 3, text: "def", meaning: null },
        ]);
    });

    it("skips a mark that lies outside the text", () => {
        const parts = splitTextByMarks(TEXT, [{ start: 4, end: 9, meaning: "outside" }]);

        expect(parts).toEqual([{ start: 0, text: "abcdef", meaning: null }]);
    });

    it("gives parts whose texts join back into the original text", () => {
        const parts = splitTextByMarks(TEXT, [
            { start: 1, end: 2, meaning: "b" },
            { start: 4, end: 5, meaning: "e" },
        ]);

        expect(parts.map((part) => part.text).join("")).toBe(TEXT);
    });
});
