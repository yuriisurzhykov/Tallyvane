import { describe, expect, it } from "vitest";
import { createApi } from "frontend-shared/api";
import { JobPreferencesApi } from "./JobPreferencesApi";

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

describe("JobPreferencesApi", () => {
    it("reads no salary as null when the server sent none", async () => {
        const { api } = scriptedApi({ regions: [], positions: [] });

        const preferences = await new JobPreferencesApi(api).read();

        expect(preferences).toEqual({ minimumSalaryCents: null, regions: [], positions: [] });
    });

    it("saves the whole preferences with PUT", async () => {
        const { api, requests } = scriptedApi({ salary_from_cents: 15000000, regions: ["Seattle"], positions: ["Backend"] });

        await new JobPreferencesApi(api).save({ minimumSalaryCents: 15000000, regions: ["Seattle"], positions: ["Backend"] });

        expect(requests[0]).toEqual({
            method: "PUT",
            url: "/api/v1/job-search-preferences",
            body: { salary_from_cents: 15000000, regions: ["Seattle"], positions: ["Backend"] },
        });
    });

    it("saves without a salary field when no salary is named", async () => {
        const { api, requests } = scriptedApi({ regions: ["Seattle"], positions: [] });

        await new JobPreferencesApi(api).save({ minimumSalaryCents: null, regions: ["Seattle"], positions: [] });

        expect(requests[0]).toEqual({
            method: "PUT",
            url: "/api/v1/job-search-preferences",
            body: { regions: ["Seattle"], positions: [] },
        });
    });
});
