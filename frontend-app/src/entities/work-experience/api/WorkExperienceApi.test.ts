import { describe, expect, it } from "vitest";
import { createApi } from "frontend-shared/api";
import { WorkExperienceApi } from "./WorkExperienceApi";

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

const FACT = {
    id: "f-1",
    category: "project",
    quote: "Rebuilt the payments screen",
    said_at: "2026-10-01T08:00:00Z",
    channel: "voice",
};

describe("WorkExperienceApi", () => {
    it("reads the workplaces and the facts that have no workplace, with the fields in camelCase", async () => {
        const { api, requests } = scriptedApi({
            workplaces: [
                {
                    id: "w-1",
                    company: "Bank",
                    position: "Android developer",
                    started_month: "2023-04",
                    ended_month: "2024",
                    facts: [FACT],
                },
            ],
            without_workplace: [{ ...FACT, id: "f-2", category: "mentoring", quote: "Helped a junior" }],
        });

        const experience = await new WorkExperienceApi(api).read();

        expect(requests[0]).toMatchObject({ method: "GET", url: "/api/v1/work-experience" });
        expect(experience).toEqual({
            workplaces: [
                {
                    id: "w-1",
                    company: "Bank",
                    position: "Android developer",
                    startedMonth: "2023-04",
                    endedMonth: "2024",
                    facts: [{ id: "f-1", category: "project", quote: "Rebuilt the payments screen" }],
                },
            ],
            factsWithoutWorkplace: [{ id: "f-2", category: "mentoring", quote: "Helped a junior" }],
        });
    });

    it("gives null for a company, a position and months the server did not send", async () => {
        const { api } = scriptedApi({
            workplaces: [{ id: "w-1", facts: [] }],
            without_workplace: [],
        });

        const experience = await new WorkExperienceApi(api).read();

        expect(experience.workplaces).toEqual([
            { id: "w-1", company: null, position: null, startedMonth: null, endedMonth: null, facts: [] },
        ]);
        expect(experience.factsWithoutWorkplace).toEqual([]);
    });
});
