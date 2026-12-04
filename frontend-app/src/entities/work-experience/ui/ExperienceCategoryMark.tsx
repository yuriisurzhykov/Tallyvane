"use client";

import { Highlight, type HighlightCategory } from "frontend-shared/ui/highlight";
import { useConsoleStringLookup } from "@/shared/i18n";
import type { ExperienceFactCategory } from "../model/WorkExperience";

/** The colour each category has everywhere: in the list, in the person's words and in the résumé sources. */
export const EXPERIENCE_CATEGORY_COLOR = {
    workplace: "place",
    project: "project",
    technology: "tech",
    result: "result",
    mentoring: "mentor",
    documentation: "docs",
} as const satisfies Record<ExperienceFactCategory, HighlightCategory>;

/** The name of a category in its colour. */
export function ExperienceCategoryMark({ category }: { readonly category: ExperienceFactCategory }) {
    const strings = useConsoleStringLookup();
    return <Highlight category={EXPERIENCE_CATEGORY_COLOR[category]}>{strings(`workExperience.${category}`)}</Highlight>;
}
