import { describe, expect, it } from "vitest";
import { formatRecordingTime } from "./formatRecordingTime";

describe("formatRecordingTime", () => {
    it("shows 0:00 before the first second has passed", () => {
        expect(formatRecordingTime(0)).toBe("0:00");
    });

    it("pads the seconds to two digits", () => {
        expect(formatRecordingTime(7)).toBe("0:07");
    });

    it("counts a full minute as one minute and no seconds", () => {
        expect(formatRecordingTime(60)).toBe("1:00");
    });

    it("keeps the seconds after the minute", () => {
        expect(formatRecordingTime(80)).toBe("1:20");
    });

    it("lets the minutes grow past nine", () => {
        expect(formatRecordingTime(605)).toBe("10:05");
    });
});
