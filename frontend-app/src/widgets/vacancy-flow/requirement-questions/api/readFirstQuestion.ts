import { ProblemError, type Api } from "frontend-shared/api";
import { VacanciesApi } from "@/entities/vacancy";
import { VacancyComparisonsApi } from "@/entities/vacancy-comparison";
import type { AskedRequirement } from "../model/AskedRequirement";
import { selectFirstQuestion } from "../model/selectFirstQuestion";

/**
 * What the questions screen asks first. Gives `null` when the vacancy was never compared, so the caller sends the
 * person on to the comparison.
 */
export async function readFirstQuestion(
    api: Api,
    vacancyId: string,
    chosenRequirementId: string | null,
): Promise<AskedRequirement | null> {
    try {
        const [comparison, vacancy] = await Promise.all([
            new VacancyComparisonsApi(api).read(vacancyId),
            new VacanciesApi(api).read(vacancyId),
        ]);
        return selectFirstQuestion(comparison, vacancy.text, chosenRequirementId);
    } catch (failure) {
        if (failure instanceof ProblemError && failure.hasStatus(404)) return null;
        throw failure;
    }
}
