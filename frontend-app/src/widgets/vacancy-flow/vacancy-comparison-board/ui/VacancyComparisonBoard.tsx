"use client";

import { redirect } from "next/navigation";
import { PageHeader } from "frontend-shared/ui/page-header";
import { Stack } from "frontend-shared/ui/stack";
import { consolePaths } from "@/shared/config";
import { useConsoleStringLookup } from "@/shared/i18n";
import { ServerResourceView } from "@/shared/ui";
import type { ComparedVacancy } from "../api/readComparedVacancy";
import { useComparedVacancy } from "../model/useComparedVacancy";
import { ComparisonDock } from "./ComparisonDock";
import { CoveredRequirementsPanel } from "./CoveredRequirementsPanel";
import { OutdatedComparisonNotice } from "./OutdatedComparisonNotice";
import { RequirementColumns } from "./RequirementColumns";

export interface VacancyComparisonBoardProps {
    readonly vacancyId: string;
}

/** A vacancy against the person's experience. One that was never compared goes to be checked first. */
export function VacancyComparisonBoard({ vacancyId }: VacancyComparisonBoardProps) {
    const strings = useConsoleStringLookup();
    const comparedVacancy = useComparedVacancy(vacancyId);

    const showComparison = (vacancy: ComparedVacancy | null) => {
        if (vacancy === null) return redirect(consolePaths.vacancyCheck(vacancyId));
        const { comparison, vacancyText } = vacancy;
        return (
            <Stack gap="section-gap">
                <PageHeader
                    align="center"
                    title={comparison.company ?? strings("vacancyComparison.unnamedVacancy")}
                    {...(comparison.position === null ? {} : { subtitle: comparison.position })}
                />
                {comparison.isOutdated ? (
                    <OutdatedComparisonNotice vacancyId={vacancyId} onCompared={comparedVacancy.refresh} />
                ) : null}
                <CoveredRequirementsPanel comparison={comparison} />
                <RequirementColumns vacancyId={vacancyId} comparison={comparison} />
                <ComparisonDock vacancyId={vacancyId} comparison={comparison} vacancyText={vacancyText} />
            </Stack>
        );
    };

    return <ServerResourceView resource={comparedVacancy}>{showComparison}</ServerResourceView>;
}
