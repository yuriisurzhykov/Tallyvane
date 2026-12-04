"use client";

import { useState } from "react";
import { useRouter } from "next/navigation";
import { Callout } from "frontend-shared/ui/callout";
import { ChoiceCard } from "frontend-shared/ui/choice-card";
import { RadioGroup } from "frontend-shared/ui/radio-group";
import { Section } from "frontend-shared/ui/section";
import { useStrings, useConsoleLanguagePreference } from "@/shared/i18n";
import { isConsoleLanguagePreference } from "@/shared/i18n/consoleLanguage";
import { saveConsoleLanguagePreference } from "../api/saveConsoleLanguagePreference";

/** Lets the signed-in person choose a console language or return to browser-based selection. */
export function ChangeConsoleLanguage() {
    const router = useRouter();
    const preference = useConsoleLanguagePreference();
    const [isSaving, setIsSaving] = useState(false);
    const [hasFailed, setHasFailed] = useState(false);
    const title = useStrings("language.title");
    const optionsLabel = useStrings("language.options");
    const browserLabel = useStrings("language.browser");
    const englishLabel = useStrings("language.english");
    const russianLabel = useStrings("language.russian");
    const failureLabel = useStrings("language.saveFailed");

    async function savePreference(value: string) {
        if (!isConsoleLanguagePreference(value) || isSaving) return;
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
        <Section title={title}>
            <RadioGroup
                value={preference}
                aria-label={optionsLabel}
                onValueChange={(value) => { void savePreference(value); }}
            >
                <ChoiceCard value="browser" title={browserLabel} disabled={isSaving} />
                <ChoiceCard value="en-US" title={englishLabel} disabled={isSaving} />
                <ChoiceCard value="ru-RU" title={russianLabel} disabled={isSaving} />
            </RadioGroup>
            {hasFailed ? <Callout tone="danger">{failureLabel}</Callout> : null}
        </Section>
    );
}
