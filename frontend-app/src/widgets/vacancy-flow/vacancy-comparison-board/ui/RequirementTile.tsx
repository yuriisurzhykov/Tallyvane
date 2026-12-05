"use client";

import Link from "next/link";
import { Chip } from "frontend-shared/ui/chip";
import { Dot } from "frontend-shared/ui/dot";
import { ListItem } from "frontend-shared/ui/list-item";
import { Surface } from "frontend-shared/ui/surface";
import { selectRequirementTone, type ComparedRequirement } from "@/entities/vacancy-comparison";
import { consolePaths } from "@/shared/config";
import { useConsoleStringLookup } from "@/shared/i18n";

export interface RequirementTileProps {
    readonly vacancyId: string;
    readonly requirement: ComparedRequirement;
}

/** One requirement with the words that cover it. One that is not covered links to the question about it. */
export function RequirementTile({ vacancyId, requirement }: RequirementTileProps) {
    const strings = useConsoleStringLookup();
    const { level, evidence } = requirement;
    const tone = selectRequirementTone(requirement);
    const quote = evidence === null ? null : strings("vacancyComparison.quoted", { words: evidence });

    return (
        <Surface variant="elevated">
            {level === "present" ? (
                <ListItem
                    title={requirement.summary}
                    leading={<Dot tone={tone} />}
                    {...(quote === null ? {} : { subtitle: quote })}
                />
            ) : (
                <ListItem
                    title={requirement.summary}
                    leading={<Dot tone={tone} />}
                    {...(quote === null ? {} : { subtitle: quote })}
                    meta={<Chip tone={tone}>{strings(`vacancyComparison.${level}`)}</Chip>}
                    render={<Link href={consolePaths.requirementQuestions(vacancyId, requirement.id)} />}
                />
            )}
        </Surface>
    );
}
