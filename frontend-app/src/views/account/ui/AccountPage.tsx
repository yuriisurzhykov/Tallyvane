import { AccountOverview } from "@/widgets/account-overview";
import { ConsoleFrame } from "@/widgets/console-frame";
import { consolePaths } from "@/shared/config";

/** The person's account and the way to each of its settings. */
export function AccountPage() {
    return (
        <ConsoleFrame navigation={{ kind: "screen", closeHref: consolePaths.home }}>
            <AccountOverview />
        </ConsoleFrame>
    );
}
