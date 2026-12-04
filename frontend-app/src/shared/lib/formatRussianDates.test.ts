import { describe, expect, it } from "vitest";
import {
    formatRussianDayAndMonth,
    formatRussianNearbyDay,
    formatRussianNearbyDayAndTime,
    formatRussianTimeOfDay,
    formatRussianYearRange,
} from "./formatRussianDates";

const NOW = new Date(2026, 11, 3, 15, 0);

describe("formatRussianNearbyDay", () => {
    it("says today for a moment on the same day", () => {
        expect(formatRussianNearbyDay(new Date(2026, 11, 3, 8, 12), NOW)).toBe("сегодня");
    });

    it("says yesterday for a moment on the day before", () => {
        expect(formatRussianNearbyDay(new Date(2026, 11, 2, 21, 40), NOW)).toBe("вчера");
    });

    it("says tomorrow for a moment on the day after", () => {
        expect(formatRussianNearbyDay(new Date(2026, 11, 4, 9, 0), NOW)).toBe("завтра");
    });

    it("gives the month and day for a more distant day", () => {
        expect(formatRussianNearbyDay(new Date(2026, 9, 10, 21, 40), NOW)).toBe("10 октября");
    });
});

describe("formatRussianNearbyDayAndTime", () => {
    it("joins today and the time of day with a comma", () => {
        expect(formatRussianNearbyDayAndTime(new Date(2026, 11, 3, 8, 12), NOW)).toBe("сегодня, 08:12");
    });
});

describe("formatRussianDayAndMonth", () => {
    it("writes the day before the month name", () => {
        expect(formatRussianDayAndMonth(new Date(2026, 11, 3, 15, 0))).toBe("3 декабря");
    });
});

describe("formatRussianTimeOfDay", () => {
    it("writes the time in a 24-hour clock", () => {
        expect(formatRussianTimeOfDay(new Date(2026, 11, 3, 8, 12))).toBe("08:12");
    });
});

describe("formatRussianYearRange", () => {
    it("gives one year when the beginning and end fall in the same year", () => {
        expect(formatRussianYearRange("2023-04", "2023-11")).toBe("2023");
    });

    it("gives both years joined with an en dash when they differ", () => {
        expect(formatRussianYearRange("2023-04", "2025-06")).toBe("2023–2025");
    });

    it("says now when there is no end", () => {
        expect(formatRussianYearRange("2023-04", null)).toBe("2023 – сейчас");
    });

    it("gives empty text when there is no beginning", () => {
        expect(formatRussianYearRange(null, "2025-06")).toBe("");
    });
});
