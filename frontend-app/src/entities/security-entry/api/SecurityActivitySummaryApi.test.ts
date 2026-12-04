import { describe, expect, it } from "vitest";
import { createApi } from "frontend-shared/api";
import { SecurityActivitySummaryApi } from "./SecurityActivitySummaryApi";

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

describe("SecurityActivitySummaryApi", () => {
    it("reads the notable count and the window it covers from the summary", async () => {
        const { api, requests } = scriptedApi({ notable_count: 2, days: 30 });

        const summary = await new SecurityActivitySummaryApi(api).read();

        expect(requests[0]).toMatchObject({ method: "GET", url: "/api/v1/security-activity-summary" });
        expect(summary).toEqual({ notableCount: 2, days: 30 });
    });
});
