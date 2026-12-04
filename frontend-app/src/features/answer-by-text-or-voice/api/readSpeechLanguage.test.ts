import { describe, expect, it } from "vitest";
import { createApi } from "frontend-shared/api";
import { readSpeechLanguage } from "./readSpeechLanguage";

function apiAnswering(answer: unknown) {
    return createApi({
        origin: "",
        fetcher: () => Promise.resolve(new Response(JSON.stringify(answer), { status: 200, headers: { "content-type": "application/json" } })),
    });
}

describe("readSpeechLanguage", () => {
    it("gives the first language the browser should recognise", async () => {
        const api = apiAnswering({ kind: "built_into_browser", languages: ["ru-RU", "en-US"] });

        expect(await readSpeechLanguage(api)).toBe("ru-RU");
    });

    it("gives null when the browser recognises speech but names no language", async () => {
        const api = apiAnswering({ kind: "built_into_browser", languages: [] });

        expect(await readSpeechLanguage(api)).toBeNull();
    });

    it("gives null when the backend recognises the speech", async () => {
        const api = apiAnswering({
            kind: "through_backend",
            languages: ["ru-RU"],
            upload_path: "/speech-uploads",
            audio_content_type: "audio/webm",
            maximum_seconds: 60,
        });

        expect(await readSpeechLanguage(api)).toBeNull();
    });
});
