import { useConsoleStrings } from "@/shared/i18n";
import type { DeviceWords } from "./DeviceLabel";

/** The words a device is described with, in the language of the console. */
export function useDeviceWords(): DeviceWords {
    const t = useConsoleStrings("deviceLabel");
    return {
        unknownDevice: t("unknownDevice"),
        otherBrowser: t("otherBrowser"),
        unknownSystem: t("unknownSystem"),
        mobile: t("mobile"),
        described: (browser, system) => t("described", { browser, system }),
    };
}
