import { describe, expect, it } from "vitest";
import { resolveConsoleLanguage } from "./consoleLanguage";

describe("resolveConsoleLanguage", () => {
    it("uses a supported saved choice before the browser preference", () => {
        expect(resolveConsoleLanguage("ru-RU", "en-US,en;q=0.9")).toEqual({ preference: "ru-RU", locale: "ru-RU" });
    });

    it("uses the highest quality supported browser language", () => {
        expect(resolveConsoleLanguage(null, "en-US;q=0.5, ru-RU;q=0.9")).toEqual({ preference: "browser", locale: "ru-RU" });
    });

    it("matches an exact supported language subtag", () => {
        expect(resolveConsoleLanguage(null, "ru;q=0.8, en;q=0.7")).toEqual({ preference: "browser", locale: "ru-RU" });
    });

    it("maps an unsupported region to its supported base language", () => {
        expect(resolveConsoleLanguage(null, "ru-UA, en-GB;q=0.8")).toEqual({ preference: "browser", locale: "ru-RU" });
    });

    it("respects a zero quality for a specific language over a wildcard", () => {
        expect(resolveConsoleLanguage(null, "ru;q=0, *;q=0.8")).toEqual({ preference: "browser", locale: "en-US" });
    });

    it("lets exact zero quality exclude a locale despite a sibling region range", () => {
        expect(resolveConsoleLanguage(null, "ru-UA;q=1, ru-RU;q=0, en-US;q=0.5")).toEqual({ preference: "browser", locale: "en-US" });
    });

    it("rejects malformed quality parameters with multiple equals signs", () => {
        expect(resolveConsoleLanguage(null, "ru-RU;q=0=1, en-US;q=0.5")).toEqual({ preference: "browser", locale: "en-US" });
    });

    it("uses English when no supported browser language is acceptable", () => {
        expect(resolveConsoleLanguage(null, "fr-FR, de-DE")).toEqual({ preference: "browser", locale: "en-US" });
    });

    it("ignores a malformed quality value", () => {
        expect(resolveConsoleLanguage(null, "ru-RU;q=bogus, en-US;q=0.5")).toEqual({ preference: "browser", locale: "en-US" });
    });

    it("ignores an unsupported saved choice", () => {
        expect(resolveConsoleLanguage("ru", "ru-RU")).toEqual({ preference: "browser", locale: "ru-RU" });
    });
});
