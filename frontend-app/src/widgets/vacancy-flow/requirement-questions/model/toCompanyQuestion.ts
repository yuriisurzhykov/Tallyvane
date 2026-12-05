import type { RequirementFollowUp } from "@/entities/vacancy-comparison";
import type { ExperienceFollowUpQuestion } from "@/entities/work-experience";

/** Turns the question about a new fact into the company question the experience answer must carry back. */
export function toCompanyQuestion(followUp: RequirementFollowUp): ExperienceFollowUpQuestion {
    return {
        detail: "company",
        text: followUp.text,
        entryId: followUp.entryId,
        workplaceId: null,
    };
}
