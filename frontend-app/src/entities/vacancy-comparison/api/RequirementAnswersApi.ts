import type { Api } from "frontend-shared/api";
import type { RequirementAnswerResult } from "../model/RequirementAnswerResult";
import type { VacancyComparison } from "../model/VacancyComparison";
import { vacancyComparisonFromWire } from "./vacancyComparisonFromWire";

/** What the person says about one requirement of a vacancy. Every answer gives the comparison as it is after it. */
export class RequirementAnswersApi {
    private readonly api: Api;
    private readonly vacancyId: string;

    public constructor(api: Api, vacancyId: string) {
        this.api = api;
        this.vacancyId = vacancyId;
    }

    /** Keeps the words. Gives the comparison, and the follow-up question about a new fact when the server owes one. */
    public async answer(requirementId: string, words: string, channel: "typed" | "voice"): Promise<RequirementAnswerResult> {
        const wire = await this.api.post(
            "/requirement-answers/{requirement}",
            { vacancy_id: this.vacancyId, words, channel },
            { params: { requirement: requirementId } },
        );
        const question = wire.question;
        return {
            comparison: vacancyComparisonFromWire(wire),
            followUp: question === undefined ? null : { text: question.text, entryId: question.entry_id },
        };
    }

    /** The person never had such experience. */
    public async decline(requirementId: string): Promise<VacancyComparison> {
        const wire = await this.api.post(
            "/requirement-declines/{requirement}",
            { vacancy_id: this.vacancyId },
            { params: { requirement: requirementId } },
        );
        return vacancyComparisonFromWire(wire);
    }
}
