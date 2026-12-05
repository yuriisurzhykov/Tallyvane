import { describe, expect, it } from "vitest";
import { createApi } from "frontend-shared/api";
import { JobApplicationDetailsApi } from "./JobApplicationDetailsApi";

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

function wireApplication(history: unknown[]) {
    return {
        id: "a-1",
        vacancy_id: "v-1",
        company: "Acme",
        position: "Engineer",
        status: "interview",
        has_resume: true,
        changed_at: "2026-12-03T09:00:00Z",
        history,
    };
}

describe("JobApplicationDetailsApi", () => {
    it("asks the server for the application with the identifier given", async () => {
        const { api, requests } = scriptedApi(wireApplication([]));

        await new JobApplicationDetailsApi(api).read("a-1");

        expect(requests[0]).toMatchObject({ method: "GET", url: "/api/v1/job-application/a-1" });
    });

    it("maps the fields of the application", async () => {
        const { api } = scriptedApi(wireApplication([]));

        const application = await new JobApplicationDetailsApi(api).read("a-1");

        expect(application).toMatchObject({
            id: "a-1",
            vacancyId: "v-1",
            company: "Acme",
            position: "Engineer",
            status: "interview",
            interviewAt: null,
            hasResume: true,
            history: [],
        });
    });

    it("gives the history oldest first, while the server sends the newest first", async () => {
        const { api } = scriptedApi(
            wireApplication([
                { kind: "status_changed", status: "interview", at: "2026-12-03T10:00:00Z" },
                { kind: "vacancy_added", at: "2026-12-01T08:00:00Z" },
            ]),
        );

        const application = await new JobApplicationDetailsApi(api).read("a-1");

        expect(application.history.map((event) => event.kind)).toEqual(["vacancyAdded", "statusChanged"]);
    });

    it("maps every kind of history line", async () => {
        const { api } = scriptedApi(
            wireApplication([
                { kind: "interview_scheduled", at: "2026-12-04T09:00:00Z", interview_at: "2026-12-05T11:00:00Z", interview_zone: "Europe/Kyiv" },
                { kind: "status_changed", status: "interview", at: "2026-12-03T10:00:00Z" },
                { kind: "resume_built", at: "2026-12-02T08:00:00Z" },
                { kind: "vacancy_added", at: "2026-12-01T08:00:00Z" },
            ]),
        );

        const application = await new JobApplicationDetailsApi(api).read("a-1");

        expect(application.history).toEqual([
            { kind: "vacancyAdded", happenedAt: new Date("2026-12-01T08:00:00Z") },
            { kind: "resumeBuilt", happenedAt: new Date("2026-12-02T08:00:00Z") },
            { kind: "statusChanged", status: "interview", happenedAt: new Date("2026-12-03T10:00:00Z") },
            {
                kind: "interviewScheduled",
                interviewAt: new Date("2026-12-05T11:00:00Z"),
                happenedAt: new Date("2026-12-04T09:00:00Z"),
            },
        ]);
    });

    it("gives the time of a scheduled interview from its history line", async () => {
        const { api } = scriptedApi(
            wireApplication([
                { kind: "interview_scheduled", at: "2026-12-04T09:00:00Z", interview_at: "2026-12-05T11:00:00Z" },
            ]),
        );

        const application = await new JobApplicationDetailsApi(api).read("a-1");

        expect(application.history).toEqual([
            {
                kind: "interviewScheduled",
                interviewAt: new Date("2026-12-05T11:00:00Z"),
                happenedAt: new Date("2026-12-04T09:00:00Z"),
            },
        ]);
    });

    it("keeps the time each scheduled interview line carries, not only the latest one", async () => {
        const { api } = scriptedApi(
            wireApplication([
                { kind: "interview_scheduled", at: "2026-12-06T09:00:00Z", interview_at: "2026-12-08T10:00:00Z" },
                { kind: "interview_scheduled", at: "2026-12-04T09:00:00Z", interview_at: "2026-12-05T11:00:00Z" },
            ]),
        );

        const application = await new JobApplicationDetailsApi(api).read("a-1");

        expect(application.history).toEqual([
            {
                kind: "interviewScheduled",
                interviewAt: new Date("2026-12-05T11:00:00Z"),
                happenedAt: new Date("2026-12-04T09:00:00Z"),
            },
            {
                kind: "interviewScheduled",
                interviewAt: new Date("2026-12-08T10:00:00Z"),
                happenedAt: new Date("2026-12-06T09:00:00Z"),
            },
        ]);
    });

    it("gives null for the time of a scheduled interview whose line has no interview_at", async () => {
        const { api } = scriptedApi(
            wireApplication([{ kind: "interview_scheduled", at: "2026-12-04T09:00:00Z" }]),
        );

        const application = await new JobApplicationDetailsApi(api).read("a-1");

        expect(application.history).toEqual([
            { kind: "interviewScheduled", interviewAt: null, happenedAt: new Date("2026-12-04T09:00:00Z") },
        ]);
    });

    it("sends the interview as an ISO moment and the person's zone as a PUT to the application", async () => {
        const { api, requests } = scriptedApi({});

        await new JobApplicationDetailsApi(api).scheduleInterview("a-1", new Date("2026-12-05T15:00:00+02:00"), "Europe/Kyiv");

        expect(requests[0]).toMatchObject({
            method: "PUT",
            url: "/api/v1/job-application-interview/a-1",
            body: { at: "2026-12-05T13:00:00.000Z", zone: "Europe/Kyiv" },
        });
    });
});
