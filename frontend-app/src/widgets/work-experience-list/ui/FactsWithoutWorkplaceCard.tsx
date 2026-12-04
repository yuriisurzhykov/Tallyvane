"use client";

import { List } from "frontend-shared/ui/list";
import { ListItem } from "frontend-shared/ui/list-item";
import type { ExperienceFact } from "@/entities/work-experience";
import { useConsoleStringLookup } from "@/shared/i18n";
import { ExperienceFactRow } from "./ExperienceFactRow";

/** The facts that belong to no workplace, in a card of their own. Their rows are not links to a workplace. */
export function FactsWithoutWorkplaceCard({ facts }: { readonly facts: readonly ExperienceFact[] }) {
    const strings = useConsoleStringLookup();
    const title = strings("workExperience.withoutWorkplace");
    return (
        <List label={title}>
            <ListItem title={title} />
            {facts.map((fact) => (
                <ExperienceFactRow key={fact.id} fact={fact} workplaceId={null} />
            ))}
        </List>
    );
}
