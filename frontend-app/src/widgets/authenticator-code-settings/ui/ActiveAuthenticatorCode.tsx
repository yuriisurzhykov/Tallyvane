"use client";

import { Icon } from "frontend-shared/ui/icon";
import { Panel } from "frontend-shared/ui/panel";
import { Row } from "frontend-shared/ui/row";
import { Stack } from "frontend-shared/ui/stack";
import { Text } from "frontend-shared/ui/text";
import { Tile } from "frontend-shared/ui/tile";
import type { Standing } from "@/entities/second-factor";
import { DisableTotp } from "@/features/disable-totp";
import { useConsoleFormatting, useConsoleStringLookup, useStrings } from "@/shared/i18n";
import { RecoveryCodesPanelCard } from "./RecoveryCodesPanelCard";

export interface ActiveAuthenticatorCodeProps {
    readonly standing: Standing;
    /** Something was changed on the server: the screen reads the standing again. */
    readonly onChanged: () => void;
}

/** The code is on: since when, what is left to recover with, and the way to turn it off. */
export function ActiveAuthenticatorCode({ standing, onChanged }: ActiveAuthenticatorCodeProps) {
    const format = useConsoleFormatting();
    const strings = useConsoleStringLookup();
    const isOnLabel = useStrings("authenticatorCode.isOn");
    const whenAskedLabel = useStrings("authenticatorCode.whenAsked");
    const confirmationNotice = useStrings("authenticatorCode.confirmationNotice");
    const turnedOnAt = standing.turnedOnAt();
    return (
        <Stack gap="stack">
            <Panel variant="elevated" padding="lg">
                <Row gap="stack">
                    <Tile size="xl" tone="success"><Icon name="shield" /></Tile>
                    <Stack gap="inline-tight">
                        <Text variant="bodyStrong">
                            {turnedOnAt === null ? isOnLabel : strings("authenticatorCode.isOnSince", { date: format.dayAndMonth(turnedOnAt) })}
                        </Text>
                        <Text variant="small" color="secondary">{whenAskedLabel}</Text>
                    </Stack>
                </Row>
            </Panel>
            <RecoveryCodesPanelCard standing={standing} onReissued={onChanged} />
            <DisableTotp onDisabled={onChanged} />
            <Text variant="small" color="secondary">{confirmationNotice}</Text>
        </Stack>
    );
}
