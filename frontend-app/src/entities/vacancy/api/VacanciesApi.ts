import type { Api } from "frontend-shared/api";
import type { Vacancy } from "../model/Vacancy";

/** The vacancies the person has brought, on the server. */
export class VacanciesApi {
    private readonly api: Api;

    public constructor(api: Api) {
        this.api = api;
    }

    /** Keeps a vacancy given by its link or its whole text. The same vacancy twice gives the same id. */
    public async save(linkOrText: string): Promise<string> {
        const { vacancy_id: vacancyId } = await this.api.post("/vacancies", { text_or_link: linkOrText });
        return vacancyId;
    }

    /** One vacancy the person kept. */
    public async read(vacancyId: string): Promise<Vacancy> {
        const wire = await this.api.get("/vacancy/{id}", { params: { id: vacancyId } });
        return {
            id: wire.id,
            company: wire.company ?? null,
            position: wire.position ?? null,
            link: wire.link ?? null,
            text: wire.text,
            hasRequirements: wire.requirements.length > 0,
        };
    }

    /** Has the server find what the vacancy asks for. Rejects with a `422` when it asks for nothing. */
    public async findRequirements(vacancyId: string): Promise<void> {
        await this.api.trigger("/vacancy-requirement-extractions/{vacancy}", { params: { vacancy: vacancyId } });
    }
}
