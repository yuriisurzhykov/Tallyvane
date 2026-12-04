import { describe, expect, it } from "vitest";
import { selectPluralForm } from "./selectPluralForm";

const FILE_FORMS = { one: "файл", few: "файла", many: "файлов" };

describe("selectPluralForm", () => {
    it("picks the one form for 1 and 21", () => {
        expect(selectPluralForm(1, FILE_FORMS)).toBe("файл");
        expect(selectPluralForm(21, FILE_FORMS)).toBe("файл");
    });

    it("picks the few form for 2, 4 and 22", () => {
        expect(selectPluralForm(2, FILE_FORMS)).toBe("файла");
        expect(selectPluralForm(4, FILE_FORMS)).toBe("файла");
        expect(selectPluralForm(22, FILE_FORMS)).toBe("файла");
    });

    it("picks the many form for 0, 5, 11 and 25", () => {
        expect(selectPluralForm(0, FILE_FORMS)).toBe("файлов");
        expect(selectPluralForm(5, FILE_FORMS)).toBe("файлов");
        expect(selectPluralForm(11, FILE_FORMS)).toBe("файлов");
        expect(selectPluralForm(25, FILE_FORMS)).toBe("файлов");
    });
});
