import { describe, expect, it } from "vitest";
import { selectRussianPluralForm } from "./selectRussianPluralForm";

const FILE_FORMS = { one: "файл", few: "файла", many: "файлов" };

describe("selectRussianPluralForm", () => {
    it("picks the one form for 1 and 21", () => {
        expect(selectRussianPluralForm(1, FILE_FORMS)).toBe("файл");
        expect(selectRussianPluralForm(21, FILE_FORMS)).toBe("файл");
    });

    it("picks the few form for 2, 4 and 22", () => {
        expect(selectRussianPluralForm(2, FILE_FORMS)).toBe("файла");
        expect(selectRussianPluralForm(4, FILE_FORMS)).toBe("файла");
        expect(selectRussianPluralForm(22, FILE_FORMS)).toBe("файла");
    });

    it("picks the many form for 0, 5, 11 and 25", () => {
        expect(selectRussianPluralForm(0, FILE_FORMS)).toBe("файлов");
        expect(selectRussianPluralForm(5, FILE_FORMS)).toBe("файлов");
        expect(selectRussianPluralForm(11, FILE_FORMS)).toBe("файлов");
        expect(selectRussianPluralForm(25, FILE_FORMS)).toBe("файлов");
    });
});
