import { describe, expect, it } from "vitest";
import { formatLocalDateTime } from "./formatLocalDateTime";

describe("formatLocalDateTime", () => {
    it("writes the date and the time as the device clock reads them", () => {
        expect(formatLocalDateTime(new Date(2026, 0, 5, 9, 7))).toBe("2026-01-05T09:07");
    });
});
