"use client";

import { useCallback } from "react";
import { useApi } from "frontend-shared/api";
import { PageHeader } from "frontend-shared/ui/page-header";
import { Stack } from "frontend-shared/ui/stack";
import { formatWorkplaceTitle } from "@/entities/work-experience";
import { useServerResource } from "@/shared/api/client";
import { useConsoleFormatting, useConsoleStringLookup } from "@/shared/i18n";
import { ServerResourceView } from "@/shared/ui";
import { readWorkplaceWords } from "../api/readWorkplaceWords";
import { ExperienceEntryPanel } from "./ExperienceEntryPanel";

export interface WorkplaceWordsProps {
    readonly workplaceId: string;
    /** The fact the person came to see, or `null`. */
    readonly activeFactId: string | null;
}

/** Everything the person said about one workplace, in their own words. */
export function WorkplaceWords({ workplaceId, activeFactId }: WorkplaceWordsProps) {
    const strings = useConsoleStringLookup();
    const format = useConsoleFormatting();
    const api = useApi();
    const content = useServerResource(useCallback(() => readWorkplaceWords(api, workplaceId), [api, workplaceId]));
    return (
        <ServerResourceView resource={content}>
            {({ workplace, entries }) => {
                const title = formatWorkplaceTitle(workplace);
                return (
                    <Stack gap="stack">
                        <PageHeader
                            title={title === "" ? strings("workExperience.unnamedWorkplace") : title}
                            subtitle={format.yearRange(workplace.startedMonth, workplace.endedMonth)}
                        />
                        {entries.map((entry) => (
                            <ExperienceEntryPanel key={entry.id} entry={entry} facts={workplace.facts} activeFactId={activeFactId} />
                        ))}
                    </Stack>
                );
            }}
        </ServerResourceView>
    );
}
