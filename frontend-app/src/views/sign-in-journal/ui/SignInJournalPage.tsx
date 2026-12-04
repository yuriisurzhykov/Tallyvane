import { ConsoleFrame } from "@/widgets/console-frame";
import { SignInJournalEntries, SignInJournalHeader } from "@/widgets/sign-in-journal";
import { consolePaths } from "@/shared/config";
import { getServerConsoleI18n } from "@/shared/i18n/server";

/** What happened to the security of the account. */
export async function SignInJournalPage() {
    const { strings } = await getServerConsoleI18n();
    const back = { href: consolePaths.account, label: strings("signInJournal.backToAccount") };
    return (
        <ConsoleFrame navigation={{ kind: "screen", closeHref: consolePaths.home, back }}>
            <SignInJournalHeader />
            <SignInJournalEntries />
        </ConsoleFrame>
    );
}
