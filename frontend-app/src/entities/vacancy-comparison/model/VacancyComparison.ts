import type { ComparisonSummary } from "./ComparisonSummary";

export type RequirementColumn = "requiredCovered" | "requiredMissing" | "niceToHave";

/** `neverHad` is the person's own answer; `missing` only means nothing was told. */
export type RequirementLevel = "present" | "partial" | "missing" | "neverHad";

/** One thing the vacancy asks for, against the person's experience. */
export interface ComparedRequirement {
    readonly id: string;
    readonly column: RequirementColumn;
    readonly summary: string;
    readonly level: RequirementLevel;
    /** The person's words that cover it, or `null`. */
    readonly evidence: string | null;
    /** Where its phrase stands in the text of the vacancy. */
    readonly start: number;
    readonly end: number;
}

/** The question about a mandatory requirement to ask next. */
export interface RequirementQuestion {
    readonly requirementId: string;
    readonly phrase: string;
    /** Counted from one. */
    readonly number: number;
    readonly totalCount: number;
}

/** A vacancy against the person's experience, requirement by requirement. */
export interface VacancyComparison extends ComparisonSummary {
    /** Mandatory requirements still without an answer. */
    readonly openQuestionCount: number;
    /** The experience has changed since. */
    readonly isOutdated: boolean;
    readonly requirements: readonly ComparedRequirement[];
    /** `null` when every mandatory requirement has an answer. */
    readonly nextQuestion: RequirementQuestion | null;
}

export type RequirementTone = "success" | "attention" | "danger" | "neutral";

/** The colour of a requirement in the board, the meter and the text of the vacancy. A gap in what is only nice to have is no alarm. */
export function selectRequirementTone({ level, column }: Pick<ComparedRequirement, "level" | "column">): RequirementTone {
    switch (level) {
        case "present":
            return "success";
        case "partial":
            return "attention";
        case "neverHad":
            return "neutral";
        case "missing":
            return column === "niceToHave" ? "neutral" : "danger";
    }
}
