import { describe, expect, it } from "vitest";
import { createApi } from "frontend-shared/api";
import { RequirementAnswersApi } from "./RequirementAnswersApi";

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

function storedScreen() {
    return { closed: 1, total: 3, open_questions: 2, outdated: false, rows: [] };
}

describe("RequirementAnswersApi", () => {
    it("sends the vacancy, the words and the channel to the path of the requirement", async () => {
        const { api, requests } = scriptedApi(storedScreen());

        await new RequirementAnswersApi(api, "v-1").answer(REQUIREMENT_ID, "I ran offline sync", "voice");

        expect(requests[0]).toMatchObject({
            method: "POST",
            url: `/api/v1/requirement-answers/${REQUIREMENT_ID}`,
            body: { vacancy_id: "v-1", words: "I ran offline sync", channel: "voice" },
        });
    });

    it("gives the comparison after the answer and the follow-up question, mapped to camelCase", async () => {
        const { api } = scriptedApi({
            ...storedScreen(),
            question: { detail: "company", text: "Which company was it?", entry_id: "e-7" },
        });

        const result = await new RequirementAnswersApi(api, "v-1").answer(REQUIREMENT_ID, "Offline sync", "typed");

        expect(result.followUp).toEqual({ text: "Which company was it?", entryId: "e-7" });
        expect(result.comparison).toMatchObject({ coveredCount: 1, requiredCount: 3, openQuestionCount: 2 });
    });

    it("gives no follow-up question when the server sends none", async () => {
        const { api } = scriptedApi(storedScreen());

        const result = await new RequirementAnswersApi(api, "v-1").answer(REQUIREMENT_ID, "Offline sync", "typed");

        expect(result.followUp).toBeNull();
        expect(result.comparison.requiredCount).toBe(3);
    });

    it("sends the vacancy to the path of the requirement when the person has no such experience", async () => {
        const { api, requests } = scriptedApi(storedScreen());

        await new RequirementAnswersApi(api, "v-1").decline(REQUIREMENT_ID);

        expect(requests[0]).toMatchObject({
            method: "POST",
            url: `/api/v1/requirement-declines/${REQUIREMENT_ID}`,
            body: { vacancy_id: "v-1" },
        });
    });

    it("gives the comparison as it stands after the decline", async () => {
        const { api } = scriptedApi({ ...storedScreen(), closed: 0, open_questions: 1 });

        const comparison = await new RequirementAnswersApi(api, "v-1").decline(REQUIREMENT_ID);

        expect(comparison).toMatchObject({ coveredCount: 0, openQuestionCount: 1 });
    });
});
