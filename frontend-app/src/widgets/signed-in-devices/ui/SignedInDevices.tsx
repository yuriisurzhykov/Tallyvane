"use client";

import { useState } from "react";
import { AsyncState } from "frontend-shared/ui/async-state";
import { Callout } from "frontend-shared/ui/callout";
import { List } from "frontend-shared/ui/list";
import { Stack } from "frontend-shared/ui/stack";
import { useDevices, type Device } from "@/entities/device";
import { SignOutOtherDevicesButton } from "@/features/sign-out-other-devices";
import { useConsoleStrings } from "@/shared/i18n";
import { SignedInDeviceRow } from "./SignedInDeviceRow";

/** Every device the person is signed in on. */
export function SignedInDevices() {
    const common = useConsoleStrings("common");
    const { state, refresh } = useDevices();
    return (
        <AsyncState
            status={state.status === "failed" ? "error" : state.status}
            loadingLabel={common("loading")}
            errorMessage={common("loadFailed")}
            retryLabel={common("tryAgain")}
            onRetry={refresh}
        >
            {state.status === "ready" ? (
                <Stack gap="stack">
                    {state.stale ? <Callout tone="attention">{common("refreshFailed")}</Callout> : null}
                    <SignedInDeviceList devices={state.devices} onSignedOut={refresh} />
                </Stack>
            ) : null}
        </AsyncState>
    );
}

interface SignedInDeviceListProps {
    readonly devices: readonly Device[];
    readonly onSignedOut: () => void;
}

function SignedInDeviceList({ devices, onSignedOut }: SignedInDeviceListProps) {
    const t = useConsoleStrings("signedInDevices");
    const [hasFailed, setHasFailed] = useState(false);
    const now = new Date();
    const otherDeviceCount = devices.filter((device) => !device.isCurrent()).length;
    const showFailure = () => { setHasFailed(true); };
    const readDevicesAgain = () => {
        setHasFailed(false);
        onSignedOut();
    };

    return (
        <Stack gap="stack">
            {hasFailed ? <Callout tone="danger">{t("actionFailed")}</Callout> : null}
            <List label={t("title")}>
                {devices.map((device) => (
                    <SignedInDeviceRow
                        key={device.key()}
                        device={device}
                        now={now}
                        onSignedOut={readDevicesAgain}
                        onFailed={showFailure}
                    />
                ))}
            </List>
            {otherDeviceCount > 0 ? (
                <SignOutOtherDevicesButton others={otherDeviceCount} onSignedOut={readDevicesAgain} onFailed={showFailure} />
            ) : null}
        </Stack>
    );
}
