import { describe, expect, it } from "vitest";
import { formatDayAndMonth, formatNearbyDay, formatNearbyDayAndTime, formatYearRange } from "./formatRussianDates";

const NOW = new Date(2026, 11, 3, 15, 0);

describe("formatNearbyDay", () => {
    it("says сегодня for a moment on the same day", () => {
        expect(formatNearbyDay(new Date(2026, 11, 3, 8, 12), NOW)).toBe("сегодня");
    });

    it("says вчера for a moment on the day before", () => {
        expect(formatNearbyDay(new Date(2026, 11, 2, 21, 40), NOW)).toBe("вчера");
    });

    it("says завтра for a moment on the day after", () => {
        expect(formatNearbyDay(new Date(2026, 11, 4, 9, 0), NOW)).toBe("завтра");
    });

    it("gives the day and the month for a day further back", () => {
        expect(formatNearbyDay(new Date(2026, 9, 10, 21, 40), NOW)).toBe("10 октября");
    });
});

describe("formatNearbyDayAndTime", () => {
    it("joins сегодня and the time of day with a comma", () => {
        expect(formatNearbyDayAndTime(new Date(2026, 11, 3, 8, 12), NOW)).toBe("сегодня, 08:12");
    });

    it("joins the day and month of a distant day and the time of day with a comma", () => {
        expect(formatNearbyDayAndTime(new Date(2026, 9, 10, 21, 40), NOW)).toBe("10 октября, 21:40");
    });
});

describe("formatDayAndMonth", () => {
    it("writes the day and the genitive month name", () => {
        expect(formatDayAndMonth(new Date(2026, 11, 3, 15, 0))).toBe("3 декабря");
    });
});

describe("formatYearRange", () => {
    it("gives one year when the beginning and the end fall in the same year", () => {
        expect(formatYearRange("2023-04", "2023-11")).toBe("2023");
    });

    it("gives both years joined with an en dash when they differ", () => {
        expect(formatYearRange("2023-04", "2025-06")).toBe("2023–2025");
    });

    it("says сейчас when there is no end", () => {
        expect(formatYearRange("2023-04", null)).toBe("2023 – сейчас");
    });

    it("gives an empty text when there is no beginning", () => {
        expect(formatYearRange(null, "2025-06")).toBe("");
    });
});
