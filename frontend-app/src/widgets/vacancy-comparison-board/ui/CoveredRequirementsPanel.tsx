"use client";

import { Meter } from "frontend-shared/ui/meter";
import { Panel } from "frontend-shared/ui/panel";
import { Stack } from "frontend-shared/ui/stack";
import { Text } from "frontend-shared/ui/text";
import type { RequirementLevel, VacancyComparison } from "@/entities/vacancy-comparison";
import { useConsoleStringLookup } from "@/shared/i18n";

/** Covered parts of the meter come first, then the half covered. What is missing stays empty. */
const LEVEL_ORDER: readonly RequirementLevel[] = ["present", "partial", "missing", "neverHad"];
const SEGMENT_TONE = { present: "success", partial: "attention", missing: "neutral", neverHad: "neutral" } as const;

export interface CoveredRequirementsPanelProps {
    readonly comparison: VacancyComparison;
}

/** How much of what the vacancy demands the person's experience covers. Draws nothing when the vacancy demands nothing. */
export function CoveredRequirementsPanel({ comparison }: CoveredRequirementsPanelProps) {
    const strings = useConsoleStringLookup();
    if (comparison.requiredCount === 0) return null;

    const coveredOfRequired = strings("vacancyComparison.coveredOfRequired", {
        covered: comparison.coveredCount,
        total: comparison.requiredCount,
    });
    const caption = strings("vacancyComparison.coveredCaption");
    const requiredRequirements = comparison.requirements.filter(({ column }) => column !== "niceToHave");
    const segments = LEVEL_ORDER.flatMap((level) =>
        requiredRequirements.filter((requirement) => requirement.level === level).map(() => ({ tone: SEGMENT_TONE[level] })),
    );

    return (
        <Panel variant="elevated" padding="lg" divided={false}>
            <Stack gap="stack" className="items-center text-center">
                <Text variant="display">{coveredOfRequired}</Text>
                <Text variant="body" color="secondary">
                    {caption}
                </Text>
                <Meter label={caption} hideLabel valueText={coveredOfRequired} segments={segments} />
            </Stack>
        </Panel>
    );
}
