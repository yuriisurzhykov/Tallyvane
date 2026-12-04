import { PageHeader } from "frontend-shared/ui/page-header";
import { ConsoleFrame } from "@/widgets/console-frame";
import { SignedInDevices } from "@/widgets/signed-in-devices";
import { consolePaths } from "@/shared/config";
import { getServerConsoleI18n } from "@/shared/i18n/server";

/** The devices the person is signed in on. */
export async function SignedInDevicesPage() {
    const { strings } = await getServerConsoleI18n();
    const back = { href: consolePaths.account, label: strings("signedInDevices.backToAccount") };
    return (
        <ConsoleFrame navigation={{ kind: "screen", closeHref: consolePaths.home, back }}>
            <PageHeader title={strings("signedInDevices.title")} />
            <SignedInDevices />
        </ConsoleFrame>
    );
}
