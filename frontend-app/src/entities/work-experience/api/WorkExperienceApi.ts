import type { Api, ApiGetAnswer } from "frontend-shared/api";
import type { ExperienceFact, WorkExperience } from "../model/WorkExperience";

type WorkExperienceOnWire = ApiGetAnswer<"/work-experience">;
type FactOnWire = WorkExperienceOnWire["without_workplace"][number];

/** The signed-in person's work experience on the server. */
export class WorkExperienceApi {
    private readonly api: Api;

    public constructor(api: Api) {
        this.api = api;
    }

    public async read(): Promise<WorkExperience> {
        const wire = await this.api.get("/work-experience");
        return {
            workplaces: wire.workplaces.map((workplace) => ({
                id: workplace.id,
                company: workplace.company ?? null,
                position: workplace.position ?? null,
                startedMonth: workplace.started_month ?? null,
                endedMonth: workplace.ended_month ?? null,
                facts: workplace.facts.map((fact) => WorkExperienceApi.factFromWire(fact)),
            })),
            factsWithoutWorkplace: wire.without_workplace.map((fact) => WorkExperienceApi.factFromWire(fact)),
        };
    }

    private static factFromWire({ id, category, quote }: FactOnWire): ExperienceFact {
        return { id, category, quote };
    }
}
