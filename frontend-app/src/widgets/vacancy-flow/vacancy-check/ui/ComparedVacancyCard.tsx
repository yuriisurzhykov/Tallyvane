"use client";

import Link from "next/link";
import { Button } from "frontend-shared/ui/button";
import { Icon } from "frontend-shared/ui/icon";
import { Stack } from "frontend-shared/ui/stack";
import { Text } from "frontend-shared/ui/text";
import type { ComparisonSummary } from "@/entities/vacancy-comparison";
import { consolePaths } from "@/shared/config";
import { useConsoleStringLookup } from "@/shared/i18n";

export interface ComparedVacancyCardProps {
    readonly vacancyId: string;
    readonly summary: ComparisonSummary;
}

/** The vacancy as the server understood it, how much of it is covered, and the way to the comparison. */
export function ComparedVacancyCard({ vacancyId, summary }: ComparedVacancyCardProps) {
    const strings = useConsoleStringLookup();
    return (
        <Stack gap="stack">
            <Stack gap="inline-tight">
                {summary.company === null ? null : <Text variant="title3">{summary.company}</Text>}
                {summary.position === null ? null : <Text variant="body" color="secondary">{summary.position}</Text>}
            </Stack>
            {summary.requiredCount === 0 ? null : (
                <Text variant="body">
                    {strings("vacancyCheck.coveredRequirements", { covered: summary.coveredCount, total: summary.requiredCount })}
                </Text>
            )}
            <Button
                tone="primary"
                size="lg"
                block
                trailingIcon={<Icon name="chevronRight" />}
                nativeButton={false}
                render={<Link href={consolePaths.vacancyComparison(vacancyId)} />}
            >
                {strings("vacancyCheck.openComparison")}
            </Button>
        </Stack>
    );
}
