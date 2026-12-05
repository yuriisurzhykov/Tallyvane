import { PageHeader } from "frontend-shared/ui/page-header";
import { AuthenticatorCodeSettings } from "@/widgets/authenticator-code-settings";
import { ConsoleFrame } from "@/widgets/console-frame";
import { consolePaths } from "@/shared/config";
import { getServerConsoleI18n } from "@/shared/i18n/server";

/** The code from an app that guards the account besides Google. */
export async function AuthenticatorCodePage() {
    const { strings } = await getServerConsoleI18n();
    const back = { href: consolePaths.account, label: strings("authenticatorCode.backToAccount") };
    return (
        <ConsoleFrame navigation={{ kind: "screen", closeHref: consolePaths.home, back }}>
            <PageHeader title={strings("authenticatorCode.title")} />
            <AuthenticatorCodeSettings />
        </ConsoleFrame>
    );
}
