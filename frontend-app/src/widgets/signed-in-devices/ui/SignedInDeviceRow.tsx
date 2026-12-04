"use client";

import { Chip } from "frontend-shared/ui/chip";
import { Icon } from "frontend-shared/ui/icon";
import { ListItem } from "frontend-shared/ui/list-item";
import { Tile } from "frontend-shared/ui/tile";
import { useDeviceWords, type Device } from "@/entities/device";
import { SignOutDeviceButton } from "@/features/sign-out-device";
import { CONSOLE_LOCALE, useConsoleStrings } from "@/shared/i18n";

export interface SignedInDeviceRowProps {
    readonly device: Device;
    readonly now: Date;
    readonly onSignedOut: () => void;
    readonly onFailed: () => void;
}

/** One device: what it is, when and where it was last seen, and the way to sign out on it. */
export function SignedInDeviceRow({ device, now, onSignedOut, onFailed }: SignedInDeviceRowProps) {
    const t = useConsoleStrings("signedInDevices");
    const deviceWords = useDeviceWords();
    const givenName = device.givenName();
    const lastSeen = device.isActiveAt(now) ? t("activeNow") : device.lastActiveAgo(now, CONSOLE_LOCALE);
    const city = device.city();

    return (
        <ListItem
            title={givenName === "" ? device.description(deviceWords) : givenName}
            subtitle={city === null ? lastSeen : `${lastSeen} · ${city}`}
            leading={<Tile shape="circle"><Icon name={device.isMobile() ? "phone" : "laptop"} /></Tile>}
            actions={
                device.isCurrent() ? (
                    <Chip tone="success">{t("currentDevice")}</Chip>
                ) : (
                    <SignOutDeviceButton device={device} onSignedOut={onSignedOut} onFailed={onFailed} />
                )
            }
        />
    );
}
