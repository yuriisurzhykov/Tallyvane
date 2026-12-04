import { describe, expect, it } from "vitest";
import { createApi } from "frontend-shared/api";
import { selectAnswerFailureKey } from "./selectAnswerFailureKey";

/** The failure `Api` throws when the server answers with this status. */
async function failureWithStatus(status: number): Promise<unknown> {
    const api = createApi({
        origin: "",
        fetcher: () => Promise.resolve(new Response(JSON.stringify({}), { status, headers: { "content-type": "application/json" } })),
    });
    return api.get("/speech-recognition-configuration").then(
        () => {
            throw new Error(`The answer ${String(status)} was taken for a success`);
        },
        (failure: unknown) => failure,
    );
}

describe("selectAnswerFailureKey", () => {
    it("keeps the words for later when the server answers 503", async () => {
        expect(selectAnswerFailureKey(await failureWithStatus(503))).toBe("wordsKeptForLater");
    });

    it("says the daily limit is reached when the server answers 429", async () => {
        expect(selectAnswerFailureKey(await failureWithStatus(429))).toBe("dailyLimitReached");
    });

    it("says only that sending failed for any other status", async () => {
        expect(selectAnswerFailureKey(await failureWithStatus(404))).toBe("sendFailed");
    });

    it("says only that sending failed for a failure that is not from the server", () => {
        expect(selectAnswerFailureKey(new Error("network is down"))).toBe("sendFailed");
    });
});
