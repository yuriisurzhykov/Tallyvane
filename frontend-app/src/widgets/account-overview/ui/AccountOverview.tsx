"use client";

import { Icon } from "frontend-shared/ui/icon";
import { List } from "frontend-shared/ui/list";
import { Section } from "frontend-shared/ui/section";
import { Stack } from "frontend-shared/ui/stack";
import { ChangeConsoleLanguage } from "@/features/change-console-language";
import { ChangeConsoleTheme } from "@/features/change-console-theme";
import { SignOutButton } from "@/features/sign-out";
import { consolePaths } from "@/shared/config";
import { useStrings } from "@/shared/i18n";
import { AccountPersonHeader } from "./AccountPersonHeader";
import { AccountSettingLink } from "./AccountSettingLink";
import { AuthenticatorCodeStatus } from "./AuthenticatorCodeStatus";
import { SignedInDeviceCount } from "./SignedInDeviceCount";
import { SignInJournalVerdict } from "./SignInJournalVerdict";

/** The person, and every setting of the account with its present value. */
export function AccountOverview() {
        return (
        <Stack gap="section-gap">
            <AccountPersonHeader />
            <List label={useStrings("account.contacts")}>
                <AccountSettingLink href={consolePaths.resumeContacts} title={useStrings("account.contacts")} icon={<Icon name="user" />} />
            </List>
            <Section title={useStrings("account.security")}>
                <List label={useStrings("account.security")}>
                    <AccountSettingLink
                        href={consolePaths.authenticatorCode}
                        title={useStrings("account.authenticatorCode")}
                        icon={<Icon name="shield" />}
                        currentValue={<AuthenticatorCodeStatus />}
                    />
                    <AccountSettingLink
                        href={consolePaths.signedInDevices}
                        title={useStrings("account.devices")}
                        icon={<Icon name="laptop" />}
                        currentValue={<SignedInDeviceCount />}
                    />
                    <AccountSettingLink
                        href={consolePaths.signInJournal}
                        title={useStrings("account.signInJournal")}
                        icon={<Icon name="history" />}
                        currentValue={<SignInJournalVerdict />}
                    />
                </List>
            </Section>
            <Section title={useStrings("account.app")}>
                <List label={useStrings("account.app")}>
                    <ChangeConsoleLanguage />
                    <ChangeConsoleTheme />
                </List>
            </Section>
            <Section title={useStrings("account.personalData")}>
                <SignOutButton />
            </Section>
        </Stack>
    );
}
