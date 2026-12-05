import type { ApiGetAnswer } from "frontend-shared/api";
import type { JobApplication, JobApplicationStatus } from "../model/JobApplication";

export type JobApplicationOnWire = ApiGetAnswer<"/job-applications">["groups"][number]["items"][number];

export const STATUS_FROM_WIRE: Readonly<Record<JobApplicationOnWire["status"], JobApplicationStatus>> = {
    not_sent: "notSent",
    sent: "sent",
    interview: "interview",
    offer: "offer",
    rejected: "rejected",
    silent: "silent",
};

export const STATUS_ON_WIRE = {
    notSent: "not_sent",
    sent: "sent",
    interview: "interview",
    offer: "offer",
    rejected: "rejected",
    silent: "silent",
} as const satisfies Record<JobApplicationStatus, JobApplicationOnWire["status"]>;

export function jobApplicationFromWire(wire: JobApplicationOnWire): JobApplication {
    return {
        id: wire.id,
        vacancyId: wire.vacancy_id,
        company: wire.company ?? null,
        position: wire.position ?? null,
        status: STATUS_FROM_WIRE[wire.status],
        interviewAt: wire.interview_at === undefined ? null : new Date(wire.interview_at),
        hasResume: wire.has_resume,
    };
}
