"use client";

import { useState } from "react";
import { useApi } from "frontend-shared/api";
import { Button } from "frontend-shared/ui/button";
import { Row } from "frontend-shared/ui/row";
import { Text } from "frontend-shared/ui/text";
import { Devices } from "@/entities/device";
import { useConsoleStrings } from "@/shared/i18n";
import { selectPluralForm } from "@/shared/lib";

export interface SignOutOtherDevicesButtonProps {
    /** How many other devices there are, so the question says how much it ends. */
    readonly others: number;
    readonly onSignedOut: () => void;
    readonly onFailed: () => void;
}

type Step = "resting" | "asking" | "signing-out";

/**
 * Signs out everywhere but here. It ends sessions the person cannot see being ended, so the button asks
 * once, in place, with no modal window (ADR-091): the question stays where the finger was.
 */
export function SignOutOtherDevicesButton({ others, onSignedOut, onFailed }: SignOutOtherDevicesButtonProps) {
    const t = useConsoleStrings("signedInDevices");
    const api = useApi();
    const [step, setStep] = useState<Step>("resting");
    const devices = selectPluralForm(others, { one: t("deviceOne"), few: t("deviceMany"), many: t("deviceMany") });

    const signOutOthers = async () => {
        setStep("signing-out");
        try {
            await new Devices(api).signOutOthers();
        } catch {
            setStep("resting");
            onFailed();
            return;
        }
        setStep("resting");
        onSignedOut();
    };

    if (step === "resting") {
        return (
            <Button tone="neutral" size="lg" block onClick={() => { setStep("asking"); }}>
                {t("signOutOthers")}
            </Button>
        );
    }

    return (
        <Row gap="inline" className="flex-wrap">
            <Text variant="body" className="flex-1">{t("confirmSignOut", { count: others, devices })}</Text>
            <Button tone="danger" loading={step === "signing-out"} onClick={() => void signOutOthers()}>
                {t("confirmYes")}
            </Button>
            <Button tone="ghost" disabled={step === "signing-out"} onClick={() => { setStep("resting"); }}>
                {t("confirmCancel")}
            </Button>
        </Row>
    );
}
