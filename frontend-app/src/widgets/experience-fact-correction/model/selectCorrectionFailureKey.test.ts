import { describe, expect, it } from "vitest";
import { createApi } from "frontend-shared/api";
import { selectCorrectionFailureKey } from "./selectCorrectionFailureKey";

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

describe("selectCorrectionFailureKey", () => {
    it("says that nothing is to correct when the server answers 409", async () => {
        expect(selectCorrectionFailureKey(await failureWithStatus(409))).toBe("experienceConversations.nothingToCorrect");
    });

    it("keeps the words for later when the server answers 503", async () => {
        expect(selectCorrectionFailureKey(await failureWithStatus(503))).toBe("conversation.wordsKeptForLater");
    });

    it("says the daily limit is reached when the server answers 429", async () => {
        expect(selectCorrectionFailureKey(await failureWithStatus(429))).toBe("conversation.dailyLimitReached");
    });

    it("says only that sending failed for any other status", async () => {
        expect(selectCorrectionFailureKey(await failureWithStatus(500))).toBe("conversation.sendFailed");
    });

    it("says only that sending failed for a failure that is not from the server", () => {
        expect(selectCorrectionFailureKey(new Error("network is down"))).toBe("conversation.sendFailed");
    });
});
