import type { Api, ApiGetAnswer } from "frontend-shared/api";
import type { ExperienceChannel, ExperienceEntry } from "../model/ExperienceEntry";

type ChannelOnWire = ApiGetAnswer<"/workplace-experience/{id}">["entries"][number]["channel"];

const CHANNEL_FROM_WIRE: Readonly<Record<ChannelOnWire, ExperienceChannel>> = {
    voice: "voice",
    typed: "typed",
    document_import: "documentImport",
    requirement_answer: "requirementAnswer",
    fact_correction: "factCorrection",
    resume_line_edit: "resumeLineEdit",
};

/** What the person told about one workplace, in their own words. */
export class WorkplaceEntriesApi {
    private readonly api: Api;

    public constructor(api: Api) {
        this.api = api;
    }

    public async read(workplaceId: string): Promise<readonly ExperienceEntry[]> {
        const { entries } = await this.api.get("/workplace-experience/{id}", { params: { id: workplaceId } });
        return entries.map((entry) => ({
            id: entry.id,
            saidAt: new Date(entry.said_at),
            channel: CHANNEL_FROM_WIRE[entry.channel],
            words: entry.words,
            factPositions: entry.highlights,
        }));
    }
}
