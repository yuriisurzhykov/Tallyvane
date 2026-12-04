"use client";

import { useState } from "react";
import { Button } from "frontend-shared/ui/button";
import { Dialog } from "frontend-shared/ui/dialog";
import { IconButton } from "frontend-shared/ui/icon-button";
import { Stack } from "frontend-shared/ui/stack";
import { useConsoleStrings } from "@/shared/i18n";

/** The question mark by the title, and the window that says where the contact details go. */
export function ContactsPrivacyDialog() {
    const t = useConsoleStrings("resumeContacts");
    const [isOpen, setIsOpen] = useState(false);

    return (
        <>
            <IconButton tone="soft" shape="round" label={t("privacyQuestion")} onClick={() => { setIsOpen(true); }}>
                ?
            </IconButton>
            <Dialog.Root open={isOpen} onOpenChange={(open) => { setIsOpen(open); }}>
                <Dialog.Popup align="center">
                    <Stack gap="stack">
                        <Dialog.Title>{t("privacyTitle")}</Dialog.Title>
                        <Dialog.Description>{t("privacyExplanation")}</Dialog.Description>
                        <Button tone="primary" size="lg" block onClick={() => { setIsOpen(false); }}>
                            {t("privacyUnderstood")}
                        </Button>
                    </Stack>
                </Dialog.Popup>
            </Dialog.Root>
        </>
    );
}
