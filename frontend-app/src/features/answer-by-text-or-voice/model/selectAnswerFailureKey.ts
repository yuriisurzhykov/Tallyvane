import { ProblemError } from "frontend-shared/api";

export type AnswerFailureKey = "wordsKeptForLater" | "dailyLimitReached" | "sendFailed";

/** The string of the `conversation` namespace that explains why an answer was not understood. The server keeps the words before it asks a model. */
export function selectAnswerFailureKey(failure: unknown): AnswerFailureKey {
    if (!(failure instanceof ProblemError)) return "sendFailed";
    if (failure.hasStatus(503)) return "wordsKeptForLater";
    if (failure.hasStatus(429)) return "dailyLimitReached";
    return "sendFailed";
}
