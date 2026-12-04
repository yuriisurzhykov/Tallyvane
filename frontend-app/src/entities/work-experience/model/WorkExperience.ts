export const EXPERIENCE_FACT_CATEGORIES = ["workplace", "project", "technology", "result", "mentoring", "documentation"] as const;

export type ExperienceFactCategory = (typeof EXPERIENCE_FACT_CATEGORIES)[number];

/** One thing about the person's work, kept with the words it was said in. */
export interface ExperienceFact {
    readonly id: string;
    readonly category: ExperienceFactCategory;
    readonly quote: string;
}

export interface Workplace {
    readonly id: string;
    readonly company: string | null;
    readonly position: string | null;
    /** `2023-04`, or `2023` when only the year is known. */
    readonly startedMonth: string | null;
    /** `2023-04`, or `2023` when only the year is known. `null` while the person still works there, or never said. */
    readonly endedMonth: string | null;
    readonly facts: readonly ExperienceFact[];
}

/** Everything the person has told about their work. */
export interface WorkExperience {
    readonly workplaces: readonly Workplace[];
    readonly factsWithoutWorkplace: readonly ExperienceFact[];
}

/** "Bank · Android developer": the part that is known, or an empty text when neither part is. */
export function formatWorkplaceTitle({ company, position }: Pick<Workplace, "company" | "position">): string {
    return [company, position].filter((part) => part !== null).join(" · ");
}

/** The fact with this id wherever it is, or `null`. */
export function findExperienceFact(experience: WorkExperience, factId: string): ExperienceFact | null {
    const facts = [...experience.workplaces.flatMap((workplace) => workplace.facts), ...experience.factsWithoutWorkplace];
    return facts.find((fact) => fact.id === factId) ?? null;
}
