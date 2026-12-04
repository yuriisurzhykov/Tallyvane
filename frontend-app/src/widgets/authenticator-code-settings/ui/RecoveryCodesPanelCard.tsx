"use client";

import { Panel } from "frontend-shared/ui/panel";
import { Row } from "frontend-shared/ui/row";
import { Stack } from "frontend-shared/ui/stack";
import { Text } from "frontend-shared/ui/text";
import type { Standing } from "@/entities/second-factor";
import { ReissueRecoveryCodes } from "@/features/reissue-recovery-codes";
import { useConsoleStrings } from "@/shared/i18n";

export interface RecoveryCodesPanelCardProps {
    readonly standing: Standing;
    readonly onReissued: () => void;
}

/** How many recovery codes are left, and the way to get new ones. The new codes open in the same card. */
export function RecoveryCodesPanelCard({ standing, onReissued }: RecoveryCodesPanelCardProps) {
    const t = useConsoleStrings("authenticatorCode");
    const left = standing.codesLeft();
    const total = standing.codesIssued();
    return (
        <Panel variant="elevated" padding="lg" divided={false} title={t("recoveryCodes")}>
            <Row gap="stack" className="flex-wrap justify-between">
                <Stack gap="inline-tight">
                    <Text variant="bodyStrong">
                        {total === null ? t("codesLeft", { left }) : t("codesLeftOfTotal", { left, total })}
                    </Text>
                    <Text variant="small" color="secondary">{t("whyCodes")}</Text>
                </Stack>
                <ReissueRecoveryCodes onFinished={onReissued} />
            </Row>
        </Panel>
    );
}
