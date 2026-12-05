"use client";

import { useCallback, useState } from "react";
import { useApi } from "frontend-shared/api";
import { EmptyState } from "frontend-shared/ui/empty-state";
import { Icon } from "frontend-shared/ui/icon";
import { Panel } from "frontend-shared/ui/panel";
import { SearchField } from "frontend-shared/ui/search-field";
import { Stack } from "frontend-shared/ui/stack";
import { Tile } from "frontend-shared/ui/tile";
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
        async () => ({ company, groups: await new JobApplicationsApi(api).list({ company, showsAllAwaiting }) }),
        [api, company, showsAllAwaiting],
    );
    const groups = useServerResource(readGroups);
    const hasNoApplications = typedCompany === "" && company === "" && groups.state.status === "ready" &&
        groups.state.value.company === "" && groups.state.value.groups.every(({ totalCount }) => totalCount === 0);
    const searchLabel = strings("jobApplications.searchByCompany");

    return (
        <Panel variant="elevated" padding="lg" divided={false}>
            <Stack gap="section-gap">
                {hasNoApplications ? null : (
                    <SearchField
                        size="lg"
                        showSearchIcon={false}
                        aria-label={searchLabel}
                        placeholder={searchLabel}
                        clearLabel={strings("jobApplications.clearSearch")}
                        value={typedCompany}
                        onChange={(event) => { setTypedCompany(event.target.value); }}
                        onSearch={(searched) => { setCompany(searched.trim()); }}
                    />
                )}
                <ServerResourceView resource={groups}>
                    {({ groups: found }) => {
                        if (hasNoApplications) {
                            return (
                                <EmptyState
                                    icon={<Tile size="xl" shape="circle"><Icon name="briefcase" size="lg" /></Tile>}
                                    title={strings("jobApplications.emptyTitle")}
                                    description={strings("jobApplications.emptyDescription")}
                                />
                            );
                        }
                        if (found.every(({ totalCount }) => totalCount === 0)) {
                            return <EmptyState title={strings("jobApplications.nothingFound")} />;
                        }
                        return (
                            <JobApplicationGroupList
                                groups={found}
                                onShowAllAwaiting={() => { setShowsAllAwaiting(true); }}
                                onStatusChanged={groups.refresh}
                            />
                        );
                    }}
                </ServerResourceView>
            </Stack>
        </Panel>
    );
}
