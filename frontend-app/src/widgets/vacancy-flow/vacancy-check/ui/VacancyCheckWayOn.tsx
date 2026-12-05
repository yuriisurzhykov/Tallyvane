"use client";

import Link from "next/link";
import { Button } from "frontend-shared/ui/button";
import { consolePaths } from "@/shared/config";
import { useConsoleStringLookup } from "@/shared/i18n";
import type { VacancyCheckOutcome } from "../model/compareNewVacancy";

export interface VacancyCheckWayOnProps {
    readonly outcomeKind: VacancyCheckOutcome["kind"];
    readonly onCheckAgain: () => void;
}

/** What the person can do when the vacancy was not compared. Draws nothing when it was. */
export function VacancyCheckWayOn({ outcomeKind, onCheckAgain }: VacancyCheckWayOnProps) {
    const strings = useConsoleStringLookup();
    switch (outcomeKind) {
        case "compared":
            return null;
        case "comparisonFailed":
            return <Button tone="neutral" shape="pill" onClick={() => { onCheckAgain(); }}>{strings("common.tryAgain")}</Button>;
        case "noRequirements":
            return (
                <Button tone="neutral" shape="pill" nativeButton={false} render={<Link href={consolePaths.jobApplications} />}>
                    {strings("vacancyCheck.bringAnotherVacancy")}
                </Button>
            );
        case "noExperience":
            return (
                <Button
                    tone="neutral"
                    shape="pill"
                    nativeButton={false}
                    render={<Link href={consolePaths.tellExperience("text", "lastJob")} />}
                >
                    {strings("vacancyCheck.tellAboutExperience")}
                </Button>
            );
    }
}
