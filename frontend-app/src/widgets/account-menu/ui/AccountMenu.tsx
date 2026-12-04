"use client";

import Link from "next/link";
import { Button } from "frontend-shared/ui/button";
import { Menu } from "frontend-shared/ui/menu";
import { useViewer } from "auth-kit/entities/viewer";
import { SignOutMenuItem } from "@/features/sign-out";
import { useAuthStrings } from "@/shared/i18n/auth";

/** The signed-in person's name in the top bar, with what can be done as them. */
export function AccountMenu() {
    const t = useAuthStrings("account");
    const viewer = useViewer();
    return (
        <Menu.Root>
            <Menu.Trigger render={<Button tone="ghost" size="sm" aria-label={t("menu")}>{viewer.label()}</Button>} />
            <Menu.Popup align="end">
                <Menu.Item render={<Link href="/settings/security" />}>{t("security")}</Menu.Item>
                <Menu.Item render={<Link href="/settings/devices" />}>{t("devices")}</Menu.Item>
                <Menu.Item render={<Link href="/settings/activity" />}>{t("activity")}</Menu.Item>
                <SignOutMenuItem />
            </Menu.Popup>
        </Menu.Root>
    );
}
