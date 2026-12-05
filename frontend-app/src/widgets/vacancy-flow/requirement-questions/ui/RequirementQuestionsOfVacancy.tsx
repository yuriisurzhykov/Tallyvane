"use client";

import { useCallback } from "react";
import { redirect } from "next/navigation";
import { useApi } from "frontend-shared/api";
import { useServerResource } from "@/shared/api/client";
import { consolePaths } from "@/shared/config";
import { ServerResourceView } from "@/shared/ui";
import { readFirstQuestion } from "../api/readFirstQuestion";
import { RequirementQuestionsConversation } from "./RequirementQuestionsConversation";

export interface RequirementQuestionsOfVacancyProps {
    readonly vacancyId: string;
    /** The requirement the person pressed, or `null` to ask about every mandatory one. */
    readonly chosenRequirementId: string | null;
}

/** Finds what to ask and asks it. With nothing to ask it goes back to the comparison. */
export function RequirementQuestionsOfVacancy({ vacancyId, chosenRequirementId }: RequirementQuestionsOfVacancyProps) {
    const api = useApi();
    const readQuestion = useCallback(
        () => readFirstQuestion(api, vacancyId, chosenRequirementId),
        [api, vacancyId, chosenRequirementId],
    );
    const firstQuestion = useServerResource(readQuestion);
    return (
        <ServerResourceView resource={firstQuestion}>
            {(question) =>
                question === null ? (
                    redirect(consolePaths.vacancyComparison(vacancyId))
                ) : (
                    <RequirementQuestionsConversation vacancyId={vacancyId} firstQuestion={question} />
                )
            }
        </ServerResourceView>
    );
}
