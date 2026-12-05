import type { Api } from "frontend-shared/api";
import { VacancyComparisonsApi, type VacancyComparison } from "@/entities/vacancy-comparison";

/**
 * The comparison as it is after the experience has changed: compared again, then read. When any of that fails, the
 * comparison that came with the last answer goes on instead. Never rejects.
 */
export async function readRefreshedComparison(
    api: Api,
    vacancyId: string,
    comparisonWithAnswer: VacancyComparison,
): Promise<VacancyComparison> {
    try {
        const comparisons = new VacancyComparisonsApi(api);
        await comparisons.compare(vacancyId);
        return await comparisons.read(vacancyId);
    } catch {
        return comparisonWithAnswer;
    }
}
