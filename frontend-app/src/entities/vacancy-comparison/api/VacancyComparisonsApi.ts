import type { Api } from "frontend-shared/api";
import type { ComparisonSummary } from "../model/ComparisonSummary";
import type { VacancyComparison } from "../model/VacancyComparison";
import { vacancyComparisonFromWire } from "./vacancyComparisonFromWire";

/** Comparing a vacancy with the person's experience, which the server does. */
export class VacancyComparisonsApi {
    private readonly api: Api;

    public constructor(api: Api) {
        this.api = api;
    }

    /**
     * Compares the vacancy with the stored experience. The model is asked only when something changed since the
     * stored comparison was made. Rejects with a `409` when the vacancy has no requirements, or the person has told
     * nothing about their work.
     */
    public async compare(vacancyId: string): Promise<ComparisonSummary> {
        const wire = await this.api.trigger("/vacancy-comparisons/{vacancy}", { params: { vacancy: vacancyId } });
        return {
            company: wire.company ?? null,
            position: wire.position ?? null,
            coveredCount: wire.closed,
            requiredCount: wire.total,
        };
    }

    /** Rejects with a `404` when the vacancy has not been compared yet. */
    public async read(vacancyId: string): Promise<VacancyComparison> {
        return vacancyComparisonFromWire(await this.api.get("/vacancy-comparison/{vacancy}", { params: { vacancy: vacancyId } }));
    }
}
