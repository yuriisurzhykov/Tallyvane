import { describe, expect, it } from "vitest";
import { createApi } from "frontend-shared/api";
import { VacancyComparisonsApi } from "./VacancyComparisonsApi";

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

describe("VacancyComparisonsApi", () => {
    it("compares the vacancy with a POST to its path and no body", async () => {
        const { api, requests } = scriptedApi({ closed: 0, total: 0, open_questions: 0 });

        await new VacancyComparisonsApi(api).compare("v-1");

        expect(requests[0]).toMatchObject({ method: "POST", url: "/api/v1/vacancy-comparisons/v-1" });
        expect(requests[0]?.body).toBeUndefined();
    });

    it("translates the count of the server into the covered and the required requirements", async () => {
        const { api } = scriptedApi({
            company: "Acme",
            position: "Senior engineer",
            closed: 5,
            total: 7,
            open_questions: 2,
        });

        const summary = await new VacancyComparisonsApi(api).compare("v-1");

        expect(summary).toEqual({
            company: "Acme",
            position: "Senior engineer",
            coveredCount: 5,
            requiredCount: 7,
        });
    });

    it("gives null for a company or a position the server did not send", async () => {
        const { api } = scriptedApi({ closed: 1, total: 3, open_questions: 2 });

        const summary = await new VacancyComparisonsApi(api).compare("v-1");

        expect(summary).toMatchObject({ company: null, position: null });
    });
});
