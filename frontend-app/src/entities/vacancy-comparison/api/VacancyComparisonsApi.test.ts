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

const REQUIREMENT_ID = "3c1f0a52-8d4e-4b7a-9f2e-1a2b3c4d5e6f";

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

    it("reads the stored comparison with a GET to its path and no body", async () => {
        const { api, requests } = scriptedApi(storedScreen());

        await new VacancyComparisonsApi(api).read("v-1");

        expect(requests[0]).toMatchObject({ method: "GET", url: "/api/v1/vacancy-comparison/v-1" });
        expect(requests[0]?.body).toBeUndefined();
    });

    it("translates the counts, the outdated flag and the company and position of the screen", async () => {
        const { api } = scriptedApi({ ...storedScreen(), company: "Acme", position: "Senior engineer", closed: 5, total: 7, open_questions: 2, outdated: true });

        const comparison = await new VacancyComparisonsApi(api).read("v-1");

        expect(comparison).toMatchObject({
            company: "Acme",
            position: "Senior engineer",
            coveredCount: 5,
            requiredCount: 7,
            openQuestionCount: 2,
            isOutdated: true,
        });
    });

    it("translates the column of each row", async () => {
        const { api } = scriptedApi({
            ...storedScreen(),
            rows: [
                row({ column: "required_covered" }),
                row({ column: "required_missing" }),
                row({ column: "nice_to_have" }),
            ],
        });

        const comparison = await new VacancyComparisonsApi(api).read("v-1");

        expect(comparison.requirements.map(({ column }) => column)).toEqual(["requiredCovered", "requiredMissing", "niceToHave"]);
    });

    it("translates the level of each row, including a requirement the person has never had", async () => {
        const { api } = scriptedApi({
            ...storedScreen(),
            rows: [
                row({ level: "present" }),
                row({ level: "partial" }),
                row({ level: "missing" }),
                row({ level: "never_had" }),
            ],
        });

        const comparison = await new VacancyComparisonsApi(api).read("v-1");

        expect(comparison.requirements.map(({ level }) => level)).toEqual(["present", "partial", "missing", "neverHad"]);
    });

    it("keeps the id, summary, evidence and place in the vacancy text of each row", async () => {
        const { api } = scriptedApi({
            ...storedScreen(),
            rows: [row({ summary: "Five years of Kotlin", evidence: "Wrote Kotlin services for four years", start: 120, end: 146 })],
        });

        const [requirement] = (await new VacancyComparisonsApi(api).read("v-1")).requirements;

        expect(requirement).toEqual({
            id: REQUIREMENT_ID,
            column: "requiredCovered",
            summary: "Five years of Kotlin",
            level: "present",
            evidence: "Wrote Kotlin services for four years",
            start: 120,
            end: 146,
        });
    });

    it("gives null for the evidence of a row the server sent without one", async () => {
        const { api } = scriptedApi({ ...storedScreen(), rows: [row({ evidence: undefined })] });

        const [requirement] = (await new VacancyComparisonsApi(api).read("v-1")).requirements;

        expect(requirement?.evidence).toBeNull();
    });

    it("translates the next question with its requirement, phrase, number and total", async () => {
        const { api } = scriptedApi({
            ...storedScreen(),
            next_question: { requirement_id: REQUIREMENT_ID, phrase: "Experience with Kafka", number: 2, total: 5 },
        });

        const comparison = await new VacancyComparisonsApi(api).read("v-1");

        expect(comparison.nextQuestion).toEqual({
            requirementId: REQUIREMENT_ID,
            phrase: "Experience with Kafka",
            number: 2,
            totalCount: 5,
        });
    });

    it("gives null for the next question when the server sent none", async () => {
        const { api } = scriptedApi(storedScreen());

        const comparison = await new VacancyComparisonsApi(api).read("v-1");

        expect(comparison.nextQuestion).toBeNull();
    });

    it("gives null for a company or a position the server did not send when it reads the comparison", async () => {
        const { api } = scriptedApi(storedScreen());

        const comparison = await new VacancyComparisonsApi(api).read("v-1");

        expect(comparison).toMatchObject({ company: null, position: null });
    });
});

function storedScreen() {
    return { closed: 1, total: 3, open_questions: 2, outdated: false, rows: [] };
}

function row(overrides: Record<string, unknown>) {
    return {
        requirement_id: REQUIREMENT_ID,
        column: "required_covered",
        summary: "Five years of Kotlin",
        level: "present",
        start: 0,
        end: 10,
        ...overrides,
    };
}
