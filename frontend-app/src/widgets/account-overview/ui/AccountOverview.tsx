"use client";

import { Icon } from "frontend-shared/ui/icon";
import { List } from "frontend-shared/ui/list";
import { Section } from "frontend-shared/ui/section";
import { Stack } from "frontend-shared/ui/stack";
import { SignOutButton } from "@/features/sign-out";
import { consolePaths } from "@/shared/config";
import { useConsoleStrings } from "@/shared/i18n";
import { AccountPersonHeader } from "./AccountPersonHeader";
import { AccountSettingLink } from "./AccountSettingLink";
import { AuthenticatorCodeStatus } from "./AuthenticatorCodeStatus";
import { SignedInDeviceCount } from "./SignedInDeviceCount";
import { SignInJournalVerdict } from "./SignInJournalVerdict";

/** The person, and every setting of the account with its present value. */
export function AccountOverview() {
    const t = useConsoleStrings("account");
    return (
        <Stack gap="section-gap">
            <AccountPersonHeader />
            <List label={t("contacts")}>
                <AccountSettingLink href={consolePaths.resumeContacts} title={t("contacts")} icon={<Icon name="user" />} />
            </List>
            <Section title={t("security")}>
                <List label={t("security")}>
                    <AccountSettingLink
                        href={consolePaths.authenticatorCode}
                        title={t("authenticatorCode")}
                        icon={<Icon name="shield" />}
                        currentValue={<AuthenticatorCodeStatus />}
                    />
                    <AccountSettingLink
                        href={consolePaths.signedInDevices}
                        title={t("devices")}
                        icon={<Icon name="laptop" />}
                        currentValue={<SignedInDeviceCount />}
                    />
                    <AccountSettingLink
                        href={consolePaths.signInJournal}
                        title={t("signInJournal")}
                        icon={<Icon name="history" />}
                        currentValue={<SignInJournalVerdict />}
                    />
                </List>
            </Section>
            <Section title={t("personalData")}>
                <SignOutButton />
            </Section>
        </Stack>
    );
}
