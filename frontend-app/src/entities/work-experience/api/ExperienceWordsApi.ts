import type { Api, ApiPostAnswer } from "frontend-shared/api";
import type { ExperienceDetail, ExperienceFollowUpQuestion } from "../model/ExperienceFollowUpQuestion";

type RecordedOnWire = ApiPostAnswer<"/experience-entries">;
type DetailOnWire = NonNullable<RecordedOnWire["question"]>["detail"];

const DETAIL_FROM_WIRE: Readonly<Record<DetailOnWire, ExperienceDetail>> = {
    company: "company",
    period: "period",
    personal_contribution: "personalContribution",
    measurable_outcome: "measurableOutcome",
};

const DETAIL_TO_WIRE: Readonly<Record<ExperienceDetail, DetailOnWire>> = {
    company: "company",
    period: "period",
    personalContribution: "personal_contribution",
    measurableOutcome: "measurable_outcome",
};

/** What the person says about their work on its way to the server, which turns it into facts. */
export class ExperienceWordsApi {
    private readonly api: Api;

    public constructor(api: Api) {
        this.api = api;
    }

    /** Keeps the words. Gives the question the server asks next, or `null` when it asks none. An answered question is sent back with the words. */
    public async tell(
        words: string,
        channel: "typed" | "voice",
        answeredQuestion: ExperienceFollowUpQuestion | null,
    ): Promise<ExperienceFollowUpQuestion | null> {
        const recorded = await this.api.post("/experience-entries", {
            words,
            channel,
            ...ExperienceWordsApi.toAnsweringFields(answeredQuestion),
        });
        const question = recorded.question ?? null;
        if (question === null) return null;
        return {
            detail: DETAIL_FROM_WIRE[question.detail],
            text: question.text,
            entryId: question.entry_id,
            workplaceId: question.workplace_id ?? null,
        };
    }

    /** Corrects one fact by what the person says about it. Rejects with a `409` when the words change nothing. */
    public async correctFact(factId: string, words: string): Promise<void> {
        await this.api.post("/experience-fact-corrections", { fact_id: factId, words });
    }

    private static toAnsweringFields(answeredQuestion: ExperienceFollowUpQuestion | null) {
        if (answeredQuestion === null) return {};
        return {
            answering_detail: DETAIL_TO_WIRE[answeredQuestion.detail],
            answering_entry_id: answeredQuestion.entryId,
            ...(answeredQuestion.workplaceId === null ? {} : { workplace_id: answeredQuestion.workplaceId }),
        };
    }
}
