"use client";

import { Button } from "frontend-shared/ui/button";
import { Drawer } from "frontend-shared/ui/drawer";
import { Text } from "frontend-shared/ui/text";
import { selectRequirementTone, type ComparedRequirement } from "@/entities/vacancy-comparison";
import { useConsoleStringLookup } from "@/shared/i18n";
import { splitTextByMarks } from "@/shared/lib";

export interface VacancyTextDrawerProps {
    readonly vacancyText: string;
    readonly requirements: readonly ComparedRequirement[];
}

/** The button and the drawer with the whole vacancy. What it asks for stands out in the colour it has on the board. */
export function VacancyTextDrawer({ vacancyText, requirements }: VacancyTextDrawerProps) {
    const strings = useConsoleStringLookup();
    const marks = requirements.map((requirement) => ({
        start: requirement.start,
        end: requirement.end,
        meaning: selectRequirementTone(requirement),
    }));
    const title = strings("vacancyComparison.vacancyText");
    return (
        <Drawer.Root>
            <Drawer.Trigger render={<Button tone="neutral" size="lg" block>{title}</Button>} />
            <Drawer.Popup
                width="half"
                header={
                    <Drawer.Header closeLabel={strings("vacancyComparison.closeVacancyText")}>
                        <Drawer.Title>{title}</Drawer.Title>
                    </Drawer.Header>
                }
            >
                <Text variant="body" className="whitespace-pre-line break-words">
                    {splitTextByMarks(vacancyText, marks).map(({ start, text, meaning }) =>
                        meaning === null ? (
                            text
                        ) : meaning === "neutral" ? (
                            <Text key={start} variant="bodyStrong" as="span">
                                {text}
                            </Text>
                        ) : (
                            <Text key={start} variant="bodyStrong" as="span" tone={meaning}>
                                {text}
                            </Text>
                        ),
                    )}
                </Text>
            </Drawer.Popup>
        </Drawer.Root>
    );
}
