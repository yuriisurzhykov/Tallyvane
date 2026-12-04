"use client";

import { Icon } from "frontend-shared/ui/icon";
import { Panel } from "frontend-shared/ui/panel";
import { Row } from "frontend-shared/ui/row";
import { Stack } from "frontend-shared/ui/stack";
import { Text } from "frontend-shared/ui/text";
import { Tile } from "frontend-shared/ui/tile";
import type { Standing } from "@/entities/second-factor";
import { DisableTotp } from "@/features/disable-totp";
import { useConsoleStrings } from "@/shared/i18n";
import { formatDayAndMonth } from "@/shared/lib";
import { RecoveryCodesPanelCard } from "./RecoveryCodesPanelCard";

export interface ActiveAuthenticatorCodeProps {
    readonly standing: Standing;
    /** Something was changed on the server: the screen reads the standing again. */
    readonly onChanged: () => void;
}

/** The code is on: since when, what is left to recover with, and the way to turn it off. */
export function ActiveAuthenticatorCode({ standing, onChanged }: ActiveAuthenticatorCodeProps) {
    const t = useConsoleStrings("authenticatorCode");
    const turnedOnAt = standing.turnedOnAt();
    return (
        <Stack gap="stack">
            <Panel variant="elevated" padding="lg">
                <Row gap="stack">
                    <Tile size="xl" tone="success"><Icon name="shield" /></Tile>
                    <Stack gap="inline-tight">
                        <Text variant="bodyStrong">
                            {turnedOnAt === null ? t("isOn") : t("isOnSince", { date: formatDayAndMonth(turnedOnAt) })}
                        </Text>
                        <Text variant="small" color="secondary">{t("whenAsked")}</Text>
                    </Stack>
                </Row>
            </Panel>
            <RecoveryCodesPanelCard standing={standing} onReissued={onChanged} />
            <DisableTotp onDisabled={onChanged} />
            <Text variant="small" color="secondary">{t("confirmationNotice")}</Text>
        </Stack>
    );
}
