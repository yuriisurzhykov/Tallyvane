import { describe, expect, it } from "vitest";
import { createApi } from "frontend-shared/api";
import { JobApplicationsApi } from "./JobApplicationsApi";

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

function wireItem(id: string, status: string, extra: Record<string, unknown> = {}) {
    return { id, vacancy_id: `v-${id}`, status, has_resume: false, changed_at: "2026-12-03T09:00:00Z", ...extra };
}

describe("JobApplicationsApi", () => {
    it("asks for the first five of each group when no company is typed and the awaiting group is folded", async () => {
        const { api, requests } = scriptedApi({ groups: [] });

        await new JobApplicationsApi(api).list({ company: "", showsAllAwaiting: false });

        expect(requests[0]).toMatchObject({ method: "GET", url: "/api/v1/job-applications?needsAction=200&closed=200" });
    });

    it("sends the company the person typed as a filter", async () => {
        const { api, requests } = scriptedApi({ groups: [] });

        await new JobApplicationsApi(api).list({ company: "Acme", showsAllAwaiting: false });

        expect(requests[0]).toMatchObject({ url: "/api/v1/job-applications?needsAction=200&closed=200&company=Acme" });
    });

    it("does not ask for the whole awaiting group until the person asks for it", async () => {
        const { api, requests } = scriptedApi({ groups: [] });

        await new JobApplicationsApi(api).list({ company: "", showsAllAwaiting: false });

        expect(requests[0]?.url).not.toContain("awaiting");
    });

    it("asks for up to 200 awaiting applications when the person shows them all", async () => {
        const { api, requests } = scriptedApi({ groups: [] });

        await new JobApplicationsApi(api).list({ company: "", showsAllAwaiting: true });

        expect(requests[0]).toMatchObject({ url: "/api/v1/job-applications?needsAction=200&closed=200&awaiting=200" });
    });

    it("translates the group names and the totals of the server", async () => {
        const { api } = scriptedApi({
            groups: [
                { group: "needs_action", total: 3, items: [] },
                { group: "awaiting_reply", total: 7, items: [] },
                { group: "closed", total: 0, items: [] },
            ],
        });

        const groups = await new JobApplicationsApi(api).list({ company: "", showsAllAwaiting: false });

        expect(groups).toEqual([
            { name: "needsAction", totalCount: 3, applications: [] },
            { name: "awaitingReply", totalCount: 7, applications: [] },
            { name: "closed", totalCount: 0, applications: [] },
        ]);
    });

    it("translates every status from the server name to the name used in the app", async () => {
        const statuses = ["not_sent", "sent", "interview", "offer", "rejected", "silent"];
        const { api } = scriptedApi({
            groups: [{ group: "needs_action", total: statuses.length, items: statuses.map((status) => wireItem(status, status)) }],
        });

        const [group] = await new JobApplicationsApi(api).list({ company: "", showsAllAwaiting: false });

        expect(group?.applications.map((application) => application.status)).toEqual([
            "notSent",
            "sent",
            "interview",
            "offer",
            "rejected",
            "silent",
        ]);
    });

    it("maps the fields of an application, with a date for the interview when the server gave one", async () => {
        const { api } = scriptedApi({
            groups: [
                {
                    group: "needs_action",
                    total: 1,
                    items: [
                        wireItem("a-1", "interview", {
                            company: "Acme",
                            position: "Engineer",
                            interview_at: "2026-12-05T13:00:00Z",
                            has_resume: true,
                        }),
                    ],
                },
            ],
        });

        const [group] = await new JobApplicationsApi(api).list({ company: "", showsAllAwaiting: false });

        expect(group?.applications).toEqual([
            {
                id: "a-1",
                vacancyId: "v-a-1",
                company: "Acme",
                position: "Engineer",
                status: "interview",
                interviewAt: new Date("2026-12-05T13:00:00Z"),
                hasResume: true,
            },
        ]);
    });

    it("gives null for a company, a position or an interview time the server did not send", async () => {
        const { api } = scriptedApi({
            groups: [{ group: "awaiting_reply", total: 1, items: [wireItem("a-2", "sent")] }],
        });

        const [group] = await new JobApplicationsApi(api).list({ company: "", showsAllAwaiting: false });

        expect(group?.applications[0]).toMatchObject({ company: null, position: null, interviewAt: null, hasResume: false });
    });

    it("sends the status as a PUT to the path of the application, in the server's name", async () => {
        const { api, requests } = scriptedApi({});

        await new JobApplicationsApi(api).changeStatus("a-1", "notSent");

        expect(requests[0]).toMatchObject({
            method: "PUT",
            url: "/api/v1/job-application-status/a-1",
            body: { status: "not_sent" },
        });
    });
});
