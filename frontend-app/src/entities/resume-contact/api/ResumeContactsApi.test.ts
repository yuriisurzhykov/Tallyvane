import { describe, expect, it } from "vitest";
import { createApi } from "frontend-shared/api";
import { ResumeContactsApi } from "./ResumeContactsApi";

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

describe("ResumeContactsApi", () => {
    it("reads a field the server left out as an empty text", async () => {
        const { api, requests } = scriptedApi({ name: "Ada Lovelace", email: "ada@example.com" });

        const contacts = await new ResumeContactsApi(api).read();

        expect(contacts).toEqual({
            name: "Ada Lovelace",
            email: "ada@example.com",
            phone: "",
            city: "",
            address: "",
            github: "",
            linkedin: "",
        });
        expect(requests[0]).toEqual({ method: "GET", url: "/api/v1/resume-contact-details", body: undefined });
    });

    it("saves the contacts without the spaces at their edges and without the empty fields", async () => {
        const { api, requests } = scriptedApi({ name: "Ada Lovelace", email: "ada@example.com" });

        await new ResumeContactsApi(api).save({
            name: "  Ada Lovelace  ",
            email: "ada@example.com",
            phone: "   ",
            city: "",
            address: "",
            github: "",
            linkedin: "",
        });

        expect(requests[0]).toEqual({
            method: "PUT",
            url: "/api/v1/resume-contact-details",
            body: { name: "Ada Lovelace", email: "ada@example.com" },
        });
    });
});
