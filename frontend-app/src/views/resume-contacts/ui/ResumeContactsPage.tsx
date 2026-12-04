import { PageHeader } from "frontend-shared/ui/page-header";
import { ConsoleFrame } from "@/widgets/console-frame";
import { consolePaths } from "@/shared/config";
import { getServerConsoleI18n } from "@/shared/i18n/server";
import { ContactsPrivacyDialog } from "./ContactsPrivacyDialog";
import { SavedResumeContacts } from "./SavedResumeContacts";

export interface ResumeContactsPageProps {
    /** `vacancy` is there when the person came from the résumé for it. */
    readonly searchParams: Promise<{ readonly vacancy?: string }>;
}

/** The contact details that stand at the top of every résumé. */
export async function ResumeContactsPage({ searchParams }: ResumeContactsPageProps) {
    const { vacancy } = await searchParams;
    return <ResumeContactsScreen vacancyId={vacancy ?? null} />;
}

async function ResumeContactsScreen({ vacancyId }: { readonly vacancyId: string | null }) {
    const { strings } = await getServerConsoleI18n();
    const back =
        vacancyId === null
            ? { href: consolePaths.account, label: strings("resumeContacts.backToAccount") }
            : { href: consolePaths.tailoredResume(encodeURIComponent(vacancyId)), label: strings("resumeContacts.backToResume") };

    return (
        <ConsoleFrame navigation={{ kind: "screen", closeHref: consolePaths.home, back }}>
            <PageHeader title={strings("resumeContacts.title")} action={<ContactsPrivacyDialog />} />
            <SavedResumeContacts returnHref={back.href} />
        </ConsoleFrame>
    );
}
