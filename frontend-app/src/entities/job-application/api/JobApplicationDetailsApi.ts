import type { Api, ApiGetAnswer } from "frontend-shared/api";
import type { JobApplicationDetails, JobApplicationEvent } from "../model/JobApplicationDetails";
import { jobApplicationFromWire, STATUS_FROM_WIRE } from "./jobApplicationFromWire";

type HistoryLineOnWire = ApiGetAnswer<"/job-application/{id}">["history"][number];

/** One job application on the server, with its history. */
export class JobApplicationDetailsApi {
    private readonly api: Api;

    public constructor(api: Api) {
        this.api = api;
    }

    /** The server sends the history newest first; the app shows it oldest first. */
    public async read(applicationId: string): Promise<JobApplicationDetails> {
        const wire = await this.api.get("/job-application/{id}", { params: { id: applicationId } });
        const history = wire.history.flatMap((line) => JobApplicationDetailsApi.eventFromWire(line)).reverse();
        return { ...jobApplicationFromWire(wire), history };
    }

    /** `zone` is the person's time zone by its IANA name. */
    public async scheduleInterview(applicationId: string, interviewAt: Date, zone: string): Promise<void> {
        await this.api.put(
            "/job-application-interview/{id}",
            { at: interviewAt.toISOString(), zone },
            { params: { id: applicationId } },
        );
    }

    /** A status line without a status names no change the app can show, so it gives no event. */
    private static eventFromWire(line: HistoryLineOnWire): JobApplicationEvent[] {
        const happenedAt = new Date(line.at);
        switch (line.kind) {
            case "vacancy_added":
                return [{ kind: "vacancyAdded", happenedAt }];
            case "resume_built":
                return [{ kind: "resumeBuilt", happenedAt }];
            case "interview_scheduled":
                return [
                    {
                        kind: "interviewScheduled",
                        interviewAt: line.interview_at === undefined ? null : new Date(line.interview_at),
                        happenedAt,
                    },
                ];
            case "status_changed":
                return line.status === undefined
                    ? []
                    : [{ kind: "statusChanged", status: STATUS_FROM_WIRE[line.status], happenedAt }];
        }
    }
}
