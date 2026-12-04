"use client";

import Link from "next/link";
import { Icon } from "frontend-shared/ui/icon";
import { IconButton } from "frontend-shared/ui/icon-button";
import { ListItem } from "frontend-shared/ui/list-item";
import { ExperienceCategoryMark, type ExperienceFact } from "@/entities/work-experience";
import { consolePaths } from "@/shared/config";
import { useConsoleStringLookup } from "@/shared/i18n";

export interface ExperienceFactRowProps {
    readonly fact: ExperienceFact;
    /** Whose words the row opens, or `null` for a fact that belongs to no workplace. */
    readonly workplaceId: string | null;
}

/** One fact: the words on one line, the category, and the way to correct it. */
export function ExperienceFactRow({ fact, workplaceId }: ExperienceFactRowProps) {
    const strings = useConsoleStringLookup();
    return (
        <ListItem
            density="slim"
            title={strings("workExperience.quoted", { words: fact.quote })}
            meta={<ExperienceCategoryMark category={fact.category} />}
            actions={
                <IconButton
                    tone="soft"
                    label={strings("workExperience.correctFact", { words: fact.quote })}
                    render={<Link href={consolePaths.correctExperienceFact(fact.id)} />}
                >
                    <Icon name="edit" />
                </IconButton>
            }
            {...(workplaceId === null ? {} : { render: <Link href={consolePaths.workplaceWords(workplaceId, fact.id)} /> })}
        />
    );
}
