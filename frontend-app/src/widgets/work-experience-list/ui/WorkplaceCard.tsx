"use client";

import Link from "next/link";
import { Icon } from "frontend-shared/ui/icon";
import { List } from "frontend-shared/ui/list";
import { ListItem } from "frontend-shared/ui/list-item";
import { formatWorkplaceTitle, type Workplace } from "@/entities/work-experience";
import { consolePaths } from "@/shared/config";
import { useConsoleFormatting, useConsoleStringLookup } from "@/shared/i18n";
import { ExperienceFactRow } from "./ExperienceFactRow";

/** One workplace with everything told about it. */
export function WorkplaceCard({ workplace }: { readonly workplace: Workplace }) {
    const strings = useConsoleStringLookup();
    const format = useConsoleFormatting();
    const knownTitle = formatWorkplaceTitle(workplace);
    const title = knownTitle === "" ? strings("workExperience.unnamedWorkplace") : knownTitle;
    return (
        <List label={title}>
            <ListItem
                title={title}
                meta={
                    <>
                        {format.yearRange(workplace.startedMonth, workplace.endedMonth)}
                        <Icon name="chevronRight" />
                    </>
                }
                render={
                    <Link
                        href={consolePaths.workplaceWords(workplace.id)}
                        aria-label={strings("workExperience.allWords", { workplace: title })}
                    />
                }
            />
            {workplace.facts.map((fact) => (
                <ExperienceFactRow key={fact.id} fact={fact} workplaceId={workplace.id} />
            ))}
        </List>
    );
}
