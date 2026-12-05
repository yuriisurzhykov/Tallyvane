import { describe, expect, it } from "vitest";
import { createApi } from "frontend-shared/api";
import { WorkplaceEntriesApi } from "./WorkplaceEntriesApi";

function scriptedApi(answer: unknown) {
    const requests: { method: string; url: string; body: unknown }[] = [];
    const api = createApi({
        origin: "",
        fetcher: (input, init) => {
            const body: unknown = typeof init?.body === "string" ? JSON.parse(init.body) : undefined;
            const url = typeof input === "string" ? input : input instanceof URL ? input.href : input.url;
            requests.push({ method: init?.method ?? "GET", url, body });
            return Promise.resolve(new Response(JSON.stringify(answer), { status: 200, headers: { "content-type": "application/json" } }));
        },
    });
    return { api, requests };
}

function wireEntry(id: string, channel: string) {
    return { id, said_at: "2026-12-02T10:00:00Z", channel, words: "Built the billing API.", highlights: [{ start: 12, end: 23 }] };
}

describe("WorkplaceEntriesApi", () => {
    it("reads the entries of one workplace from its path, with the date and the fact positions", async () => {
        const { api, requests } = scriptedApi({ entries: [wireEntry("e-1", "voice")] });

        const entries = await new WorkplaceEntriesApi(api).read("w-1");

        expect(requests[0]).toMatchObject({ method: "GET", url: "/api/v1/workplace-experience/w-1" });
        expect(entries).toEqual([
            {
                id: "e-1",
                saidAt: new Date("2026-12-02T10:00:00Z"),
                channel: "voice",
                words: "Built the billing API.",
                factPositions: [{ start: 12, end: 23 }],
            },
        ]);
    });

    it("translates every channel from the server name to the name used in the app", async () => {
        const { api } = scriptedApi({
            entries: [
                wireEntry("e-1", "voice"),
                wireEntry("e-2", "typed"),
                wireEntry("e-3", "document_import"),
                wireEntry("e-4", "requirement_answer"),
                wireEntry("e-5", "fact_correction"),
                wireEntry("e-6", "resume_line_edit"),
            ],
        });

        const entries = await new WorkplaceEntriesApi(api).read("w-1");

        expect(entries.map(({ channel }) => channel)).toEqual([
            "voice",
            "typed",
            "documentImport",
            "requirementAnswer",
            "factCorrection",
            "resumeLineEdit",
        ]);
    });
});
