import type { Api } from "frontend-shared/api";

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
}
