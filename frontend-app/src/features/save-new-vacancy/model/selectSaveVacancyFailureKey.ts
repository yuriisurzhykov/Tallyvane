import { ProblemError } from "frontend-shared/api";
import type { ConsoleStringKey } from "@/shared/i18n/consoleI18n";

/**
 * The string that says why the vacancy was not kept, or `null` when nothing failed.
 * The server answers 422 for a text or a page it cannot read.
 */
export function selectSaveVacancyFailureKey(failure: unknown): ConsoleStringKey | null {
    if (failure === null) return null;
    if (failure instanceof ProblemError && failure.hasStatus(422)) return "newVacancy.notReadable";
    return "common.saveFailed";
}
