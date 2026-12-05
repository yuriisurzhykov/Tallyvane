import type { Api } from "frontend-shared/api";
import { WorkExperienceApi, WorkplaceEntriesApi, type ExperienceEntry, type Workplace } from "@/entities/work-experience";

export interface WorkplaceWordsContent {
    readonly workplace: Workplace;
    readonly entries: readonly ExperienceEntry[];
}

/** One workplace and all the words said about it. Rejects when the person has no such workplace. */
export async function readWorkplaceWords(api: Api, workplaceId: string): Promise<WorkplaceWordsContent> {
    const [experience, entries] = await Promise.all([
        new WorkExperienceApi(api).read(),
        new WorkplaceEntriesApi(api).read(workplaceId),
    ]);
    const workplace = experience.workplaces.find(({ id }) => id === workplaceId);
    if (workplace === undefined) throw new Error("The person has no workplace with the requested id.");
    return { workplace, entries };
}
