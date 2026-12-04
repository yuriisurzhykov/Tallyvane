"use client";

import { AsyncState } from "frontend-shared/ui/async-state";
import { Callout } from "frontend-shared/ui/callout";
import { Stack } from "frontend-shared/ui/stack";
import { useSecondFactor } from "@/entities/second-factor";
import { useConsoleStringLookup } from "@/shared/i18n";
import { ActiveAuthenticatorCode } from "./ActiveAuthenticatorCode";
import { InactiveAuthenticatorCode } from "./InactiveAuthenticatorCode";

/**
 * The code from an authenticator app as the server has it now. It is read again after every change and never
 * edited locally; while recovery codes are on show it is not read, so they cannot be swapped away unsaved.
 */
export function AuthenticatorCodeSettings() {
    const { state, refresh } = useSecondFactor();
    const strings = useConsoleStringLookup();
    return (
        <AsyncState
            status={state.status === "failed" ? "error" : state.status}
            loadingLabel={strings("common.loading")}
            errorMessage={strings("common.loadFailed")}
            retryLabel={strings("common.tryAgain")}
            onRetry={refresh}
        >
            {state.status === "ready" ? (
                <Stack gap="stack">
                    {state.stale ? <Callout tone="attention">{strings("common.refreshFailed")}</Callout> : null}
                    {state.standing.isActive() ? (
                        <ActiveAuthenticatorCode standing={state.standing} onChanged={refresh} />
                    ) : (
                        <InactiveAuthenticatorCode standing={state.standing} onChanged={refresh} />
                    )}
                </Stack>
            ) : null}
        </AsyncState>
    );
}
