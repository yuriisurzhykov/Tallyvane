"use client";

import type { ReactNode } from "react";
import { AsyncState } from "frontend-shared/ui/async-state";
import { Button } from "frontend-shared/ui/button";
import { Callout } from "frontend-shared/ui/callout";
import { Row } from "frontend-shared/ui/row";
import { Stack } from "frontend-shared/ui/stack";
import type { ServerResource } from "@/shared/api/client";
import { useStrings } from "@/shared/i18n";

export interface ServerResourceViewProps<Value> {
    readonly resource: ServerResource<Value>;
    /** Draws the content once the value is there. */
    readonly children: (value: Value) => ReactNode;
}

/** Loading, a failure with a retry, or the content; and a notice above the content when it could not be refreshed. */
export function ServerResourceView<Value>({ resource, children }: ServerResourceViewProps<Value>) {
        const { state, refresh } = resource;

    return (
        <AsyncState
            status={state.status === "failed" ? "error" : state.status}
            loadingLabel={useStrings("common.loading")}
            errorMessage={useStrings("common.loadFailed")}
            retryLabel={useStrings("common.tryAgain")}
            onRetry={refresh}
        >
            {state.status === "ready" ? (
                <Stack gap="stack">
                    {state.isOutdated ? <OutdatedContentNotice onRetry={refresh} /> : null}
                    {children(state.value)}
                </Stack>
            ) : null}
        </AsyncState>
    );
}

function OutdatedContentNotice({ onRetry }: { readonly onRetry: () => void }) {
        return (
        <Callout tone="attention">
            <Row gap="inline" className="flex-wrap">
                {useStrings("common.refreshFailed")}
                <Button tone="ghost" size="sm" onClick={onRetry}>{useStrings("common.tryAgain")}</Button>
            </Row>
        </Callout>
    );
}
