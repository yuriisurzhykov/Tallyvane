import { describe, expect, it } from "vitest";
import { createApi } from "frontend-shared/api";
import { VacanciesApi } from "./VacanciesApi";

function scriptedApi(answer: unknown) {
    const requests: { method: string; url: string; body: unknown }[] = [];
    const api = createApi({
        origin: "",
        fetcher: (input, init) => {
            const body: unknown = typeof init?.body === "string" ? JSON.parse(init.body) : undefined;
            const url = typeof input === "string" ? input : input instanceof URL ? input.href : input.url;
            requests.push({ method: init?.method ?? "GET", url, body });
            return Promise.resolve(new Response(JSON.stringify(answer), { status: 201, headers: { "content-type": "application/json" } }));
        },
    });
    return { api, requests };
}

describe("VacanciesApi", () => {
    it("sends the link or the text of the vacancy as text_or_link", async () => {
        const { api, requests } = scriptedApi({ vacancy_id: "v-1", already_saved: false });

        await new VacanciesApi(api).save("https://jobs.example/123");

        expect(requests[0]).toMatchObject({
            method: "POST",
            url: "/api/v1/vacancies",
            body: { text_or_link: "https://jobs.example/123" },
        });
    });

    it("gives the identifier of the saved vacancy", async () => {
        const { api } = scriptedApi({ vacancy_id: "v-1", already_saved: true });

        const vacancyId = await new VacanciesApi(api).save("Senior engineer, Acme");

        expect(vacancyId).toBe("v-1");
    });

    it("reads the vacancy with the identifier given and maps its fields", async () => {
        const { api, requests } = scriptedApi({
            id: "v-1",
            company: "Acme",
            position: "Senior engineer",
            link: "https://jobs.example/123",
            text: "We need a TypeScript engineer.",
            added_at: "2026-12-01T08:00:00Z",
            requirements: [],
        });

        const vacancy = await new VacanciesApi(api).read("v-1");

        expect(requests[0]).toMatchObject({ method: "GET", url: "/api/v1/vacancy/v-1" });
        expect(vacancy).toEqual({
            id: "v-1",
            company: "Acme",
            position: "Senior engineer",
            link: "https://jobs.example/123",
            text: "We need a TypeScript engineer.",
            hasRequirements: false,
        });
    });

    it("gives null for a company, a position or a link the server did not send", async () => {
        const { api } = scriptedApi({
            id: "v-1",
            text: "We need a TypeScript engineer.",
            added_at: "2026-12-01T08:00:00Z",
            requirements: [],
        });

        const vacancy = await new VacanciesApi(api).read("v-1");

        expect(vacancy).toMatchObject({ company: null, position: null, link: null });
    });

    it("has requirements once the server has read some from the vacancy", async () => {
        const { api } = scriptedApi({
            id: "v-1",
            text: "We need a TypeScript engineer.",
            added_at: "2026-12-01T08:00:00Z",
            requirements: [
                {
                    id: "r-1",
                    phrase: "TypeScript",
                    start: 11,
                    end: 21,
                    summary: "Writes TypeScript",
                    priority: "required",
                },
            ],
        });

        const vacancy = await new VacanciesApi(api).read("v-1");

        expect(vacancy.hasRequirements).toBe(true);
    });

    it("asks the server to find the requirements with a POST to the vacancy and no body", async () => {
        const { api, requests } = scriptedApi({});

        await new VacanciesApi(api).findRequirements("v-1");

        expect(requests[0]).toMatchObject({ method: "POST", url: "/api/v1/vacancy-requirement-extractions/v-1" });
        expect(requests[0]?.body).toBeUndefined();
    });
});
