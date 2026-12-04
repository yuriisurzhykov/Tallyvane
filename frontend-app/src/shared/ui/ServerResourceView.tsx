"use client";

import type { ReactNode } from "react";
import { AsyncState } from "frontend-shared/ui/async-state";
import { Button } from "frontend-shared/ui/button";
import { Callout } from "frontend-shared/ui/callout";
import { Row } from "frontend-shared/ui/row";
import { Stack } from "frontend-shared/ui/stack";
import type { ServerResource } from "@/shared/api/client";
import { useConsoleStrings } from "@/shared/i18n";

export interface ServerResourceViewProps<Value> {
    readonly resource: ServerResource<Value>;
    /** Draws the content once the value is there. */
    readonly children: (value: Value) => ReactNode;
}

/** Loading, a failure with a retry, or the content; and a notice above the content when it could not be refreshed. */
export function ServerResourceView<Value>({ resource, children }: ServerResourceViewProps<Value>) {
    const t = useConsoleStrings("common");
    const { state, refresh } = resource;

    return (
        <AsyncState
            status={state.status === "failed" ? "error" : state.status}
            loadingLabel={t("loading")}
            errorMessage={t("loadFailed")}
            retryLabel={t("tryAgain")}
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
    const t = useConsoleStrings("common");
    return (
        <Callout tone="attention">
            <Row gap="inline" className="flex-wrap">
                {t("refreshFailed")}
                <Button tone="ghost" size="sm" onClick={onRetry}>{t("tryAgain")}</Button>
            </Row>
        </Callout>
    );
}
