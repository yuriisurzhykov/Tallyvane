"use client";

import { useSyncExternalStore } from "react";
import { Icon } from "frontend-shared/ui/icon";
import { useTheme, type ThemePreference } from "frontend-shared/ui/theme";
import { useConsoleStringLookup } from "@/shared/i18n";
import { SelectSettingRow } from "@/shared/ui";

/** The setting row where the person chooses the theme. The choice is kept in this browser only. */
export function ChangeConsoleTheme() {
    const strings = useConsoleStringLookup();
    const { preference, setPreference } = useTheme();
    const isHydrated = useSyncExternalStore(subscribeToNothing, () => true, () => false);

    return (
        <SelectSettingRow<ThemePreference>
            title={strings("theme.title")}
            icon={<Icon name="palette" />}
            // The server cannot know the choice, so naming one before the browser has read it would be a guess.
            value={isHydrated ? preference : null}
            options={[
                { value: "system", label: strings("theme.system"), icon: <Icon name="monitor" /> },
                { value: "light", label: strings("theme.light"), icon: <Icon name="sun" /> },
                { value: "dark", label: strings("theme.dark"), icon: <Icon name="moon" /> },
            ]}
            onChange={setPreference}
        />
    );
}

function subscribeToNothing(): () => void {
    return () => undefined;
}
