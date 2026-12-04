import type { Api, ApiGetAnswer } from "frontend-shared/api";
import type { JobPreferences } from "../model/JobPreferences";

/** The signed-in person's preferences on the server. */
export class JobPreferencesApi {
    private readonly api: Api;

    public constructor(api: Api) {
        this.api = api;
    }

    public async read(): Promise<JobPreferences> {
        return JobPreferencesApi.fromWire(await this.api.get("/job-search-preferences"));
    }

    /** Replaces everything that was there. */
    public async save({ minimumSalaryCents, regions, positions }: JobPreferences): Promise<void> {
        await this.api.put("/job-search-preferences", {
            ...(minimumSalaryCents === null ? {} : { salary_from_cents: minimumSalaryCents }),
            regions: [...regions],
            positions: [...positions],
        });
    }

    private static fromWire(wire: ApiGetAnswer<"/job-search-preferences">): JobPreferences {
        return { minimumSalaryCents: wire.salary_from_cents ?? null, regions: wire.regions, positions: wire.positions };
    }
}
