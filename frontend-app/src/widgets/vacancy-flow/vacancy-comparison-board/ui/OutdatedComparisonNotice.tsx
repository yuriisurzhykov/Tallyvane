"use client";

import { useApi } from "frontend-shared/api";
import { Button } from "frontend-shared/ui/button";
import { Callout } from "frontend-shared/ui/callout";
import { Row } from "frontend-shared/ui/row";
import { Stack } from "frontend-shared/ui/stack";
import { VacancyComparisonsApi } from "@/entities/vacancy-comparison";
import { useServerRequest } from "@/shared/api/client";
import { useConsoleStringLookup } from "@/shared/i18n";
import { RequestFailureNotice } from "@/shared/ui";

export interface OutdatedComparisonNoticeProps {
    readonly vacancyId: string;
    readonly onCompared: () => void;
}

/** Says the experience changed after this comparison, and offers to compare again, since that costs the model's work. */
export function OutdatedComparisonNotice({ vacancyId, onCompared }: OutdatedComparisonNoticeProps) {
    const strings = useConsoleStringLookup();
    const api = useApi();
    const comparing = useServerRequest();

    const compareAgain = () =>
        comparing.send(async () => {
            await new VacancyComparisonsApi(api).compare(vacancyId);
            onCompared();
        });

    return (
        <Stack gap="inline">
            <Callout tone="info">
                <Row gap="inline" className="flex-wrap">
                    {strings("vacancyComparison.experienceChanged")}
                    <Button tone="neutral" size="sm" loading={comparing.isPending} onClick={() => void compareAgain()}>
                        {strings("vacancyComparison.compareAgain")}
                    </Button>
                </Row>
            </Callout>
            <RequestFailureNotice request={comparing} message={strings("vacancyComparison.compareAgainFailed")} />
        </Stack>
    );
}
