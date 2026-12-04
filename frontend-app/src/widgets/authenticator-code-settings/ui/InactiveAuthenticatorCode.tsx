"use client";

import { Panel } from "frontend-shared/ui/panel";
import { Stack } from "frontend-shared/ui/stack";
import { Text } from "frontend-shared/ui/text";
import type { Standing } from "@/entities/second-factor";
import { DisableTotp } from "@/features/disable-totp";
import { EnableTotp } from "@/features/enable-totp";
import { useConsoleStringLookup } from "@/shared/i18n";

export interface InactiveAuthenticatorCodeProps {
    readonly standing: Standing;
    readonly onChanged: () => void;
}

/** There is no code in force: it was never on, or a spent recovery code retired the app. Both are set up here. */
export function InactiveAuthenticatorCode({ standing, onChanged }: InactiveAuthenticatorCodeProps) {
    const strings = useConsoleStringLookup();
    const isRetired = standing.isRetired();
    return (
        <Stack gap="stack">
            <Panel variant="elevated" padding="lg" divided={false} title={isRetired ? strings("authenticatorCode.isRetired") : strings("authenticatorCode.isOff")}>
                <Stack gap="stack">
                    <Text variant="body" color="secondary">{isRetired ? strings("authenticatorCode.retiredExplanation") : strings("authenticatorCode.offExplanation")}</Text>
                    <EnableTotp again={isRetired} onFinished={onChanged} />
                </Stack>
            </Panel>
            {isRetired ? <DisableTotp onDisabled={onChanged} /> : null}
        </Stack>
    );
}
