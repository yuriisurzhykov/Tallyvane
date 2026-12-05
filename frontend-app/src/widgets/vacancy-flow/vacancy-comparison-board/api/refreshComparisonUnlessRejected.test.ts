import { describe, expect, it } from "vitest";
import { createApi } from "frontend-shared/api";
import { refreshComparisonUnlessRejected } from "./refreshComparisonUnlessRejected";

interface ScriptedReply {
    readonly status: number;
    readonly body: unknown;
}

/** Answers each request by its method and path; a request with no reply is a failing server. */
function scriptedApi(replies: Readonly<Record<string, ScriptedReply>>) {
    const requests: string[] = [];
    const api = createApi({
        origin: "",
        fetcher: (input, init) => {
            const url = typeof input === "string" ? input : input instanceof URL ? input.href : input.url;
            const key = `${init?.method ?? "GET"} ${new URL(url, "http://localhost").pathname}`;
            requests.push(key);
            const reply = replies[key];
            return Promise.resolve(new Response(JSON.stringify(reply?.body ?? {}), {
                status: reply?.status ?? 500,
                headers: { "content-type": "application/json" },
            }));
        },
    });
    return { api, requests };
}

const LIST = "GET /api/v1/job-applications";
const COMPARE = "POST /api/v1/vacancy-comparisons/v-1";
const COMPARED = { company: "Acme", position: "Senior engineer", closed: 5, total: 7, open_questions: 2 };

function application(vacancyId: string) {
    return { id: "a-1", vacancy_id: vacancyId, status: "rejected", has_resume: false, changed_at: "2026-12-03T09:00:00Z" };
}

const NOT_REJECTED = { groups: [{ group: "awaiting_reply", total: 0, items: [] }] };
const REJECTED_HERE = { groups: [{ group: "closed", total: 1, items: [application("v-1")] }] };
const REJECTED_ELSEWHERE = { groups: [{ group: "closed", total: 1, items: [application("v-2")] }] };

describe("refreshComparisonUnlessRejected", () => {
    it("compares the vacancy again when its application is not rejected", async () => {
        const { api, requests } = scriptedApi({
            [LIST]: { status: 200, body: NOT_REJECTED },
            [COMPARE]: { status: 200, body: COMPARED },
        });

        await refreshComparisonUnlessRejected(api, "v-1");

        expect(requests).toEqual([LIST, COMPARE]);
    });

    it("does not compare the vacancy again when its application is rejected", async () => {
        const { api, requests } = scriptedApi({
            [LIST]: { status: 200, body: REJECTED_HERE },
            [COMPARE]: { status: 200, body: COMPARED },
        });

        await refreshComparisonUnlessRejected(api, "v-1");

        expect(requests).toEqual([LIST]);
    });

    it("compares the vacancy again when only another vacancy is rejected", async () => {
        const { api, requests } = scriptedApi({
            [LIST]: { status: 200, body: REJECTED_ELSEWHERE },
            [COMPARE]: { status: 200, body: COMPARED },
        });

        await refreshComparisonUnlessRejected(api, "v-1");

        expect(requests).toEqual([LIST, COMPARE]);
    });

    it("does not compare the vacancy again when the applications cannot be read", async () => {
        const { api, requests } = scriptedApi({
            [COMPARE]: { status: 200, body: COMPARED },
        });

        await refreshComparisonUnlessRejected(api, "v-1");

        expect(requests).toEqual([LIST]);
    });

    it("resolves when the comparison fails, so the stored comparison can still be read", async () => {
        const { api } = scriptedApi({
            [LIST]: { status: 200, body: NOT_REJECTED },
            [COMPARE]: { status: 503, body: {} },
        });

        await expect(refreshComparisonUnlessRejected(api, "v-1")).resolves.toBeUndefined();
    });
});
