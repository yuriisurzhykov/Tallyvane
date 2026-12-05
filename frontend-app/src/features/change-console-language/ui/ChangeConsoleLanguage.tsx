"use client";

import { useState } from "react";
import { useRouter } from "next/navigation";
import { Callout } from "frontend-shared/ui/callout";
import { Icon } from "frontend-shared/ui/icon";
import { useConsoleLanguagePreference, useConsoleStringLookup } from "@/shared/i18n";
import type { ConsoleLanguagePreference } from "@/shared/i18n/consoleLanguage";
import { SelectSettingRow } from "@/shared/ui";
import { saveConsoleLanguagePreference } from "../api/saveConsoleLanguagePreference";

/** The setting row where the signed-in person chooses a console language or returns to browser-based selection. */
export function ChangeConsoleLanguage() {
    const router = useRouter();
    const strings = useConsoleStringLookup();
    const preference = useConsoleLanguagePreference();
    const [isSaving, setIsSaving] = useState(false);
    const [hasFailed, setHasFailed] = useState(false);

    async function savePreference(value: ConsoleLanguagePreference) {
        if (isSaving) return;
        setIsSaving(true);
        setHasFailed(false);
        try {
            await saveConsoleLanguagePreference(value);
            router.refresh();
        } catch {
            setHasFailed(true);
        } finally {
            setIsSaving(false);
        }
    }

    return (
        <SelectSettingRow<ConsoleLanguagePreference>
            title={strings("language.title")}
            icon={<Icon name="globe" />}
            value={preference}
            options={[
                { value: "browser", label: strings("language.browser") },
                { value: "en-US", label: strings("language.english") },
                { value: "ru-RU", label: strings("language.russian") },
            ]}
            onChange={(value) => { void savePreference(value); }}
            isDisabled={isSaving}
            panel={hasFailed ? <Callout tone="danger">{strings("language.saveFailed")}</Callout> : null}
        />
    );
}
