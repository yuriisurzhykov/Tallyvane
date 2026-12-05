"use client";

import { useConsoleStringLookup } from "@/shared/i18n";
import type { DeviceWords } from "./DeviceLabel";

/** The words a device is described with, in the language of the console. */
export function useDeviceWords(): DeviceWords {
    const strings = useConsoleStringLookup();
    return {
        unknownDevice: strings("deviceLabel.unknownDevice"),
        otherBrowser: strings("deviceLabel.otherBrowser"),
        unknownSystem: strings("deviceLabel.unknownSystem"),
        mobile: strings("deviceLabel.mobile"),
        described: (browser, system) => strings("deviceLabel.described", { browser, system }),
    };
}
