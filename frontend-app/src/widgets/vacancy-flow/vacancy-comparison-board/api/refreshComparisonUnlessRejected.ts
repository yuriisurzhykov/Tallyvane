import type { Api } from "frontend-shared/api";
import { JobApplicationsApi } from "@/entities/job-application";
import { VacancyComparisonsApi } from "@/entities/vacancy-comparison";

/**
 * Compares the vacancy again, unless its job application is rejected or the applications cannot be read.
 * Never rejects: when the comparison fails, the stored one stays and the server marks it as outdated.
 */
export async function refreshComparisonUnlessRejected(api: Api, vacancyId: string): Promise<void> {
    if (!(await isComparisonWanted(api, vacancyId))) return;
    try {
        await new VacancyComparisonsApi(api).compare(vacancyId);
    } catch {
        // The stored comparison is shown instead; the server marks it as outdated.
    }
}

/** False for a rejected application, and also when the applications cannot be read. */
async function isComparisonWanted(api: Api, vacancyId: string): Promise<boolean> {
    try {
        const groups = await new JobApplicationsApi(api).list({ company: "", showsAllAwaiting: false });
        const isRejected = groups.some(
            ({ name, applications }) =>
                name === "closed" && applications.some((application) => application.vacancyId === vacancyId),
        );
        return !isRejected;
    } catch {
        return false;
    }
}
