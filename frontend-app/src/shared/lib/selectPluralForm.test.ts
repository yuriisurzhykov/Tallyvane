import { describe, expect, it } from "vitest";
import { selectPluralForm } from "./selectPluralForm";

const ENGLISH_FILE_FORMS = { one: "file", few: "files", many: "files", other: "files" };
const RUSSIAN_FILE_FORMS = { one: "файл", few: "файла", many: "файлов", other: "файла" };

describe("selectPluralForm", () => {
    it("picks the one form for 1", () => {
        expect(selectPluralForm(1, ENGLISH_FILE_FORMS)).toBe("file");
    });

    it("picks the other form for 0, 2, 11 and 21", () => {
        expect(selectPluralForm(0, ENGLISH_FILE_FORMS)).toBe("files");
        expect(selectPluralForm(2, ENGLISH_FILE_FORMS)).toBe("files");
        expect(selectPluralForm(11, ENGLISH_FILE_FORMS)).toBe("files");
        expect(selectPluralForm(21, ENGLISH_FILE_FORMS)).toBe("files");
    });

    it("selects Russian one, few and many forms", () => {
        expect(selectPluralForm(21, RUSSIAN_FILE_FORMS, "ru-RU")).toBe("файл");
        expect(selectPluralForm(22, RUSSIAN_FILE_FORMS, "ru-RU")).toBe("файла");
        expect(selectPluralForm(25, RUSSIAN_FILE_FORMS, "ru-RU")).toBe("файлов");
    });
});
