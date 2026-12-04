"use client";

import { Chip } from "frontend-shared/ui/chip";
import { useSecondFactor } from "@/entities/second-factor";
import { useConsoleStringLookup } from "@/shared/i18n";

/** Whether a code from an app guards the account. */
export function AuthenticatorCodeStatus() {
    const strings = useConsoleStringLookup();
        const { state } = useSecondFactor();
    if (state.status !== "ready") return null;
    if (state.standing.isActive()) return <Chip tone="success">{strings("account.codeIsOn")}</Chip>;
    if (state.standing.isRetired()) return <Chip tone="attention">{strings("account.codeNeedsSetUp")}</Chip>;
    return <Chip tone="neutral">{strings("account.codeIsOff")}</Chip>;
}
