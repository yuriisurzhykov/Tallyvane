import type { Api, ApiGetAnswer } from "frontend-shared/api";
import type { JobApplicationGroup, JobApplicationGroupName, JobApplicationStatus } from "../model/JobApplication";
import { jobApplicationFromWire, STATUS_ON_WIRE } from "./jobApplicationFromWire";

type GroupNameOnWire = ApiGetAnswer<"/job-applications">["groups"][number]["group"];

const GROUP_NAME_FROM_WIRE: Readonly<Record<GroupNameOnWire, JobApplicationGroupName>> = {
    needs_action: "needsAction",
    awaiting_reply: "awaitingReply",
    closed: "closed",
};

/** The most rows the server gives for one group. */
const ALL_ROWS = 200;

export interface JobApplicationListRequest {
    /** A part of the company name, or an empty text for every company. */
    readonly company: string;
    /** False gives only the first few that wait for a reply. */
    readonly showsAllAwaiting: boolean;
}

/** The person's job applications on the server. */
export class JobApplicationsApi {
    private readonly api: Api;

    public constructor(api: Api) {
        this.api = api;
    }

    public async list({ company, showsAllAwaiting }: JobApplicationListRequest): Promise<readonly JobApplicationGroup[]> {
        const { groups } = await this.api.get("/job-applications", {
            query: {
                needsAction: ALL_ROWS,
                closed: ALL_ROWS,
                ...(showsAllAwaiting ? { awaiting: ALL_ROWS } : {}),
                ...(company === "" ? {} : { company }),
            },
        });
        return groups.map(({ group, total, items }) => ({
            name: GROUP_NAME_FROM_WIRE[group],
            totalCount: total,
            applications: items.map(jobApplicationFromWire),
        }));
    }

    public async changeStatus(applicationId: string, status: JobApplicationStatus): Promise<void> {
        await this.api.put(
            "/job-application-status/{id}",
            { status: STATUS_ON_WIRE[status] },
            { params: { id: applicationId } },
        );
    }
}
