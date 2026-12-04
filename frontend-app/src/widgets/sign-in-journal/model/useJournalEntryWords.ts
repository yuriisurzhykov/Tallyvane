import { useDeviceWords } from "@/entities/device";
import type { EntryWords } from "@/entities/security-entry";
import { useConsoleStrings } from "@/shared/i18n";

/** The words a journal entry is told with. A device the person named is called by that name alone. */
export function useJournalEntryWords(): EntryWords {
    const t = useConsoleStrings("signInJournal");
    const device = useDeviceWords();
    return {
        titles: {
            signed_in: t("signedIn"),
            totp_turned_on: t("totpTurnedOn"),
            totp_turned_off: t("totpTurnedOff"),
            recovery_code_spent: t("recoveryCodeSpent"),
            recovery_codes_reissued: t("recoveryCodesReissued"),
            other_devices_signed_out: t("otherDevicesSignedOut"),
            guessing_stopped: t("guessingStopped"),
        },
        withCodesLeft: (title, count) => t("withCodesLeft", { title, count }),
        named: (givenName) => givenName,
        newDevice: t("newDevice"),
        securityChange: t("securityChange"),
        stopped: t("stopped"),
        device,
    };
}
