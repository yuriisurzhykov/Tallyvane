import { describe, expect, it } from "vitest";
import { createApi } from "frontend-shared/api";
import { readComparedVacancy } from "./readComparedVacancy";

interface ScriptedReply {
    readonly status: number;
    readonly body: unknown;
}

function problem(status: number): ScriptedReply {
    return { status, body: { type: `https://tallyvane.com/errors/${String(status)}`, title: `HTTP ${String(status)}`, status } };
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
const READ_COMPARISON = "GET /api/v1/vacancy-comparison/v-1";
const READ_VACANCY = "GET /api/v1/vacancy/v-1";
const NOT_REJECTED = { groups: [{ group: "awaiting_reply", total: 0, items: [] }] };
const REJECTED = {
    groups: [{
        group: "closed",
        total: 1,
        items: [{ id: "a-1", vacancy_id: "v-1", status: "rejected", has_resume: false, changed_at: "2026-12-03T09:00:00Z" }],
    }],
};
const COMPARISON = { company: "Acme", position: "Senior engineer", closed: 5, total: 7, open_questions: 2, outdated: false, rows: [] };
const VACANCY = { id: "v-1", company: "Acme", position: "Senior engineer", link: null, text: "We need Go.", requirements: [] };

/** Replies that let every request succeed. */
function succeedingReplies(list: unknown = NOT_REJECTED): Record<string, ScriptedReply> {
    return {
        [LIST]: { status: 200, body: list },
        [COMPARE]: { status: 200, body: COMPARISON },
        [READ_COMPARISON]: { status: 200, body: COMPARISON },
        [READ_VACANCY]: { status: 200, body: VACANCY },
    };
}

describe("readComparedVacancy", () => {
    it("gives the stored comparison and the text of the vacancy", async () => {
        const { api } = scriptedApi(succeedingReplies());

        const result = await readComparedVacancy(api, "v-1");

        expect(result).toMatchObject({
            comparison: { coveredCount: 5, requiredCount: 7 },
            vacancyText: "We need Go.",
        });
    });

    it("refreshes the comparison before it reads it", async () => {
        const { api, requests } = scriptedApi(succeedingReplies());

        await readComparedVacancy(api, "v-1");

        expect(requests.indexOf(COMPARE)).toBeGreaterThan(-1);
        expect(requests.indexOf(COMPARE)).toBeLessThan(requests.indexOf(READ_COMPARISON));
        expect(requests.indexOf(COMPARE)).toBeLessThan(requests.indexOf(READ_VACANCY));
    });

    it("gives null when the vacancy has never been compared", async () => {
        const { api } = scriptedApi({ ...succeedingReplies(), [READ_COMPARISON]: problem(404) });

        const result = await readComparedVacancy(api, "v-1");

        expect(result).toBeNull();
    });

    it("throws when reading the comparison fails for another reason", async () => {
        const { api } = scriptedApi({ ...succeedingReplies(), [READ_COMPARISON]: problem(503) });

        await expect(readComparedVacancy(api, "v-1")).rejects.toThrow();
    });

    it("still gives the stored comparison when the refresh fails", async () => {
        const { api, requests } = scriptedApi({ ...succeedingReplies(), [COMPARE]: problem(503) });

        const result = await readComparedVacancy(api, "v-1");

        expect(result).toMatchObject({ comparison: { coveredCount: 5 } });
        expect(requests).toContain(READ_COMPARISON);
    });

    it("does not refresh the comparison when the application of the vacancy is rejected", async () => {
        const { api, requests } = scriptedApi(succeedingReplies(REJECTED));

        const result = await readComparedVacancy(api, "v-1");

        expect(requests).not.toContain(COMPARE);
        expect(result).toMatchObject({ comparison: { coveredCount: 5 } });
    });
});
