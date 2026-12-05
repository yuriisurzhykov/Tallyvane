import { ProblemError, type Api } from "frontend-shared/api";
import { VacanciesApi } from "@/entities/vacancy";
import { VacancyComparisonsApi, type VacancyComparison } from "@/entities/vacancy-comparison";
import { refreshComparisonUnlessRejected } from "./refreshComparisonUnlessRejected";

export interface ComparedVacancy {
    readonly comparison: VacancyComparison;
    readonly vacancyText: string;
}

/**
 * Refreshes the comparison first, then reads it with the text of the vacancy. Gives `null` when the vacancy
 * has never been compared, so the caller can send the person to check it first.
 */
export async function readComparedVacancy(api: Api, vacancyId: string): Promise<ComparedVacancy | null> {
    try {
        await refreshComparisonUnlessRejected(api, vacancyId);
        const [comparison, vacancy] = await Promise.all([
            new VacancyComparisonsApi(api).read(vacancyId),
            new VacanciesApi(api).read(vacancyId),
        ]);
        return { comparison, vacancyText: vacancy.text };
    } catch (failure) {
        if (failure instanceof ProblemError && failure.hasStatus(404)) return null;
        throw failure;
    }
}
