import type { Api } from "frontend-shared/api";

/** How much of the journal of the last days is worth a look. */
export interface SecurityActivitySummary {
    readonly notableCount: number;
    readonly days: number;
}

/** The count of notable journal entries on the server. */
export class SecurityActivitySummaryApi {
    private readonly api: Api;

    public constructor(api: Api) {
        this.api = api;
    }

    public async read(): Promise<SecurityActivitySummary> {
        const wire = await this.api.get("/security-activity-summary");
        return { notableCount: wire.notable_count, days: wire.days };
    }
}
