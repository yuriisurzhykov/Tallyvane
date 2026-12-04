import { describe, expect, it } from "vitest";
import { formatDayAndMonth, formatNearbyDay, formatNearbyDayAndTime, formatYearRange } from "./formatDates";

const NOW = new Date(2026, 11, 3, 15, 0);

describe("formatNearbyDay", () => {
    it("says today for a moment on the same day", () => {
        expect(formatNearbyDay(new Date(2026, 11, 3, 8, 12), NOW)).toBe("today");
    });

    it("says yesterday for a moment on the day before", () => {
        expect(formatNearbyDay(new Date(2026, 11, 2, 21, 40), NOW)).toBe("yesterday");
    });

    it("says tomorrow for a moment on the day after", () => {
        expect(formatNearbyDay(new Date(2026, 11, 4, 9, 0), NOW)).toBe("tomorrow");
    });

    it("gives the month and the day for a day further back", () => {
        expect(formatNearbyDay(new Date(2026, 9, 10, 21, 40), NOW)).toBe("October 10");
    });
});

/** Which space `Intl` puts before AM and PM depends on the ICU version, so every kind reads as a plain one. */
function withPlainSpaces(text: string): string {
    return text.replace(/\s/g, " ");
}

describe("formatNearbyDayAndTime", () => {
    it("joins today and the time of day with a comma", () => {
        const text = formatNearbyDayAndTime(new Date(2026, 11, 3, 8, 12), NOW);

        expect(withPlainSpaces(text)).toBe("today, 8:12 AM");
    });

    it("joins the month and day of a distant day and the time of day with a comma", () => {
        const text = formatNearbyDayAndTime(new Date(2026, 9, 10, 21, 40), NOW);

        expect(withPlainSpaces(text)).toBe("October 10, 9:40 PM");
    });
});

describe("formatDayAndMonth", () => {
    it("writes the month name before the day", () => {
        expect(formatDayAndMonth(new Date(2026, 11, 3, 15, 0))).toBe("December 3");
    });
});

describe("formatYearRange", () => {
    it("gives one year when the beginning and the end fall in the same year", () => {
        expect(formatYearRange("2023-04", "2023-11")).toBe("2023");
    });

    it("gives both years joined with an en dash when they differ", () => {
        expect(formatYearRange("2023-04", "2025-06")).toBe("2023–2025");
    });

    it("says present when there is no end", () => {
        expect(formatYearRange("2023-04", null)).toBe("2023 – present");
    });

    it("gives an empty text when there is no beginning", () => {
        expect(formatYearRange(null, "2025-06")).toBe("");
    });
});
