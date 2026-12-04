import { describe, expect, it } from "vitest";
import { getConsoleI18n } from "./consoleI18n";

describe("getConsoleI18n", () => {
    it("returns Russian text and date formatting from one locale API", () => {
        const i18n = getConsoleI18n("ru-RU");

        expect(i18n.strings("common.loadFailed")).toBe("Не удалось загрузить. Попробуйте ещё раз.");
        expect(i18n.format.dayAndMonth(new Date(2026, 11, 3))).toBe("3 декабря");
        expect(i18n.format.nearbyDay(new Date(2026, 11, 2), new Date(2026, 11, 3))).toBe("вчера");
        expect(i18n.format.yearRange("2023-04", null)).toBe("2023 – сейчас");
        expect(i18n.format.pluralForm(22, { one: "устройство", few: "устройства", many: "устройств", other: "устройства" })).toBe("устройства");
    });

    it("inserts a variable value literally, without reading replacement patterns such as $$ and $&", () => {
        const i18n = getConsoleI18n("en-US");

        expect(i18n.strings("jobPreferences.removeValue", { value: "$$ and $&" })).toBe("Remove: $$ and $&");
    });

    it("returns English strings and formatting for the English locale", () => {
        const i18n = getConsoleI18n("en-US");

        expect(i18n.strings("common.loadFailed")).toBe("We couldn't load this. Try again.");
        expect(i18n.format.dayAndMonth(new Date(2026, 11, 3))).toBe("December 3");
        expect(i18n.format.yearRange("2023-04", null)).toBe("2023 – present");
    });
});
