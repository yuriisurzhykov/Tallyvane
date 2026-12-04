import { ConsoleFrame } from "@/widgets/console-frame";
import { SignInJournalEntries, SignInJournalHeader } from "@/widgets/sign-in-journal";
import { consolePaths } from "@/shared/config";
import { useConsoleStrings } from "@/shared/i18n";

/** What happened to the security of the account. */
export function SignInJournalPage() {
    const t = useConsoleStrings("signInJournal");
    const back = { href: consolePaths.account, label: t("backToAccount") };
    return (
        <ConsoleFrame navigation={{ kind: "screen", closeHref: consolePaths.home, back }}>
            <SignInJournalHeader />
            <SignInJournalEntries />
        </ConsoleFrame>
    );
}
