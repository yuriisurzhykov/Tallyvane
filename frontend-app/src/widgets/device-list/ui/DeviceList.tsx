"use client";

import { useState } from "react";
import { AsyncState } from "frontend-shared/ui/async-state";
import { Badge } from "frontend-shared/ui/badge";
import { Button } from "frontend-shared/ui/button";
import { Callout } from "frontend-shared/ui/callout";
import { List } from "frontend-shared/ui/list";
import { ListItem } from "frontend-shared/ui/list-item";
import { Row } from "frontend-shared/ui/row";
import { Skeleton } from "frontend-shared/ui/skeleton";
import { Stack } from "frontend-shared/ui/stack";
import { Text } from "frontend-shared/ui/text";
import { useDevices, type Device, type DeviceWords } from "@/entities/device";
import { DeviceNameEdit } from "@/features/rename-device";
import { SignOutDeviceButton } from "@/features/sign-out-device";
import { SignOutOtherDevicesButton } from "@/features/sign-out-other-devices";
import { useStrings } from "@/shared/i18n";

const LOCALE = "en";

/** Every device the person is signed in on, each with what can be done to it. */
export function DeviceList() {
    const t = useStrings("devices");
    const { state, refresh } = useDevices();
    const [failed, setFailed] = useState(false);

    const words: DeviceWords = {
        unknownDevice: t("unknownDevice"),
        otherBrowser: t("otherBrowser"),
        unknownSystem: t("unknownSystem"),
        mobile: t("mobile"),
        described: (browser, system) => t("described", { browser, system }),
    };

    const changed = () => {
        setFailed(false);
        refresh();
    };

    return (
        <AsyncState
            status={state.status === "failed" ? "error" : state.status}
            loadingLabel={t("loading")}
            errorMessage={t("loadFailed")}
            retryLabel={t("tryAgain")}
            onRetry={refresh}
            placeholder={
                <Stack gap="stack">
                    <Skeleton className="h-20 w-full" />
                    <Skeleton className="h-20 w-full" />
                </Stack>
            }
        >
            {state.status === "ready" ? renderDevices(state) : null}
        </AsyncState>
    );

    function renderDevices(ready: Extract<typeof state, { status: "ready" }>) {
        const now = new Date();
        const others = ready.devices.filter((device) => !device.isCurrent()).length;

        return (
            <Stack gap="stack">
                {failed ? <Callout tone="danger">{t("actionFailed")}</Callout> : null}
                {ready.stale ? (
                    <Callout tone="attention">
                        <Row gap="inline" className="flex-wrap items-center">
                            {t("refreshFailed")}
                            <Button tone="ghost" size="sm" onClick={refresh}>{t("tryAgain")}</Button>
                        </Row>
                    </Callout>
                ) : null}
                <List variant="separate" gap="stack">
                    {ready.devices.map((device) => (
                        <DeviceRow
                            key={device.key()}
                            device={device}
                            words={words}
                            now={now}
                            onChanged={changed}
                            onFailed={() => { setFailed(true); }}
                        />
                    ))}
                </List>
                {others > 0 ? (
                    <Row gap="inline">
                        <SignOutOtherDevicesButton others={others} onSignedOut={changed} onFailed={() => { setFailed(true); }} />
                    </Row>
                ) : null}
            </Stack>
        );
    }
}

interface DeviceRowProps {
    readonly device: Device;
    readonly words: DeviceWords;
    readonly now: Date;
    readonly onChanged: () => void;
    readonly onFailed: () => void;
}

function DeviceRow({ device, words, now, onChanged, onFailed }: DeviceRowProps) {
    const t = useStrings("devices");
    const description = device.description(words);
    const named = device.givenName() !== "";
    const activity = device.isActiveAt(now)
        ? t("activeNow")
        : t("activeAgo", { when: device.lastActiveAgo(now, LOCALE) });

    return (
        <ListItem
            content={
                <Stack gap="stack-tight">
                    <Row gap="inline" className="flex-wrap items-center">
                        <DeviceNameEdit device={device} fallbackLabel={description} onChanged={onChanged} />
                        {device.isCurrent() ? <Badge tone="info">{t("thisDevice")}</Badge> : null}
                    </Row>
                    {named ? <Text variant="small" color="secondary">{description}</Text> : null}
                    <Text variant="small" color="muted" title={t("lastActiveOn", { time: device.lastActiveOn(LOCALE) })}>
                        {t("signedInOn", { date: device.signedInOn(LOCALE) })} · {activity}
                    </Text>
                </Stack>
            }
            actions={<SignOutDeviceButton device={device} onSignedOut={onChanged} onFailed={onFailed} />}
        />
    );
}
