"use client";

import { useCallback, useState } from "react";
import { useApi } from "frontend-shared/api";
import { EmptyState } from "frontend-shared/ui/empty-state";
import { SearchField } from "frontend-shared/ui/search-field";
import { Stack } from "frontend-shared/ui/stack";
import { JobApplicationsApi } from "@/entities/job-application";
import { useServerResource } from "@/shared/api/client";
import { useConsoleStringLookup } from "@/shared/i18n";
import { ServerResourceView } from "@/shared/ui";
import { JobApplicationGroupList } from "./JobApplicationGroupList";

/** The person's applications, found by company and grouped by what they need. */
export function JobApplicationGroups() {
    const strings = useConsoleStringLookup();
    const api = useApi();
    const [typedCompany, setTypedCompany] = useState("");
    const [company, setCompany] = useState("");
    const [showsAllAwaiting, setShowsAllAwaiting] = useState(false);
    const readGroups = useCallback(
        () => new JobApplicationsApi(api).list({ company, showsAllAwaiting }),
        [api, company, showsAllAwaiting],
    );
    const groups = useServerResource(readGroups);

    return (
        <Stack gap="section-gap">
            <SearchField
                size="lg"
                aria-label={strings("jobApplications.searchByCompany")}
                placeholder={strings("jobApplications.searchByCompany")}
                clearLabel={strings("jobApplications.clearSearch")}
                value={typedCompany}
                onChange={(event) => { setTypedCompany(event.target.value); }}
                onSearch={(searched) => { setCompany(searched.trim()); }}
            />
            <ServerResourceView resource={groups}>
                {(found) =>
                    company !== "" && found.every(({ totalCount }) => totalCount === 0) ? (
                        <EmptyState title={strings("jobApplications.nothingFound")} />
                    ) : (
                        <JobApplicationGroupList
                            groups={found}
                            onShowAllAwaiting={() => { setShowsAllAwaiting(true); }}
                            onStatusChanged={groups.refresh}
                        />
                    )
                }
            </ServerResourceView>
        </Stack>
    );
}
