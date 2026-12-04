import { PageHeader } from "frontend-shared/ui/page-header";
import { ConsoleFrame } from "@/widgets/console-frame";
import { SignedInDevices } from "@/widgets/signed-in-devices";
import { consolePaths } from "@/shared/config";
import { useConsoleStrings } from "@/shared/i18n";

/** The devices the person is signed in on. */
export function SignedInDevicesPage() {
    const t = useConsoleStrings("signedInDevices");
    const back = { href: consolePaths.account, label: t("backToAccount") };
    return (
        <ConsoleFrame navigation={{ kind: "screen", closeHref: consolePaths.home, back }}>
            <PageHeader title={t("title")} />
            <SignedInDevices />
        </ConsoleFrame>
    );
}
