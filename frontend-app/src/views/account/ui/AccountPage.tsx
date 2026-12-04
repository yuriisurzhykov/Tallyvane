import { AccountOverview } from "@/widgets/account-overview";
import { ConsoleFrame } from "@/widgets/console-frame";
import { ChangeConsoleLanguage } from "@/features/change-console-language";
import { consolePaths } from "@/shared/config";
import { Stack } from "frontend-shared/ui/stack";

/** The person's account and the way to each of its settings. */
export function AccountPage() {
    return (
        <ConsoleFrame navigation={{ kind: "screen", closeHref: consolePaths.home }}>
            <Stack gap="section-gap">
                <AccountOverview />
                <ChangeConsoleLanguage />
            </Stack>
        </ConsoleFrame>
    );
}
