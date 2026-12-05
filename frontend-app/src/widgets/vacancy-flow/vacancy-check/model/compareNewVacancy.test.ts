import { describe, expect, it } from "vitest";
import { createApi } from "frontend-shared/api";
import type { Vacancy } from "@/entities/vacancy";
import { compareNewVacancy } from "./compareNewVacancy";

interface ScriptedReply {
    readonly status: number;
    readonly body: unknown;
}

function problem(status: number): ScriptedReply {
    return { status, body: { type: `https://tallyvane.com/errors/${String(status)}`, title: `HTTP ${String(status)}`, status } };
}

/** Answers each request by the end of its path; a path with no reply is a failing server. */
function scriptedApi(replies: Readonly<Record<string, ScriptedReply>>) {
    const requests: string[] = [];
    const api = createApi({
        origin: "",
        fetcher: (input, init) => {
            const url = typeof input === "string" ? input : input instanceof URL ? input.href : input.url;
            requests.push(`${init?.method ?? "GET"} ${url}`);
            const path = Object.keys(replies).find((known) => url.endsWith(known));
            const reply = path === undefined ? problem(500) : replies[path];
            return Promise.resolve(new Response(JSON.stringify(reply?.body ?? {}), {
                status: reply?.status ?? 500,
                headers: { "content-type": "application/json" },
            }));
        },
    });
    return { api, requests };
}

const EXTRACTION = "/vacancy-requirement-extractions/v-1";
const COMPARISON = "/vacancy-comparisons/v-1";
const NEW_VACANCY: Vacancy = { id: "v-1", company: null, position: null, link: null, text: "Senior engineer", hasRequirements: false };
const KNOWN_VACANCY: Vacancy = { ...NEW_VACANCY, hasRequirements: true };
const COMPARED = { company: "Acme", position: "Senior engineer", closed: 5, total: 7, open_questions: 2 };

describe("compareNewVacancy", () => {
    it("finds the requirements and then compares when the vacancy has none yet", async () => {
        const { api, requests } = scriptedApi({ [EXTRACTION]: { status: 200, body: {} }, [COMPARISON]: { status: 200, body: COMPARED } });

        const outcome = await compareNewVacancy(api, NEW_VACANCY);

        expect(requests).toEqual([`POST /api/v1${EXTRACTION}`, `POST /api/v1${COMPARISON}`]);
        expect(outcome).toEqual({
            kind: "compared",
            summary: { company: "Acme", position: "Senior engineer", coveredCount: 5, requiredCount: 7 },
        });
    });

    it("compares without finding the requirements again when they are already known", async () => {
        const { api, requests } = scriptedApi({ [COMPARISON]: { status: 200, body: COMPARED } });

        const outcome = await compareNewVacancy(api, KNOWN_VACANCY);

        expect(requests).toEqual([`POST /api/v1${COMPARISON}`]);
        expect(outcome.kind).toBe("compared");
    });

    it("says there are no requirements on a 422 and does not compare", async () => {
        const { api, requests } = scriptedApi({ [EXTRACTION]: problem(422) });

        const outcome = await compareNewVacancy(api, NEW_VACANCY);

        expect(requests).toEqual([`POST /api/v1${EXTRACTION}`]);
        expect(outcome).toEqual({ kind: "noRequirements" });
    });

    it("says there is no experience to compare with on a 409", async () => {
        const { api } = scriptedApi({ [COMPARISON]: problem(409) });

        const outcome = await compareNewVacancy(api, KNOWN_VACANCY);

        expect(outcome).toEqual({ kind: "noExperience" });
    });

    it("says the comparison failed on a 503", async () => {
        const { api } = scriptedApi({ [COMPARISON]: problem(503) });

        const outcome = await compareNewVacancy(api, KNOWN_VACANCY);

        expect(outcome).toEqual({ kind: "comparisonFailed" });
    });

    it("says the comparison failed on a 429", async () => {
        const { api } = scriptedApi({ [COMPARISON]: problem(429) });

        const outcome = await compareNewVacancy(api, KNOWN_VACANCY);

        expect(outcome).toEqual({ kind: "comparisonFailed" });
    });

    it("says the comparison failed when finding the requirements fails on a 503", async () => {
        const { api, requests } = scriptedApi({ [EXTRACTION]: problem(503) });

        const outcome = await compareNewVacancy(api, NEW_VACANCY);

        expect(outcome).toEqual({ kind: "comparisonFailed" });
        expect(requests).toEqual([`POST /api/v1${EXTRACTION}`]);
    });
});
