import { PageHeader } from "frontend-shared/ui/page-header";
import { AuthenticatorCodeSettings } from "@/widgets/authenticator-code-settings";
import { ConsoleFrame } from "@/widgets/console-frame";
import { consolePaths } from "@/shared/config";
import { useConsoleStrings } from "@/shared/i18n";

/** The code from an app that guards the account besides Google. */
export function AuthenticatorCodePage() {
    const t = useConsoleStrings("authenticatorCode");
    const back = { href: consolePaths.account, label: t("backToAccount") };
    return (
        <ConsoleFrame navigation={{ kind: "screen", closeHref: consolePaths.home, back }}>
            <PageHeader title={t("title")} />
            <AuthenticatorCodeSettings />
        </ConsoleFrame>
    );
}
