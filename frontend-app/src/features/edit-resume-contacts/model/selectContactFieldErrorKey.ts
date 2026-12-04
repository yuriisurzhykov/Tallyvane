import { ProblemError } from "frontend-shared/api";
import type { ResumeContactField } from "@/entities/resume-contact";

/** The string that says what is wrong with a field, or `null` when the server had nothing against it. */
export function selectContactFieldErrorKey(failure: unknown, field: ResumeContactField): "wrongEmail" | "tooLong" | null {
    if (!(failure instanceof ProblemError)) return null;
    switch (failure.fieldCode(field)) {
        case "not_an_email":
            return "wrongEmail";
        case "too_long":
            return "tooLong";
        default:
            return null;
    }
}
