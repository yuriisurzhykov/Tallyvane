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
});
