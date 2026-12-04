import { describe, expect, it } from "vitest";
import { selectPluralForm } from "./selectPluralForm";

const FILE_FORMS = { one: "file", other: "files" };

describe("selectPluralForm", () => {
    it("picks the one form for 1", () => {
        expect(selectPluralForm(1, FILE_FORMS)).toBe("file");
    });

    it("picks the other form for 0, 2, 11 and 21", () => {
        expect(selectPluralForm(0, FILE_FORMS)).toBe("files");
        expect(selectPluralForm(2, FILE_FORMS)).toBe("files");
        expect(selectPluralForm(11, FILE_FORMS)).toBe("files");
        expect(selectPluralForm(21, FILE_FORMS)).toBe("files");
    });
});
