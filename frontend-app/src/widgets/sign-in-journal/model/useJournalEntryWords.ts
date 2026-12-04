"use client";

import { useDeviceWords } from "@/entities/device";
import type { EntryWords } from "@/entities/security-entry";
import { useConsoleStringLookup } from "@/shared/i18n";

/** The words a journal entry is told with. A device the person named is called by that name alone. */
export function useJournalEntryWords(): EntryWords {
    const strings = useConsoleStringLookup();
    const device = useDeviceWords();
    return {
        titles: {
            signed_in: strings("signInJournal.signedIn"),
            totp_turned_on: strings("signInJournal.totpTurnedOn"),
            totp_turned_off: strings("signInJournal.totpTurnedOff"),
            recovery_code_spent: strings("signInJournal.recoveryCodeSpent"),
            recovery_codes_reissued: strings("signInJournal.recoveryCodesReissued"),
            other_devices_signed_out: strings("signInJournal.otherDevicesSignedOut"),
            guessing_stopped: strings("signInJournal.guessingStopped"),
        },
        withCodesLeft: (title, count) => strings("signInJournal.withCodesLeft", { title, count }),
        named: (givenName) => givenName,
        newDevice: strings("signInJournal.newDevice"),
        securityChange: strings("signInJournal.securityChange"),
        stopped: strings("signInJournal.stopped"),
        device,
    };
}
