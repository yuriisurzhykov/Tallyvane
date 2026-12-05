export type ExperienceDetail = "company" | "period" | "personalContribution" | "measurableOutcome";

/** The one thing the server asks after hearing the person; the answer to it must carry it back. */
export interface ExperienceFollowUpQuestion {
    readonly detail: ExperienceDetail;
    readonly text: string;
    readonly entryId: string;
    readonly workplaceId: string | null;
}
