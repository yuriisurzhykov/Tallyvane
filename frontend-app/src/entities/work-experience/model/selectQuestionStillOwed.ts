import { ProblemError } from "frontend-shared/api";
import type { ExperienceFollowUpQuestion } from "./ExperienceFollowUpQuestion";

/** The question the server asked stays owed after a failed answer, except when the server says it no longer exists (404). */
export function selectQuestionStillOwed(
    question: ExperienceFollowUpQuestion | null,
    failure: unknown,
): ExperienceFollowUpQuestion | null {
    if (failure instanceof ProblemError && failure.hasStatus(404)) return null;
    return question;
}
