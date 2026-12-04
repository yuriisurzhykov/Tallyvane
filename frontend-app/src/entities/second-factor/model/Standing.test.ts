import { describe, expect, it } from "vitest";
import { Standing } from "./Standing";

describe("Standing", () => {
    it("gives the moment the authenticator was turned on", () => {
        const standing = new Standing({
            standing: "active",
            recovery_codes_remaining: 8,
            turned_on_at: "2026-10-03T09:15:00Z",
            recovery_codes_total: 10,
        });

        expect(standing.turnedOnAt()).toEqual(new Date("2026-10-03T09:15:00.000Z"));
    });

    it("gives no moment for turning on when the server did not say it", () => {
        const standing = new Standing({ standing: "off", recovery_codes_remaining: 0 });

        expect(standing.turnedOnAt()).toBeNull();
    });

    it("gives how many recovery codes were issued", () => {
        const standing = new Standing({
            standing: "active",
            recovery_codes_remaining: 8,
            turned_on_at: "2026-10-03T09:15:00Z",
            recovery_codes_total: 10,
        });

        expect(standing.codesIssued()).toBe(10);
    });

    it("gives no number of issued codes when the server did not say it", () => {
        const standing = new Standing({ standing: "retired", recovery_codes_remaining: 3 });

        expect(standing.codesIssued()).toBeNull();
    });
});
