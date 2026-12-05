"use client";

import { useCallback } from "react";
import { useApi } from "frontend-shared/api";
import { EmptyState } from "frontend-shared/ui/empty-state";
import { Stack } from "frontend-shared/ui/stack";
import { WorkExperienceApi, type WorkExperience } from "@/entities/work-experience";
import { useServerResource } from "@/shared/api/client";
import { useConsoleStringLookup } from "@/shared/i18n";
import { ServerResourceView } from "@/shared/ui";
import { FactsWithoutWorkplaceCard } from "./FactsWithoutWorkplaceCard";
import { WorkplaceCard } from "./WorkplaceCard";

/** Everything the person has told about their work, a card for each workplace. */
export function WorkExperienceList() {
    const api = useApi();
    const experience = useServerResource(useCallback(() => new WorkExperienceApi(api).read(), [api]));
    return <ServerResourceView resource={experience}>{(told) => <WorkplaceCards experience={told} />}</ServerResourceView>;
}

function WorkplaceCards({ experience }: { readonly experience: WorkExperience }) {
    const strings = useConsoleStringLookup();
    const { workplaces, factsWithoutWorkplace } = experience;
    if (workplaces.length === 0 && factsWithoutWorkplace.length === 0) {
        return <EmptyState title={strings("workExperience.nothingTold")} />;
    }
    return (
        <Stack gap="stack">
            {workplaces.map((workplace) => (
                <WorkplaceCard key={workplace.id} workplace={workplace} />
            ))}
            {factsWithoutWorkplace.length === 0 ? null : <FactsWithoutWorkplaceCard facts={factsWithoutWorkplace} />}
        </Stack>
    );
}
