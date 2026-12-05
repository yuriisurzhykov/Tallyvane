/** In the order the person chooses them in. */
export const JOB_APPLICATION_STATUSES = ["notSent", "sent", "interview", "offer", "rejected", "silent"] as const;

export type JobApplicationStatus = (typeof JOB_APPLICATION_STATUSES)[number];

/** The colour of each status wherever it is shown. */
export const JOB_APPLICATION_STATUS_TONE = {
    notSent: "neutral",
    sent: "info",
    interview: "attention",
    offer: "success",
    rejected: "danger",
    silent: "dormant",
} as const satisfies Record<JobApplicationStatus, string>;

/** One vacancy the person applies to, as a row of the list. */
export interface JobApplication {
    readonly id: string;
    readonly vacancyId: string;
    readonly company: string | null;
    readonly position: string | null;
    readonly status: JobApplicationStatus;
    /** `null` until the person says when it is. */
    readonly interviewAt: Date | null;
    readonly hasResume: boolean;
}

export type JobApplicationGroupName = "needsAction" | "awaitingReply" | "closed";

/** The rows of one group the server gave, and how many there are in all. */
export interface JobApplicationGroup {
    readonly name: JobApplicationGroupName;
    readonly totalCount: number;
    readonly applications: readonly JobApplication[];
}
