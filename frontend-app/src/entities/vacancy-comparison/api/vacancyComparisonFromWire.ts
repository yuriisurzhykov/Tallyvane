import type { ApiGetAnswer } from "frontend-shared/api";
import type { ComparedRequirement, RequirementColumn, RequirementLevel, VacancyComparison } from "../model/VacancyComparison";

type VacancyComparisonOnWire = ApiGetAnswer<"/vacancy-comparison/{vacancy}">;
type RequirementOnWire = VacancyComparisonOnWire["rows"][number];

const COLUMN_FROM_WIRE: Readonly<Record<RequirementOnWire["column"], RequirementColumn>> = {
    required_covered: "requiredCovered",
    required_missing: "requiredMissing",
    nice_to_have: "niceToHave",
};

const LEVEL_FROM_WIRE: Readonly<Record<RequirementOnWire["level"], RequirementLevel>> = {
    present: "present",
    partial: "partial",
    missing: "missing",
    never_had: "neverHad",
};

/** The comparison the server gives when it is read and after every answer. */
export function vacancyComparisonFromWire(wire: VacancyComparisonOnWire): VacancyComparison {
    const { next_question: question } = wire;
    return {
        company: wire.company ?? null,
        position: wire.position ?? null,
        coveredCount: wire.closed,
        requiredCount: wire.total,
        openQuestionCount: wire.open_questions,
        isOutdated: wire.outdated,
        requirements: wire.rows.map(requirementFromWire),
        nextQuestion:
            question === undefined
                ? null
                : {
                      requirementId: question.requirement_id,
                      phrase: question.phrase,
                      number: question.number,
                      totalCount: question.total,
                  },
    };
}

function requirementFromWire(wire: RequirementOnWire): ComparedRequirement {
    return {
        id: wire.requirement_id,
        column: COLUMN_FROM_WIRE[wire.column],
        summary: wire.summary,
        level: LEVEL_FROM_WIRE[wire.level],
        evidence: wire.evidence ?? null,
        start: wire.start,
        end: wire.end,
    };
}
