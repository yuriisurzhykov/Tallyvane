"use client";

import Link from "next/link";
import { Button } from "frontend-shared/ui/button";
import { Dock } from "frontend-shared/ui/dock";
import { consolePaths } from "@/shared/config";
import { useConsoleFormatting, useConsoleStringLookup } from "@/shared/i18n";
import type { VacancyComparison } from "@/entities/vacancy-comparison";
import { VacancyTextDrawer } from "./VacancyTextDrawer";

export interface ComparisonDockProps {
    readonly vacancyId: string;
    readonly comparison: VacancyComparison;
    readonly vacancyText: string;
}

/** The next step towards answering the open questions, and the text of the vacancy. */
export function ComparisonDock({ vacancyId, comparison, vacancyText }: ComparisonDockProps) {
    const strings = useConsoleStringLookup();
    const format = useConsoleFormatting();
    const { openQuestionCount } = comparison;
    const hasOpenQuestions = openQuestionCount > 0;
    const questions = format.pluralForm(openQuestionCount, {
        one: strings("vacancyComparison.questionOne"),
        few: strings("vacancyComparison.questionFew"),
        many: strings("vacancyComparison.questionMany"),
        other: strings("vacancyComparison.questionOther"),
    });

    return (
        <Dock label={strings("vacancyComparison.dockLabel")} columns={hasOpenQuestions ? 2 : 1}>
            {hasOpenQuestions ? (
                <Button
                    tone="primary"
                    size="lg"
                    block
                    nativeButton={false}
                    render={<Link href={consolePaths.requirementQuestions(vacancyId)} />}
                >
                    {strings("vacancyComparison.answerQuestions", { count: openQuestionCount, questions })}
                </Button>
            ) : null}
            <VacancyTextDrawer vacancyText={vacancyText} requirements={comparison.requirements} />
        </Dock>
    );
}
