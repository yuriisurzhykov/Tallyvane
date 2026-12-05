import { describe, expect, it } from "vitest";
import { createApi } from "frontend-shared/api";
import { selectSaveVacancyFailureKey } from "./selectSaveVacancyFailureKey";

/** The failure `Api` throws when the server answers with this status. */
async function failureWithStatus(status: number): Promise<unknown> {
    const api = createApi({
        origin: "",
        fetcher: () => Promise.resolve(new Response(JSON.stringify({}), { status, headers: { "content-type": "application/json" } })),
    });
    return api.post("/vacancies", { text_or_link: "Vacancy text" }).then(
        () => {
            throw new Error(`The answer ${String(status)} was taken for a success`);
        },
        (failure: unknown) => failure,
    );
}

describe("selectSaveVacancyFailureKey", () => {
    it("says nothing when nothing failed", () => {
        expect(selectSaveVacancyFailureKey(null)).toBeNull();
    });

    it("says the text cannot be read when the server answers 422", async () => {
        expect(selectSaveVacancyFailureKey(await failureWithStatus(422))).toBe("newVacancy.notReadable");
    });

    it("says only that saving failed for any other status", async () => {
        expect(selectSaveVacancyFailureKey(await failureWithStatus(500))).toBe("common.saveFailed");
    });

    it("says only that saving failed for a failure that is not from the server", () => {
        expect(selectSaveVacancyFailureKey(new Error("network is down"))).toBe("common.saveFailed");
    });
});
