import { ProblemError } from "frontend-shared/api";
import { selectAnswerFailureKey } from "@/features/answer-by-text-or-voice";
import type { ConsoleStringKey } from "@/shared/i18n/consoleI18n";

/** The line that tells why a correction was not made. A `409` means the words change nothing about the fact; any other failure is explained as in the answer bar. */
export function selectCorrectionFailureKey(failure: unknown): ConsoleStringKey {
    if (failure instanceof ProblemError && failure.hasStatus(409)) return "experienceConversations.nothingToCorrect";
    return `conversation.${selectAnswerFailureKey(failure)}`;
}
