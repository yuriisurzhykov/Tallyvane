import { Highlight } from "frontend-shared/ui/highlight";
import { Text } from "frontend-shared/ui/text";
import { splitTextByMarks } from "@/shared/lib";
import { markFactsInWords, type ExperienceEntry } from "../model/ExperienceEntry";
import type { ExperienceFact } from "../model/WorkExperience";
import { EXPERIENCE_CATEGORY_COLOR } from "./ExperienceCategoryMark";

export interface WordsWithFactsProps {
    readonly entry: ExperienceEntry;
    readonly facts: readonly ExperienceFact[];
    /** The fact to stand out from the others, or `null`. */
    readonly activeFactId: string | null;
}

/** The person's words as they said them, with every fact in the colour of its category. */
export function WordsWithFacts({ entry, facts, activeFactId }: WordsWithFactsProps) {
    return (
        <Text variant="body" className="whitespace-pre-line break-words">
            {splitTextByMarks(entry.words, markFactsInWords(entry, facts)).map(({ start, text, meaning: fact }) =>
                fact === null ? (
                    text
                ) : (
                    <Highlight key={start} category={EXPERIENCE_CATEGORY_COLOR[fact.category]} active={fact.id === activeFactId}>
                        {text}
                    </Highlight>
                ),
            )}
        </Text>
    );
}
