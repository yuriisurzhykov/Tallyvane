import { describe, expect, it } from "vitest";
import { createApi } from "frontend-shared/api";
import type { ExperienceFollowUpQuestion } from "./ExperienceFollowUpQuestion";
import { selectQuestionStillOwed } from "./selectQuestionStillOwed";

/** The failure `Api` throws when the server answers with this status. */
async function failureWithStatus(status: number): Promise<unknown> {
    const api = createApi({
        origin: "",
        fetcher: () => Promise.resolve(new Response(JSON.stringify({}), { status, headers: { "content-type": "application/json" } })),
    });
    return api.get("/work-experience").then(
        () => {
            throw new Error(`The answer ${String(status)} was taken for a success`);
        },
        (failure: unknown) => failure,
    );
}

const askedQuestion: ExperienceFollowUpQuestion = {
    detail: "company",
    text: "Which project was it?",
    entryId: "entry-1",
    workplaceId: null,
};

describe("selectQuestionStillOwed", () => {
    it("drops the question when the server answers 404, because it no longer exists", async () => {
        expect(selectQuestionStillOwed(askedQuestion, await failureWithStatus(404))).toBeNull();
    });

    it("keeps the question when the server answers 503", async () => {
        expect(selectQuestionStillOwed(askedQuestion, await failureWithStatus(503))).toBe(askedQuestion);
    });

    it("keeps the question when the failure is not from the server", () => {
        expect(selectQuestionStillOwed(askedQuestion, new Error("network is down"))).toBe(askedQuestion);
    });

    it("stays null when there was no question to keep", async () => {
        expect(selectQuestionStillOwed(null, await failureWithStatus(503))).toBeNull();
    });
});
