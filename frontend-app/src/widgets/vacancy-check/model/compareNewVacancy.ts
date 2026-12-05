import { ProblemError, type Api } from "frontend-shared/api";
import type { Vacancy } from "@/entities/vacancy";
import { VacanciesApi } from "@/entities/vacancy";
import { VacancyComparisonsApi, type ComparisonSummary } from "@/entities/vacancy-comparison";

export type VacancyCheckOutcome =
    | { readonly kind: "compared"; readonly summary: ComparisonSummary }
    | { readonly kind: "noRequirements" | "noExperience" | "comparisonFailed" };

/** Finds what the vacancy asks for, unless that is already known, and compares it with the person's experience. Never rejects. */
export async function compareNewVacancy(api: Api, vacancy: Vacancy): Promise<VacancyCheckOutcome> {
    try {
        if (!vacancy.hasRequirements) await new VacanciesApi(api).findRequirements(vacancy.id);
        return { kind: "compared", summary: await new VacancyComparisonsApi(api).compare(vacancy.id) };
    } catch (failure) {
        if (failure instanceof ProblemError && failure.hasStatus(422)) return { kind: "noRequirements" };
        if (failure instanceof ProblemError && failure.hasStatus(409)) return { kind: "noExperience" };
        return { kind: "comparisonFailed" };
    }
}
