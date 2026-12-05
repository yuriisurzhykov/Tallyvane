import type { JobApplication, JobApplicationStatus } from "./JobApplication";

/**
 * One thing that happened to an application. `interviewAt` is `null` when the history line
 * of a scheduled interview carries no time.
 */
export type JobApplicationEvent =
    | { readonly kind: "vacancyAdded" | "resumeBuilt"; readonly happenedAt: Date }
    | { readonly kind: "interviewScheduled"; readonly interviewAt: Date | null; readonly happenedAt: Date }
    | { readonly kind: "statusChanged"; readonly status: JobApplicationStatus; readonly happenedAt: Date };

/** An application with everything that happened to it, the oldest first. */
export interface JobApplicationDetails extends JobApplication {
    readonly history: readonly JobApplicationEvent[];
}
