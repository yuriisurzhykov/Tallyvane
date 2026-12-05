import type { Api } from "frontend-shared/api";
import type { ComparisonSummary } from "../model/ComparisonSummary";

/** Comparing a vacancy with the person's experience, which the server does. */
export class VacancyComparisonsApi {
    private readonly api: Api;

    public constructor(api: Api) {
        this.api = api;
    }

    /** Compares anew. Rejects with a `409` when the person has told nothing about their work. */
    public async compare(vacancyId: string): Promise<ComparisonSummary> {
        const wire = await this.api.trigger("/vacancy-comparisons/{vacancy}", { params: { vacancy: vacancyId } });
        return {
            company: wire.company ?? null,
            position: wire.position ?? null,
            coveredCount: wire.closed,
            requiredCount: wire.total,
        };
    }
}
