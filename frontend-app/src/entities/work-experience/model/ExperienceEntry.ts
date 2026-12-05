import type { TextMark } from "@/shared/lib";
import type { ExperienceFact } from "./WorkExperience";

/** How the words reached us. */
export type ExperienceChannel =
    | "voice"
    | "typed"
    | "documentImport"
    | "requirementAnswer"
    | "factCorrection"
    | "resumeLineEdit";

/** Something the person told at one time, kept whole. */
export interface ExperienceEntry {
    readonly id: string;
    readonly saidAt: Date;
    readonly channel: ExperienceChannel;
    readonly words: string;
    /** Which parts of the words became facts. */
    readonly factPositions: readonly { readonly start: number; readonly end: number }[];
}

/** The parts of an entry that are facts we know, each with its fact. The server marks places only, so a fact is found by its quote. */
export function markFactsInWords(entry: ExperienceEntry, facts: readonly ExperienceFact[]): TextMark<ExperienceFact>[] {
    return entry.factPositions.flatMap(({ start, end }) => {
        const fact = facts.find(({ quote }) => quote === entry.words.slice(start, end));
        return fact === undefined ? [] : [{ start, end, meaning: fact }];
    });
}
