"use client";

import { useState } from "react";
import { Button } from "frontend-shared/ui/button";
import { Panel } from "frontend-shared/ui/panel";
import { Stack } from "frontend-shared/ui/stack";
import { Text } from "frontend-shared/ui/text";
import { Truncate } from "frontend-shared/ui/truncate";
import { useConsoleStringLookup } from "@/shared/i18n";

const FOLDED_LINE_COUNT = 4;

export interface VacancyTextPanelProps {
    /** Third-party text: it is drawn as plain text only, never as markup or links. */
    readonly vacancyText: string;
}

/** The text of the vacancy, folded to its first lines until the person asks for all of it. */
export function VacancyTextPanel({ vacancyText }: VacancyTextPanelProps) {
    const strings = useConsoleStringLookup();
    const [isFolded, setIsFolded] = useState(true);
    // The line breaks of the pasted vacancy are kept, and a long address wraps inside the column.
    const text = <Text variant="body" className="whitespace-pre-line break-words">{vacancyText}</Text>;
    return (
        <Panel variant="elevated" padding="lg" divided={false} title={strings("jobApplicationDetails.vacancy")}>
            <Stack gap="stack">
                {isFolded ? <Truncate lines={FOLDED_LINE_COUNT}>{text}</Truncate> : text}
                <Button tone="neutral" block aria-expanded={!isFolded} onClick={() => { setIsFolded(!isFolded); }}>
                    {isFolded ? strings("jobApplicationDetails.showWholeText") : strings("jobApplicationDetails.foldText")}
                </Button>
            </Stack>
        </Panel>
    );
}
