"use client";

import { Avatar } from "frontend-shared/ui/avatar";
import { Heading } from "frontend-shared/ui/heading";
import { Row } from "frontend-shared/ui/row";
import { Stack } from "frontend-shared/ui/stack";
import { Text } from "frontend-shared/ui/text";
import { useViewer } from "auth-kit/entities/viewer";
import { useConsoleStrings } from "@/shared/i18n";
import { selectNameInitials } from "@/shared/lib";

/** Whose account it is and how they sign in. */
export function AccountPersonHeader() {
    const t = useConsoleStrings("account");
    const personName = useViewer().label();
    return (
        <Row gap="stack">
            <Avatar.Root size="xl">
                <Avatar.Fallback>{selectNameInitials(personName)}</Avatar.Fallback>
            </Avatar.Root>
            <Stack gap="inline-tight">
                <Heading level={1} variant="title1">{personName}</Heading>
                <Text variant="small" color="secondary">{t("signedInWithGoogle")}</Text>
            </Stack>
        </Row>
    );
}
