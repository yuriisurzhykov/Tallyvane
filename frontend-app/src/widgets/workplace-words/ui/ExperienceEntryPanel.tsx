"use client";

import { Panel } from "frontend-shared/ui/panel";
import { Row } from "frontend-shared/ui/row";
import { Stack } from "frontend-shared/ui/stack";
import { Text } from "frontend-shared/ui/text";
import {
    EXPERIENCE_FACT_CATEGORIES,
    ExperienceCategoryMark,
    markFactsInWords,
    WordsWithFacts,
    type WordsWithFactsProps,
} from "@/entities/work-experience";
import { useConsoleFormatting, useConsoleStringLookup } from "@/shared/i18n";

/** One entry: when and how it was said, the words, and the categories found in them. */
export function ExperienceEntryPanel({ entry, facts, activeFactId }: WordsWithFactsProps) {
    const strings = useConsoleStringLookup();
    const format = useConsoleFormatting();
    const foundCategories = new Set(markFactsInWords(entry, facts).map(({ meaning }) => meaning.category));
    return (
        <Panel variant="elevated" padding="lg" divided={false}>
            <Stack gap="stack">
                <Text variant="small" color="secondary">
                    {strings("workplaceWords.saidWhenAndHow", {
                        day: format.dayAndMonth(entry.saidAt),
                        channel: strings(`workplaceWords.${entry.channel}`),
                    })}
                </Text>
                <WordsWithFacts entry={entry} facts={facts} activeFactId={activeFactId} />
                {foundCategories.size === 0 ? null : (
                    <Row gap="inline" className="flex-wrap">
                        {EXPERIENCE_FACT_CATEGORIES.filter((category) => foundCategories.has(category)).map((category) => (
                            <ExperienceCategoryMark key={category} category={category} />
                        ))}
                    </Row>
                )}
            </Stack>
        </Panel>
    );
}
