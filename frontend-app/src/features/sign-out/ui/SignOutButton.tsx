"use client";

import { useApi } from "frontend-shared/api";
import { Button } from "frontend-shared/ui/button";
import { Icon } from "frontend-shared/ui/icon";
import { Stack } from "frontend-shared/ui/stack";
import { useServerRequest } from "@/shared/api/client";
import { useConsoleStrings } from "@/shared/i18n";
import { RequestFailureNotice } from "@/shared/ui";

/** Ends the session on the server and leaves for the sign-in page. */
export function SignOutButton() {
    const t = useConsoleStrings("account");
    const api = useApi();
    const signingOut = useServerRequest();

    const signOut = () =>
        signingOut.send(async () => {
            await api.delete("/session");
            window.location.replace("/login");
        });

    return (
        <Stack gap="inline">
            <RequestFailureNotice request={signingOut} message={t("signOutFailed")} />
            <Button
                tone="neutral"
                size="lg"
                block
                leadingIcon={<Icon name="logout" />}
                loading={signingOut.isPending}
                onClick={() => void signOut()}
            >
                {t("signOut")}
            </Button>
        </Stack>
    );
}
