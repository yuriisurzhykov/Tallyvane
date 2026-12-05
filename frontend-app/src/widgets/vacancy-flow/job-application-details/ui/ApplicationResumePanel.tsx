"use client";

import Link from "next/link";
import { Button } from "frontend-shared/ui/button";
import { Panel } from "frontend-shared/ui/panel";
import { consolePaths } from "@/shared/config";
import { useConsoleStringLookup } from "@/shared/i18n";

export interface ApplicationResumePanelProps {
    readonly vacancyId: string;
}

/** The résumé card. The server has no résumé yet, so the card only leads to the comparison of the vacancy. */
export function ApplicationResumePanel({ vacancyId }: ApplicationResumePanelProps) {
    const strings = useConsoleStringLookup();
    return (
        <Panel variant="elevated" padding="lg" divided={false} title={strings("jobApplicationDetails.resume")}>
            <Button
                tone="primary"
                size="lg"
                block
                nativeButton={false}
                render={<Link href={consolePaths.vacancyComparison(vacancyId)} />}
            >
                {strings("jobApplicationDetails.openComparison")}
            </Button>
        </Panel>
    );
}
