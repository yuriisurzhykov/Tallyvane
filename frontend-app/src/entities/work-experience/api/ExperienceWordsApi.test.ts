import { describe, expect, it } from "vitest";
import { createApi } from "frontend-shared/api";
import type { ExperienceFollowUpQuestion } from "../model/ExperienceFollowUpQuestion";
import { ExperienceWordsApi } from "./ExperienceWordsApi";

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

const QUESTION_WITH_WORKPLACE: ExperienceFollowUpQuestion = {
    detail: "personalContribution",
    text: "What did you build yourself?",
    entryId: "e-1",
    workplaceId: "w-1",
};

const QUESTION_WITHOUT_WORKPLACE: ExperienceFollowUpQuestion = {
    detail: "company",
    text: "Which company was it?",
    entryId: "e-1",
    workplaceId: null,
};

describe("ExperienceWordsApi", () => {
    it("sends the words and the channel without answering fields when there is no question", async () => {
        const { api, requests } = scriptedApi({ facts: [] });

        await new ExperienceWordsApi(api).tell("I led the team", "voice", null);

        expect(requests[0]).toMatchObject({ method: "POST", url: "/api/v1/experience-entries" });
        expect(requests[0]?.body).toEqual({ words: "I led the team", channel: "voice" });
    });

    it("sends all the answering fields for a question that has a workplace", async () => {
        const { api, requests } = scriptedApi({ facts: [] });

        await new ExperienceWordsApi(api).tell("I built the billing API", "typed", QUESTION_WITH_WORKPLACE);

        expect(requests[0]?.body).toEqual({
            words: "I built the billing API",
            channel: "typed",
            answering_detail: "personal_contribution",
            answering_entry_id: "e-1",
            workplace_id: "w-1",
        });
    });

    it("leaves workplace_id out for a question that has no workplace", async () => {
        const { api, requests } = scriptedApi({ facts: [] });

        await new ExperienceWordsApi(api).tell("Bank", "typed", QUESTION_WITHOUT_WORKPLACE);

        expect(requests[0]?.body).toEqual({
            words: "Bank",
            channel: "typed",
            answering_detail: "company",
            answering_entry_id: "e-1",
        });
        expect(requests[0]?.body).not.toHaveProperty("workplace_id");
    });

    it("gives the question the server asks next, mapped to camelCase", async () => {
        const { api } = scriptedApi({
            facts: [],
            question: { detail: "measurable_outcome", text: "What changed because of it?", entry_id: "e-2", workplace_id: "w-1" },
        });

        const question = await new ExperienceWordsApi(api).tell("Shipped it", "voice", null);

        expect(question).toEqual({
            detail: "measurableOutcome",
            text: "What changed because of it?",
            entryId: "e-2",
            workplaceId: "w-1",
        });
    });

    it("gives null when the server asks no question", async () => {
        const { api } = scriptedApi({ facts: [] });

        const question = await new ExperienceWordsApi(api).tell("Nothing new", "voice", null);

        expect(question).toBeNull();
    });

    it("sends the fact id and the words when correcting a fact", async () => {
        const { api, requests } = scriptedApi({ id: "f-1", category: "project", quote: "Kotlin service", said_at: "2026-12-02T10:00:00Z", channel: "typed" });

        await new ExperienceWordsApi(api).correctFact("f-1", "It was a Kotlin service");

        expect(requests[0]).toMatchObject({
            method: "POST",
            url: "/api/v1/experience-fact-corrections",
            body: { fact_id: "f-1", words: "It was a Kotlin service" },
        });
    });
});
