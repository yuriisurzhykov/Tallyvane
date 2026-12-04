"use client";

import { useState } from "react";
import { Button } from "frontend-shared/ui/button";
import { Dialog } from "frontend-shared/ui/dialog";
import { IconButton } from "frontend-shared/ui/icon-button";
import { Stack } from "frontend-shared/ui/stack";
import { useStrings } from "@/shared/i18n";

/** The question mark by the title, and the window that says where the contact details go. */
export function ContactsPrivacyDialog() {
        const [isOpen, setIsOpen] = useState(false);

    return (
        <>
            <IconButton tone="soft" shape="round" label={useStrings("resumeContacts.privacyQuestion")} onClick={() => { setIsOpen(true); }}>
                ?
            </IconButton>
            <Dialog.Root open={isOpen} onOpenChange={(open) => { setIsOpen(open); }}>
                <Dialog.Popup align="center">
                    <Stack gap="stack">
                        <Dialog.Title>{useStrings("resumeContacts.privacyTitle")}</Dialog.Title>
                        <Dialog.Description>{useStrings("resumeContacts.privacyExplanation")}</Dialog.Description>
                        <Button tone="primary" size="lg" block onClick={() => { setIsOpen(false); }}>
                            {useStrings("resumeContacts.privacyUnderstood")}
                        </Button>
                    </Stack>
                </Dialog.Popup>
            </Dialog.Root>
        </>
    );
}
