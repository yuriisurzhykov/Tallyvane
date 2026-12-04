"use client";

import { Chip } from "frontend-shared/ui/chip";
import { useSecondFactor } from "@/entities/second-factor";
import { useConsoleStrings } from "@/shared/i18n";

/** Whether a code from an app guards the account. */
export function AuthenticatorCodeStatus() {
    const t = useConsoleStrings("account");
    const { state } = useSecondFactor();
    if (state.status !== "ready") return null;
    if (state.standing.isActive()) return <Chip tone="success">{t("codeIsOn")}</Chip>;
    if (state.standing.isRetired()) return <Chip tone="attention">{t("codeNeedsSetUp")}</Chip>;
    return <Chip tone="neutral">{t("codeIsOff")}</Chip>;
}
